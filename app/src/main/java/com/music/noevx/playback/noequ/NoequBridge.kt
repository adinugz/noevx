package com.music.noevx.playback.noequ

import android.os.Build
import android.util.Log

/**
 * The noevx-side owner of the ported noequ engine.
 *
 * Noequ's engine is an Android AudioEffect ([DspEngine] builds a
 * DynamicsProcessing on an audio session), not an ExoPlayer AudioProcessor
 * like noevx's built-in equaliser. The two must never shape the same audio
 * twice: [com.music.noevx.playback.PlaybackService.applyEqualizer] calls
 * [apply] first and keeps the in-player equaliser off while this bridge
 * reports it is attached.
 *
 * Session target, corrected after the first QA round: the engine attaches
 * to the GLOBAL output mix (session 0), exactly as the original noequ
 * service does — its own comments are explicit that attaching
 * DynamicsProcessing to a per-app session is wrong ("causes two separate
 * DynamicsProcessing effect chains to coexist... doubles processing,
 * causes volume spikes on feature toggle, and glitches on many OEM ROMs").
 * Session 0 also means the effect shapes the whole output mix while
 * attached, the same behaviour as the standalone Noequ app, and it
 * must be released when Noequ is switched off so other apps return to
 * flat. AudioFlinger rebuilds the output mix when the output route or
 * sample rate changes; the service calls [invalidateSession] whenever it
 * rebuilds its players for a new output, which forces the next [apply]
 * to re-attach onto the fresh mix instead of leaving the effect bound
 * to a dead one.
 *
 * Two kinds of change, handled differently — this is the lesson of the
 * second QA round, where the graphic bands worked but the features did
 * not. The MBC/PostEQ topology (which features are on, at what
 * intensity) is fixed at attach time, so a topology change re-attaches.
 * But most of what the user HEARS from a feature is a static tonal
 * shape summed into PreEQ, exactly as the original service's
 * writeCombinedBand does: Surround's smile + L/R differential, Tube
 * Warmth's bloom/rolloff, HDR Restoration's air shelf, the parametric
 * EQ's evaluated curve, the Loudness Contour's compensation, and
 * Crossfeed's curve. Those are live-written band by band and must NEVER
 * wait for a re-attach — the previous bridge only summed manual gains +
 * Crossfeed, so Surround did literally nothing (its engine parameter
 * only feeds the gain budget) and Tube/HDR were reduced to their subtle
 * dynamics stages. The combined sum here is the full original model:
 * manual + PEQ + HDR air + Tube + Crossfeed + Loudness + Surround.
 *
 * Attach safety: [apply] never releases before attaching. [DspEngine]
 * builds the new DynamicsProcessing before releasing the old one, so a
 * failed feature attach leaves the previous topology alive instead of
 * killing all DSP while the UI still shows the feature as on.
 */
data class NoequFeatures(
    val analogBass: Boolean = false,
    val analogDrive: Float = 0.4f,
    val analogWarmth: Float = 0.7f,
    val analogDrift: Float = 0.2f,
    val pultecFreqIndex: Int = 2,
    /** Pultec boost in dB (0–8); the engine takes a fraction, boostDb / 8. */
    val pultecBoostDb: Float = 4.0f,
    /** Pultec cut in dB (0–5); the engine takes a fraction, cutDb / 5. */
    val pultecCutDb: Float = 1.5f,
    val dbfbMode: DbfbMode = DbfbMode.Off,
    val tubeWarmth: Boolean = false,
    val tubeIntensity: Float = 0.5f,
    val hiRes: Boolean = false,
    val exciter: Boolean = false,
    val exciterIntensity: Float = 0.5f,
    val mobileBass: Boolean = false,
    val mobileIntensity: Float = 0.5f,
    val hdr: Boolean = false,
    val hdrMode: HdrMode = HdrMode.Restoration,
    val surround: SurroundMode = SurroundMode.Off,
    /** Device-derived scalings, computed by the service from DeviceType + quality tier. */
    val bassExtension: Float = 1f,
    val trebleExtension: Float = 1f,
    val mobileBassExtension: Float = 1f,
    /** True only when the SBC setting is on AND the route is Bluetooth. */
    val sbcConditioning: Boolean = false,
    val preciseGainStaging: Boolean = true,
    /** Output is a Bluetooth route; selects the JadOO engine's Bluetooth MBC plan. */
    val bluetoothRoute: Boolean = false,
    /** JadOO Input and output gain, dB -12..+12. */
    val preGainDb: Float = 0f,
    val postGainDb: Float = 0f,
)

class NoequBridge {

    /**
     * Created lazily and only on Android 9+: [DspEngine] is built on
     * DynamicsProcessing (API 28) while noevx still runs on API 26–27, so
     * the class must not even be instantiated below that. On those devices
     * [apply] simply reports false and the EQ screen says why.
     */
    private var engine: DspEngine? = null
    private val peqEngine = DigitalFilterEngine()

    private fun engineOrNull(): DspEngine? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        return engine ?: DspEngine().also { engine = it }
    }

    private var attached = false
    private var attachedFeatures = NoequFeatures()
    /** Set when the output mix was rebuilt; the next [apply] must re-attach. */
    private var sessionStale = false

    // Device/route context for the tonal shapes, pushed by the service.
    private var deviceType = DeviceType.General
    private var deviceQualityTier = 0.5f
    private var speakerRoute = false
    private var sbcConditioningActive = false

    private var manualGains = FloatArray(EqBands.count)
    private var crossfeedOn = false
    private var crossfeedStrength = 0.5f
    private var peqOn = false
    private var peqBands: List<DigitalFilterEngine.FilterBand> =
        List(DigitalFilterEngine.MAX_BANDS) { DigitalFilterEngine.defaultBand(it) }
    private var hdrOn = false
    private var hdrMode = HdrMode.Restoration
    private var tubeOn = false
    private var tubeIntensity = 0.5f
    private var surroundMode = SurroundMode.Off
    private var loudness = FloatArray(EqBands.count)

    val isAttached: Boolean
        get() = attached

    // ── Tonal shapes (the original service's writeCombinedBand model) ──

    private fun peqShape(index: Int): Float {
        if (!peqOn) return 0f
        val loHz = if (index == 0) 20f else EqBands.cutoffFrequencies[index - 1]
        return peqEngine.evaluateBandPeakDb(loHz, EqBands.cutoffFrequencies[index])
    }

    private fun hdrAirBoost(index: Int): Float {
        if (!hdrOn || hdrMode != HdrMode.Restoration) return 0f
        return when (index) {
            13 -> 0.6f
            14 -> 1.0f
            else -> 0f
        }
    }

    private fun tubeShape(index: Int): Float {
        if (!tubeOn) return 0f
        return when (index) {
            2 -> 1.2f * tubeIntensity   // 63 Hz bloom
            3 -> 0.8f * tubeIntensity   // 100 Hz bloom
            13 -> -1.2f * tubeIntensity // 10 kHz rolloff
            14 -> -2.5f * tubeIntensity // 16 kHz rolloff
            else -> 0f
        }
    }

    private fun crossfeedShape(index: Int): Float {
        // Headphone routes only, as in the original: on the phone speaker
        // (or a speaker-class device type) there is no hard L/R separation
        // for crossfeed to soften.
        if (!crossfeedOn || speakerRoute) return 0f
        if (deviceType == DeviceType.CompactSpeaker || deviceType == DeviceType.HomeSpeaker) return 0f
        val fullStrength = when (index) {
            3 -> 2.5f   // 100 Hz
            4 -> 3.0f   // 160 Hz: peak of the low-mid bloom
            5 -> 2.0f   // 250 Hz
            6 -> 1.0f   // 400 Hz
            8 -> 1.5f   // 1 kHz: forward vocal lock
            9 -> 1.8f   // 1.6 kHz
            10 -> 1.2f  // 2.5 kHz
            11 -> -1.5f // 4 kHz: high rolloff begins
            12 -> -2.5f // 6.3 kHz
            13 -> -3.5f // 10 kHz
            14 -> -4.5f // 16 kHz: maximum rolloff
            else -> 0f
        }
        // The slider value, scaled by how much of a problem crossfeed is
        // solving on this headphone type (see DeviceType.crossfeedFactor).
        return fullStrength * crossfeedStrength * deviceType.crossfeedFactor()
    }

    /** Device-class tonal correction; the phone speaker is exempt, as in the original. */
    private fun deviceCorrectionShape(index: Int): Float {
        if (speakerRoute) return 0f
        return deviceType.correctionDb(index, deviceQualityTier)
    }

    /** The tonal half of SBC conditioning; the crest half is attach-time (see NoequFeatures.sbcConditioning). */
    private fun sbcPreEmphasisShape(index: Int): Float {
        if (!sbcConditioningActive) return 0f
        return SbcEngine.conditioningCurveDb.getOrElse(index) { 0f }
    }

    private fun surroundProfile(index: Int): Float = when (surroundMode) {
        SurroundMode.Off -> 0f
        SurroundMode.Traditional -> when (index) {
            0 -> 1.5f
            1 -> 2.2f
            2 -> 2.0f
            3 -> 1.0f
            4 -> 0.3f
            7 -> -0.3f
            11 -> 1.0f
            12 -> 2.0f
            13 -> 2.9f
            14 -> 3.6f
            else -> 0f
        }
        SurroundMode.Front -> when (index) {
            3 -> 1.5f
            4 -> 1.8f
            5 -> 1.2f
            6 -> 0.6f
            8 -> 1.0f
            9 -> 1.2f
            10 -> 0.8f
            11 -> -0.8f
            12 -> -1.5f
            13 -> -2.0f
            14 -> -2.5f
            else -> 0f
        }
        SurroundMode.Wide -> when (index) {
            0 -> 2.0f
            1 -> 3.2f
            2 -> 3.0f
            3 -> 1.5f
            4 -> 0.5f
            7 -> -0.5f
            11 -> 1.5f
            12 -> 3.0f
            13 -> 3.8f
            14 -> 4.5f
            else -> 0f
        }
    }

    /** L/R differential for the treble bands; the centered loudness is unchanged. */
    private fun surroundDifferential(index: Int): Float = when (surroundMode) {
        SurroundMode.Traditional -> when (index) {
            11 -> 1.0f
            12 -> -1.0f
            13 -> 1.5f
            14 -> -1.5f
            else -> 0f
        }
        SurroundMode.Wide -> when (index) {
            11 -> 1.0f
            12 -> -1.0f
            13 -> 2.5f
            14 -> -2.5f
            else -> 0f
        }
        else -> 0f
    }

    /** Centered combined gain per band, before the surround differential. */
    private fun combinedCentered(): FloatArray =
        FloatArray(EqBands.count) { index ->
            (
                manualGains[index] + peqShape(index) + hdrAirBoost(index) +
                    tubeShape(index) + crossfeedShape(index) +
                    loudness[index] + surroundProfile(index) +
                    deviceCorrectionShape(index) + sbcPreEmphasisShape(index)
                ).coerceIn(-15f, 15f)
        }

    /**
     * The static part of the combined curve — the same subset the original
     * service feeds to the gain budget (manual + PEQ + loudness + crossfeed
     * + device correction + SBC), without the dynamic feature shapes.
     */
    private fun staticShape(index: Int): Float =
        manualGains[index] + peqShape(index) + loudness[index] +
            crossfeedShape(index) + deviceCorrectionShape(index) +
            sbcPreEmphasisShape(index)

    /** Writes the full combined sum live, per channel where a differential applies. */
    private fun writeCombined() {
        val eng = engineOrNull() ?: return
        val centered = combinedCentered()
        centered.forEachIndexed { index, gain ->
            val diff = surroundDifferential(index)
            if (diff == 0f) {
                eng.setPreEqBandGainAllChannels(index, gain)
            } else {
                eng.setPreEqBandGainByChannel(0, index, (gain + diff / 2f).coerceIn(-15f, 15f))
                eng.setPreEqBandGainByChannel(1, index, (gain - diff / 2f).coerceIn(-15f, 15f))
            }
        }
    }

    // ── Shape setters: store + live-write when attached (no re-attach) ──

    /** Manual gains in dB, low to high. */
    fun setGains(values: List<Float>) {
        manualGains = FloatArray(EqBands.count) { index ->
            values.getOrNull(index)?.coerceIn(-15f, 15f) ?: 0f
        }
        if (attached) writeCombined()
    }

    fun setCrossfeed(on: Boolean, strength: Float) {
        crossfeedOn = on
        crossfeedStrength = strength.coerceIn(0f, 1f)
        if (attached) writeCombined()
    }

    fun setPeq(on: Boolean, bands: List<DigitalFilterEngine.FilterBand>) {
        peqOn = on
        peqBands = List(DigitalFilterEngine.MAX_BANDS) { index ->
            bands.getOrNull(index) ?: DigitalFilterEngine.defaultBand(index)
        }
        peqBands.forEachIndexed { index, band -> peqEngine.setBand(index, band) }
        peqEngine.enabled = on
        if (attached) writeCombined()
    }

    fun setHdr(on: Boolean, mode: HdrMode) {
        hdrOn = on
        hdrMode = mode
        if (attached) writeCombined()
    }

    fun setTube(on: Boolean, intensity: Float) {
        tubeOn = on
        tubeIntensity = intensity.coerceIn(0f, 1f)
        if (attached) writeCombined()
    }

    fun setSurround(mode: SurroundMode) {
        surroundMode = mode
        if (attached) writeCombined()
    }

    fun setLoudness(compensation: FloatArray) {
        loudness = FloatArray(EqBands.count) { index ->
            compensation.getOrNull(index) ?: 0f
        }
        if (attached) writeCombined()
    }

    /**
     * The device/route context the tonal shapes depend on. Attach-time
     * consequences (extensions, SBC crest, feature gating) are computed by
     * the service and arrive via [NoequFeatures]; this setter only feeds
     * the live shapes: device correction, crossfeed gating/scaling.
     */
    fun setDeviceProfile(type: DeviceType, qualityTier: Float, isSpeakerRoute: Boolean) {
        deviceType = type
        deviceQualityTier = qualityTier.coerceIn(0f, 1f)
        speakerRoute = isSpeakerRoute
        if (attached) writeCombined()
    }

    /** Whether SBC conditioning is active right now (setting on + Bluetooth route). */
    fun setSbcConditioning(active: Boolean) {
        sbcConditioningActive = active
        if (attached) writeCombined()
    }

    /**
     * Marks the global output mix as rebuilt (the service rebuilt its
     * players for a new output). The next [apply] re-attaches even if the
     * features are unchanged, so the effect lands on the fresh mix.
     */
    fun invalidateSession() {
        sessionStale = true
    }

    /**
     * Attach to the global output mix when [enabled], else release.
     * Topology changes (features) re-attach; shape-only changes just
     * rewrite the combined PreEQ live. A failed re-attach leaves the
     * previous topology alive instead of killing all DSP.
     * Returns true only when the engine is live afterwards.
     */
    fun apply(enabled: Boolean, features: NoequFeatures = NoequFeatures()): Boolean {
        if (!enabled) {
            release()
            return false
        }
        val eng = engineOrNull()
        if (eng == null) {
            Log.w("NoequBridge", "Noequ needs Android 9+ (DynamicsProcessing); staying flat")
            return false
        }
        if (attached && !sessionStale) {
            // Shape-only change (or nothing): live-write, no re-attach.
            writeCombined()
            if (attachedFeatures == features) return true
            // Topology change: attach builds the new DP before releasing
            // the old one, so a failure preserves the old topology.
        }
        val centered = combinedCentered()
        val bassPeak = LoudnessContour.BASS_BANDS.maxOf { staticShape(it) }.coerceAtLeast(0f)
        val treblePeak = LoudnessContour.TREBLE_BANDS.maxOf { staticShape(it) }.coerceAtLeast(0f)
        val ok = runCatching {
            eng.attach(
                sessionId = GLOBAL_SESSION_ID,
                initialGains = centered,
                initialPreGainDb = features.preGainDb,
                initialPostGainDb = features.postGainDb,
                analogBassEnabled = features.analogBass,
                analogBassDrive = features.analogDrive,
                analogBassWarmth = features.analogWarmth,
                analogBassDrift = features.analogDrift,
                analogBassPultecBoost = (features.pultecBoostDb / 8f).coerceIn(0f, 1f),
                analogBassPultecCut = (features.pultecCutDb / 5f).coerceIn(0f, 1f),
                analogBassPultecFreqIndex = features.pultecFreqIndex,
                dbfbMode = features.dbfbMode,
                tubeWarmthEnabled = features.tubeWarmth,
                tubeWarmthIntensity = features.tubeIntensity,
                hiResEnabled = features.hiRes,
                harmonicExciterEnabled = features.exciter,
                harmonicExciterIntensity = features.exciterIntensity,
                mobileBassEnabled = features.mobileBass,
                mobileBassIntensity = features.mobileIntensity,
                hdrDynamicsEnabled = features.hdr,
                hdrMode = features.hdrMode,
                surroundMode = features.surround,
                preEqBassPeakDb = bassPeak,
                preEqTreblePeakDb = treblePeak,
                bassExtension = features.bassExtension,
                trebleExtension = features.trebleExtension,
                mobileBassExtension = features.mobileBassExtension,
                sbcConditioningEnabled = features.sbcConditioning,
                sbcCrestCutoffHz = SbcEngine.crestBandCutoffHz(peqEngine.sampleRateHz),
                preciseGainStaging = features.preciseGainStaging,
                keepFullLoudness = true,
                bluetoothRoute = features.bluetoothRoute,
                // Full per-channel curve (surround differential included)
                // for the JadOO engine's level-match trim.
                preEqLeftDb = FloatArray(EqBands.count) { index ->
                    (centered[index] + surroundDifferential(index) / 2f).coerceIn(-15f, 15f)
                },
                preEqRightDb = FloatArray(EqBands.count) { index ->
                    (centered[index] - surroundDifferential(index) / 2f).coerceIn(-15f, 15f)
                },
            )
        }.getOrDefault(false)
        if (ok) {
            attached = true
            sessionStale = false
            attachedFeatures = features
            // The differential cannot be expressed in initialGains, so the
            // full combined write (including per-channel splits) follows
            // every attach, exactly as the original's applyAllBands does.
            writeCombined()
        } else {
            Log.w("NoequBridge", "attach to global session failed; previous topology preserved if any")
        }
        // Live afterwards means: the new attach worked, or the previous
        // topology is still attached and sounding.
        return ok || attached
    }

    fun release() {
        if (attached) {
            runCatching { engine?.release() }
            attached = false
            sessionStale = false
            attachedFeatures = NoequFeatures()
        }
    }

    companion object {
        /** The global output mix — the only session DynamicsProcessing belongs on. */
        const val GLOBAL_SESSION_ID = 0
    }
}
