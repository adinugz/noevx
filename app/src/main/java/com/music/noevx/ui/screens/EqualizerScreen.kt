package com.music.noevx.ui.screens

import com.music.noevx.ui.icons.SfIcons

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import android.os.Build
import com.music.noevx.playback.noequ.DeviceType
import com.music.noevx.playback.noequ.DigitalFilterEngine
import com.music.noevx.playback.noequ.PeqBandCodec
import kotlin.math.log10
import kotlin.math.pow
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.noevx.R
import com.music.noevx.data.settings.AppSettings
import com.music.noevx.data.settings.EqualizerMode
import com.music.noevx.playback.AudioOutputStatus
import com.music.noevx.playback.EqLayout
import com.music.noevx.playback.noequ.EqBands
import com.music.noevx.playback.EqualizerPreset
import com.music.noevx.ui.haptics.Haptic
import com.music.noevx.ui.haptics.rememberHaptics
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The app's own equaliser, in the two shapes people have already been taught to
 * read one in.
 *
 * **Dynamic** is a tone pad: one puck over a dot grid, tilting the spectrum
 * left-to-right and shaping the middle of it bottom-to-top, with Broad and
 * Focused choosing how wide each move is. Two numbers and a puck, for the
 * majority of people who want it warmer or brighter and have no interest in
 * which decibel went where.
 *
 * **Manual** is the seven-band graphic equaliser, with a preset list over it.
 *
 * Both drive the same filters — see [EqLayout] — so the tab is a way of
 * describing a curve rather than a different piece of audio machinery, and
 * switching between them glides rather than clicks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerScreen(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val sessionId by AppSettings.audioSessionId.collectAsStateWithLifecycle()
    val noequOn by AppSettings.noequEnabled.collectAsStateWithLifecycle()
    val noequAttached by AppSettings.noequAttached.collectAsStateWithLifecycle()
    val noequSbcEnabled by AppSettings.noequSbcEnabled.collectAsStateWithLifecycle()
    val noequPreciseGainStaging by AppSettings.noequPreciseGainStaging.collectAsStateWithLifecycle()
    val noequDeviceType by AppSettings.noequDeviceType.collectAsStateWithLifecycle()
    val noequDeviceQuality by AppSettings.noequDeviceQuality.collectAsStateWithLifecycle()
    // DynamicsProcessing is API 28; below Android 9 the engine can never
    // attach, so the toggle says so instead of pretending.
    val noequSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
    val noequGains by AppSettings.noequGains.collectAsStateWithLifecycle()
    val noequAnalogBass by AppSettings.noequAnalogBass.collectAsStateWithLifecycle()
    val noequDbfbMode by AppSettings.noequDbfbMode.collectAsStateWithLifecycle()
    val noequTubeWarmth by AppSettings.noequTubeWarmth.collectAsStateWithLifecycle()
    val noequHiRes by AppSettings.noequHiRes.collectAsStateWithLifecycle()
    val noequExciter by AppSettings.noequExciter.collectAsStateWithLifecycle()
    val noequMobileBass by AppSettings.noequMobileBass.collectAsStateWithLifecycle()
    val noequHdr by AppSettings.noequHdr.collectAsStateWithLifecycle()
    val noequHdrMode by AppSettings.noequHdrMode.collectAsStateWithLifecycle()
    val noequSurround by AppSettings.noequSurround.collectAsStateWithLifecycle()
    val noequCrossfeed by AppSettings.noequCrossfeed.collectAsStateWithLifecycle()
    val noequAnalogDrive by AppSettings.noequAnalogDrive.collectAsStateWithLifecycle()
    val noequAnalogWarmth by AppSettings.noequAnalogWarmth.collectAsStateWithLifecycle()
    val noequAnalogDrift by AppSettings.noequAnalogDrift.collectAsStateWithLifecycle()
    val noequPultecFreqIndex by AppSettings.noequPultecFreqIndex.collectAsStateWithLifecycle()
    val noequPultecBoostDb by AppSettings.noequPultecBoostDb.collectAsStateWithLifecycle()
    val noequPultecCutDb by AppSettings.noequPultecCutDb.collectAsStateWithLifecycle()
    val noequExciterIntensity by AppSettings.noequExciterIntensity.collectAsStateWithLifecycle()
    val noequTubeIntensity by AppSettings.noequTubeIntensity.collectAsStateWithLifecycle()
    val noequMobileIntensity by AppSettings.noequMobileIntensity.collectAsStateWithLifecycle()
    val noequCrossfeedStrength by AppSettings.noequCrossfeedStrength.collectAsStateWithLifecycle()
    val noequPeqEnabled by AppSettings.noequPeqEnabled.collectAsStateWithLifecycle()
    val noequPeqBandsStr by AppSettings.noequPeqBands.collectAsStateWithLifecycle()
    val noequLoudness by AppSettings.noequLoudness.collectAsStateWithLifecycle()
    val noequLoudnessAmount by AppSettings.noequLoudnessAmount.collectAsStateWithLifecycle()
    val noequLoudnessReference by AppSettings.noequLoudnessReference.collectAsStateWithLifecycle()

    val haptics = rememberHaptics()
    var expandedPeqBand by remember { mutableStateOf(-1) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
    ) {
        // One toggle, not two: the Equalizer switch IS the noequ switch now.
        // The built-in Dynamic/Manual apparatus is gone from this screen, so
        // there is nothing left for a second toggle to mean.
        SettingsGroup(
            footer = stringResource(R.string.equalizer_footer),
            topSpacing = 8.dp,
        ) {
            SettingsRow(
                icon = SfIcons.Tune,
                title = stringResource(R.string.equalizer),
                enabled = noequSupported,
                // Status follows the real attach state, not just the saved
                // toggle: an "On" whose engine failed to attach says so.
                subtitle = when {
                    !noequSupported -> "Needs Android 9 or newer"
                    noequOn && noequAttached -> "On — Noequ engine (15 bands)"
                    noequOn -> "On — engine not attached, output is flat"
                    else -> "Off"
                },
                trailing = {
                    Switch(
                        checked = noequOn,
                        enabled = noequSupported,
                        onCheckedChange = {
                            haptics.play(if (it) Haptic.ToggleOn else Haptic.ToggleOff)
                            AppSettings.setNoequEnabled(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            checkedBorderColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                },
                onClick = {
                    haptics.play(if (!noequOn) Haptic.ToggleOn else Haptic.ToggleOff)
                    AppSettings.setNoequEnabled(!noequOn)
                },
            )
        }

        if (noequOn) {
            // Graphic EQ: presets on top, manual sliders below — the
            // original's expanded graph view, with faders in place of
            // draggable nodes (same curves, same manual control).
            SettingsGroup(
                header = "Graphic EQ",
                footer = "15 bands, 25 Hz – 16 kHz, ±15 dB. A preset fills the sliders; afterwards every slider stays manual.",
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ROW_INSET, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NoequPresetChip("Reset (Flat)", noequGains.all { it == 0f }) {
                        AppSettings.setNoequGains(List(15) { 0f })
                    }
                    for ((name, curve) in NoequPresets) {
                        NoequPresetChip(name, noequGains == curve) {
                            AppSettings.setNoequGains(curve)
                        }
                    }
                }
                NoequBandSliders(
                    gains = noequGains,
                    onChange = { AppSettings.setNoequGains(it) },
                )
            }

            // Parametric EQ: the second top section, as in the original.
            // Each band's controls sit directly under its own row.
            SettingsGroup(header = "Parametric EQ") {
                NoequFeatureRow("Parametric EQ", "16-band · Q control · Filter types", noequPeqEnabled, AppSettings.KEY_NOEQU_PEQ)
                if (noequPeqEnabled) {
                    val peqBands = remember(noequPeqBandsStr) { PeqBandCodec.decode(noequPeqBandsStr) }
                    for (index in 0 until DigitalFilterEngine.MAX_BANDS) {
                        RowDivider()
                        NoequPeqBandRow(
                            index = index,
                            band = peqBands[index],
                            expanded = expandedPeqBand == index,
                            onExpand = { expandedPeqBand = if (expandedPeqBand == index) -1 else index },
                            onUpdate = { updated ->
                                val next = peqBands.toMutableList()
                                next[index] = updated
                                AppSettings.setNoequPeqBands(PeqBandCodec.encode(next))
                            },
                        )
                    }
                }
            }

            // Hi-Res Upscaler: toggle only, exactly as in the original.
            SettingsGroup {
                NoequFeatureRow("Hi-Res Upscaler", "Treble extension and air", noequHiRes, AppSettings.KEY_NOEQU_HIRES)
            }

            // HDR Dynamics: mode choice directly under its toggle.
            SettingsGroup {
                NoequFeatureRow("HDR Dynamics", "Restoration · gentle expander", noequHdr, AppSettings.KEY_NOEQU_HDR)
                if (noequHdr) {
                    RowDivider()
                    NoequChoiceRow(
                        label = "HDR mode",
                        subtitle = "Pure keeps the signal, Restoration expands it",
                        options = listOf("Pure", "Restoration"),
                        selected = noequHdrMode,
                        onSelect = { AppSettings.setNoequString(AppSettings.KEY_NOEQU_HDR_MODE, it) },
                    )
                }
            }

            // DBFB: Off is the off-switch, as in the original.
            SettingsGroup {
                NoequChoiceRow(
                    label = "DBFB",
                    subtitle = "Dynamic bass, focused punch",
                    options = listOf("Off", "Normal", "High"),
                    selected = noequDbfbMode,
                    onSelect = { AppSettings.setNoequString(AppSettings.KEY_NOEQU_DBFB_MODE, it) },
                )
            }

            // Harmonic Exciter: intensity + reset under its toggle.
            SettingsGroup {
                NoequFeatureRow("Harmonic Exciter", "Presence and clarity lift", noequExciter, AppSettings.KEY_NOEQU_EXCITER)
                if (noequExciter) {
                    RowDivider()
                    NoequSliderRow("Intensity", "${(noequExciterIntensity * 100).toInt()}%", noequExciterIntensity, 0f..1f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_EXCITER_INTENSITY, it)
                    }
                    NoequResetRow { AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_EXCITER_INTENSITY, 0.5f) }
                }
            }

            // Analog Bass: all its sliders and Pultec pills under its toggle.
            SettingsGroup {
                NoequFeatureRow("Analog Bass", "Warm, saturated low end", noequAnalogBass, AppSettings.KEY_NOEQU_ANALOG_BASS)
                if (noequAnalogBass) {
                    RowDivider()
                    NoequSliderRow("Drive", "${(noequAnalogDrive * 100).toInt()}%", noequAnalogDrive, 0f..1f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_ANALOG_DRIVE, it)
                    }
                    NoequSliderRow("Warmth", "${(noequAnalogWarmth * 100).toInt()}%", noequAnalogWarmth, 0f..1f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_ANALOG_WARMTH, it)
                    }
                    NoequSliderRow("Drift", "${(noequAnalogDrift * 100).toInt()}%", noequAnalogDrift, 0f..1f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_ANALOG_DRIFT, it)
                    }
                    NoequChoiceRow(
                        label = "Pultec EQ",
                        subtitle = "Centre of the boost/cut pair",
                        options = listOf("20 Hz", "30 Hz", "60 Hz", "100 Hz"),
                        selected = listOf("20 Hz", "30 Hz", "60 Hz", "100 Hz").getOrElse(noequPultecFreqIndex) { "60 Hz" },
                        onSelect = { label ->
                            AppSettings.setNoequInt(
                                AppSettings.KEY_NOEQU_PULTEC_FREQ,
                                listOf("20 Hz", "30 Hz", "60 Hz", "100 Hz").indexOf(label).coerceAtLeast(0),
                            )
                        },
                    )
                    NoequSliderRow("Boost", "+%.2f dB".format(noequPultecBoostDb), noequPultecBoostDb, 0f..8f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_PULTEC_BOOST_DB, it)
                    }
                    NoequSliderRow("Cut", "-%.2f dB".format(noequPultecCutDb), noequPultecCutDb, 0f..5f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_PULTEC_CUT_DB, it)
                    }
                    NoequResetRow {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_ANALOG_DRIVE, 0.4f)
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_ANALOG_WARMTH, 0.7f)
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_ANALOG_DRIFT, 0.2f)
                        AppSettings.setNoequInt(AppSettings.KEY_NOEQU_PULTEC_FREQ, 2)
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_PULTEC_BOOST_DB, 4.0f)
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_PULTEC_CUT_DB, 1.5f)
                    }
                }
            }

            // Tube Warmth: intensity under its toggle.
            SettingsGroup {
                NoequFeatureRow("Tube Warmth", "Valve-amp bloom and glue", noequTubeWarmth, AppSettings.KEY_NOEQU_TUBE_WARMTH)
                if (noequTubeWarmth) {
                    RowDivider()
                    NoequSliderRow("Intensity", "${(noequTubeIntensity * 100).toInt()}%", noequTubeIntensity, 0f..1f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_TUBE_INTENSITY, it)
                    }
                }
            }

            // Loudness Contour: amount + reference under its toggle.
            SettingsGroup {
                NoequFeatureRow("Loudness Contour", "Compensates the ear at low volume", noequLoudness, AppSettings.KEY_NOEQU_LOUDNESS)
                if (noequLoudness) {
                    RowDivider()
                    NoequSliderRow("Amount", "${(noequLoudnessAmount * 100).toInt()}%", noequLoudnessAmount, 0f..1f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_LOUDNESS_AMOUNT, it)
                    }
                    NoequSliderRow("Reference level", "%.0f dB SPL".format(noequLoudnessReference), noequLoudnessReference, 20f..90f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_LOUDNESS_REFERENCE, it)
                    }
                }
            }

            // Surround+: four modes, Off is the off-switch.
            SettingsGroup {
                NoequChoiceRow(
                    label = "Surround+",
                    subtitle = "Immersive 180° sound",
                    options = listOf("Off", "Traditional", "Front", "Wide"),
                    selected = noequSurround,
                    onSelect = { AppSettings.setNoequString(AppSettings.KEY_NOEQU_SURROUND, it) },
                )
            }

            // Crossfeed: strength under its toggle.
            SettingsGroup {
                NoequFeatureRow("Crossfeed", "Softer headphone stereo image", noequCrossfeed, AppSettings.KEY_NOEQU_CROSSFEED)
                if (noequCrossfeed) {
                    RowDivider()
                    NoequSliderRow("Strength", "${(noequCrossfeedStrength * 100).toInt()}%", noequCrossfeedStrength, 0f..1f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_CROSSFEED_STRENGTH, it)
                    }
                }
            }

            // Mobile Bass: amount under its toggle.
            SettingsGroup {
                NoequFeatureRow("Mobile Bass", "Bass for small speakers", noequMobileBass, AppSettings.KEY_NOEQU_MOBILE_BASS)
                if (noequMobileBass) {
                    RowDivider()
                    NoequSliderRow("Amount", "${(noequMobileIntensity * 100).toInt()}%", noequMobileIntensity, 0f..1f) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_MOBILE_INTENSITY, it)
                    }
                }
            }

            // Device & output: the device-aware half of the original app —
            // device type/tier scalings, SBC conditioning for Bluetooth,
            // and precise gain staging.
            SettingsGroup(header = "Device & output") {
                NoequChoiceRow(
                    label = "Device type",
                    subtitle = "Scales boost to what the driver can reproduce",
                    options = DeviceType.entries.map { it.displayName },
                    selected = DeviceType.entries.firstOrNull { it.name == noequDeviceType }?.displayName ?: "General",
                    onSelect = { label ->
                        AppSettings.setNoequString(
                            AppSettings.KEY_NOEQU_DEVICE_TYPE,
                            DeviceType.entries.first { it.displayName == label }.name,
                        )
                    },
                )
                if (noequDeviceType != DeviceType.General.name) {
                    RowDivider()
                    NoequSliderRow(
                        "Quality tier",
                        when {
                            noequDeviceQuality < 0.34f -> "Budget"
                            noequDeviceQuality < 0.67f -> "Mid-range"
                            else -> "Flagship"
                        },
                        noequDeviceQuality,
                        0f..1f,
                    ) {
                        AppSettings.setNoequFloat(AppSettings.KEY_NOEQU_DEVICE_QUALITY, it)
                    }
                }
                RowDivider()
                NoequFeatureRow("SBC conditioning", "Bluetooth only · tames SBC treble harshness", noequSbcEnabled, AppSettings.KEY_NOEQU_SBC)
                RowDivider()
                NoequFeatureRow("Precise gain staging", "Headroom split between input trim and makeup", noequPreciseGainStaging, AppSettings.KEY_NOEQU_PRECISE_GAIN_STAGING)
            }
        }


        // The device's own panel works whether or not ours is switched on,
        // and greying out a route to somebody else's equaliser would be
        // claiming ground we do not hold.
        SettingsGroup(footer = stringResource(R.string.system_equalizer_footer)) {
            SettingsRow(
                icon = SfIcons.GraphicEq,
                title = stringResource(R.string.system_equalizer),
                subtitle = stringResource(R.string.system_equalizer_subtitle),
                onClick = { openEqualizer(context, sessionId) },
            )
        }

        Spacer(Modifier.height(32.dp))
    }

}

// ---- Noequ bands -----------------------------------------------------------

/**
 * Fifteen vertical faders for the noequ engine, mirroring [BandSliders]
 * but over [EqBands.frequencies] at ±15 dB. Fifteen faders in one row are
 * tight, so the labels stay short ([EqBands.labels]); the faders themselves
 * keep the same touch geometry as the built-in ones.
 */
@Composable
private fun NoequBandSliders(
    gains: List<Float>,
    onChange: (List<Float>) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ROW_INSET - 4.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        EqBands.frequencies.forEachIndexed { index, hz ->
            val value = gains.getOrElse(index) { 0f }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = formatGain(value),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (abs(value) < 0.05f) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    maxLines = 1,
                )
                Spacer(Modifier.height(8.dp))
                BandFader(
                    enabled = true,
                    value = value,
                    range = 15f,
                    onChange = { updated ->
                        onChange(gains.toMutableList().also { it[index] = updated })
                    },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = EqBands.labels.getOrElse(index) { formatFrequency(hz) },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

// ---- Noequ feature row -----------------------------------------------------

@Composable
private fun NoequFeatureRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    key: String,
) {
    val haptics = rememberHaptics()
    SettingsRow(
        icon = SfIcons.GraphicEq,
        title = title,
        subtitle = subtitle,
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = {
                    haptics.play(if (it) Haptic.ToggleOn else Haptic.ToggleOff)
                    AppSettings.setNoequFeature(key, it)
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedBorderColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
        onClick = {
            haptics.play(if (!checked) Haptic.ToggleOn else Haptic.ToggleOff)
            AppSettings.setNoequFeature(key, !checked)
        },
    )
}

/** Built-in curves from the original app, in EqBands order (25 Hz – 16 kHz). */
private val NoequPresets: Map<String, List<Float>> = mapOf(
    "Acoustic" to listOf(3f, 2.5f, 2f, 1.2f, 0.5f, 0f, 0f, 0.5f, 1f, 1.5f, 2f, 2.4f, 2.2f, 1.5f, 0.8f),
    "Bass" to listOf(6f, 5.5f, 4.5f, 3f, 1.8f, 0.5f, 0f, -0.5f, -0.5f, 0f, 0.5f, 1f, 0.5f, 0f, 0f),
    "Beats" to listOf(5f, 4.5f, 4f, 2.5f, 1f, -0.5f, -1f, -0.5f, 0.5f, 1.5f, 3f, 4f, 3f, 2f, 1f),
    "Classic" to listOf(2f, 2f, 1.5f, 0.5f, 0f, 0f, -0.5f, -0.5f, 0f, 0.5f, 1f, 2f, 2.5f, 2f, 1f),
    "Clear" to listOf(-1f, -0.5f, 0f, 0f, 0.5f, 1f, 1.5f, 2f, 2f, 2.5f, 3f, 3f, 2.5f, 2f, 1.5f),
    "Soulful Mids" to listOf(-1f, -0.5f, 0f, 0.5f, 1.5f, 2f, 1.2f, -0.8f, 3f, 3.5f, 3f, 2f, 1f, 0.5f, 0f),
)

@Composable
private fun NoequPresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
            )
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** One PEQ band: a summary row that expands into its own editor. */
@Composable
private fun NoequPeqBandRow(
    index: Int,
    band: DigitalFilterEngine.FilterBand,
    expanded: Boolean,
    onExpand: () -> Unit,
    onUpdate: (DigitalFilterEngine.FilterBand) -> Unit,
) {
    val freqLabel = if (band.frequencyHz >= 1000f) {
        "%.2f kHz".format(band.frequencyHz / 1000f)
    } else {
        "%.0f Hz".format(band.frequencyHz)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onExpand() }
            .padding(horizontal = ROW_INSET, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Band ${index + 1} · $freqLabel · %+.1f dB".format(band.gainDb) +
                    " · Q %.1f".format(band.q) + " · ${band.type.name}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Switch(
                checked = band.enabled,
                onCheckedChange = { onUpdate(band.copy(enabled = it)) },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedBorderColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
        if (expanded) {
            // Frequency on a log scale: linear 20–20000 Hz would waste
            // the whole slider on the top octave.
            val freqT = (log10(band.frequencyHz.coerceIn(20f, 20000f) / 20f) / 3f).toFloat()
            NoequSliderRow("Frequency", freqLabel, freqT, 0f..1f) { t ->
                onUpdate(band.copy(frequencyHz = 20f * 1000f.pow(t)))
            }
            NoequSliderRow("Gain", "%+.1f dB".format(band.gainDb), band.gainDb, -15f..15f) {
                onUpdate(band.copy(gainDb = it))
            }
            NoequSliderRow("Q", "%.1f".format(band.q), band.q, 0.1f..18f) {
                onUpdate(band.copy(q = it))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (type in DigitalFilterEngine.FilterType.entries) {
                    NoequPresetChip(type.name, band.type == type) {
                        onUpdate(band.copy(type = type))
                    }
                }
            }
        }
    }
}

/** A "Reset to defaults" chip for a feature section. */
@Composable
private fun NoequResetRow(onReset: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ROW_INSET, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        NoequPresetChip("Reset to defaults", false) { onReset() }
    }
}

// ---- Noequ choice row and slider -------------------------------------------

/** A labelled segmented choice inside a SettingsGroup. */
@Composable
private fun NoequChoiceRow(
    label: String,
    subtitle: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ROW_INSET, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        SegmentedControl(
            options = options,
            selectedIndex = options.indexOf(selected).coerceAtLeast(0),
            onSelect = { onSelect(options[it]) },
        )
    }
}

/**
 * A slider that only commits when the drag ends: parameter changes
 * re-attach the engine, and re-attaching on every drag frame would
 * stutter. The thumb follows the finger live; the engine sees one
 * change per drag.
 */
@Composable
private fun NoequSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onCommit: (Float) -> Unit,
) {
    var drag by remember(value) { mutableStateOf(value) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ROW_INSET, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = drag,
            onValueChange = { drag = it },
            valueRange = range,
            onValueChangeFinished = { onCommit(drag) },
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}

// ---- Tone pad --------------------------------------------------------------

/**
 * The dot grid and its puck.
 *
 * Drawn rather than composed: eleven by eleven is 121 dots, and 121 layout
 * nodes re-measured on every frame of a drag is a stutter on the exact gesture
 * that has to feel direct. One [Canvas] redraws them for the cost of the
 * circles themselves.
 *
 * The puck snaps to whole steps as the finger moves, with a tick at each one,
 * and springs between them rather than teleporting — a control that jumps
 * between dots reads as the touch being dropped, and the spring is what says it
 * was caught.
 */
@Composable
private fun TonePad(
    x: Int,
    y: Int,
    enabled: Boolean,
    onChange: (Int, Int) -> Unit,
) {
    val haptics = rememberHaptics()
    val dotColor = MaterialTheme.colorScheme.onSurfaceVariant
    val puckColor = MaterialTheme.colorScheme.background
    val shadowColor = Color.Black.copy(alpha = 0.16f)
    val steps = EqLayout.TONE_STEPS

    // The gesture block below is keyed on something that never changes, so it is
    // started once and captures whatever was in scope then. Read through these
    // and a second gesture begins from where the puck actually is, rather than
    // from where it was the first time this screen composed.
    val latestX by rememberUpdatedState(x)
    val latestY by rememberUpdatedState(y)
    val currentOnChange by rememberUpdatedState(onChange)

    // Spring, not tween: the puck has to keep up with a fast drag and still
    // settle rather than arrive and stop dead.
    val animatedX by animateFloatAsState(
        targetValue = x.toFloat(),
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessHigh),
        label = "tonePadX",
    )
    val animatedY by animateFloatAsState(
        targetValue = y.toFloat(),
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessHigh),
        label = "tonePadY",
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ROW_INSET, vertical = 18.dp)
            .height(PAD_HEIGHT)
            .pointerInput(steps, enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    // Claimed on the way down, before the scrolling parent gets
                    // to count this as the start of a fling. Everything in this
                    // screen scrolls; a pad that only took the gesture once it
                    // had moved would lose every vertical drag to the page.
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    var lastX = latestX
                    var lastY = latestY
                    fun report(offset: Offset) {
                        val (newX, newY) = stepAt(offset, size.toSize(), PUCK_RADIUS.toPx(), steps)
                        if (newX != lastX || newY != lastY) {
                            lastX = newX
                            lastY = newY
                            haptics.play(Haptic.Tick)
                            currentOnChange(newX, newY)
                        }
                    }
                    report(down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        if (change.positionChanged()) {
                            change.consume()
                            report(change.position)
                        }
                    }
                }
            },
    ) {
        val inset = PUCK_RADIUS.toPx()
        val usableWidth = size.width - inset * 2
        val usableHeight = size.height - inset * 2
        val columns = steps * 2
        val dotRadius = DOT_RADIUS.toPx()

        for (column in 0..columns) {
            for (row in 0..columns) {
                // The row and column through dead centre are drawn up, so the
                // origin is findable without a reading — the same job the
                // detent does on a balance slider.
                val onAxis = column == steps || row == steps
                drawCircle(
                    color = dotColor.copy(alpha = if (onAxis) 0.55f else 0.3f),
                    radius = dotRadius,
                    center = Offset(
                        inset + usableWidth * column / columns,
                        inset + usableHeight * row / columns,
                    ),
                )
            }
        }

        val puckCentre = Offset(
            inset + usableWidth * (animatedX + steps) / columns,
            inset + usableHeight * (steps - animatedY) / columns,
        )
        // Three soft rings instead of a blur: a real shadow pass on a view this
        // small costs more than the circles it would be shading.
        for (ring in 3 downTo 1) {
            drawCircle(
                color = shadowColor.copy(alpha = shadowColor.alpha / ring),
                radius = inset + ring * 2f,
                center = puckCentre.copy(y = puckCentre.y + ring),
            )
        }
        drawCircle(color = puckColor, radius = inset, center = puckCentre)
    }
}

/** Which step the finger is over, clamped to the grid. */
private fun stepAt(offset: Offset, size: Size, inset: Float, steps: Int): Pair<Int, Int> {
    val usableWidth = (size.width - inset * 2).coerceAtLeast(1f)
    val usableHeight = (size.height - inset * 2).coerceAtLeast(1f)
    val fractionX = ((offset.x - inset) / usableWidth).coerceIn(0f, 1f)
    val fractionY = ((offset.y - inset) / usableHeight).coerceIn(0f, 1f)
    val x = (fractionX * steps * 2).roundToInt() - steps
    // Screen coordinates grow downwards and the control does not: up is more.
    val y = steps - (fractionY * steps * 2).roundToInt()
    return x to y
}

/** The two numbers under the pad: how far it is tilted, and how far contoured. */
@Composable
private fun ToneReadout(x: Int, y: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = SfIcons.Waves,
            contentDescription = stringResource(R.string.equalizer_tilt),
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = signed(x),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.width(22.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ShowChart,
            contentDescription = stringResource(R.string.equalizer_contour),
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = signed(y),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

/** Zero has no sign; anything else wears one, so the direction reads at a glance. */
private fun signed(value: Int): String = if (value > 0) "+$value" else value.toString()

/** A row that is one of a set, ticked when it is the one in force. */
@Composable
private fun ChoiceRow(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val haptics = rememberHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) {
                if (!selected) {
                    haptics.play(Haptic.Select)
                    onClick()
                }
            }
            .padding(horizontal = ROW_INSET, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = SfIcons.Check,
                contentDescription = stringResource(R.string.selected),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

// ---- Manual bands ----------------------------------------------------------

/**
 * Seven vertical faders, drawn.
 *
 * Material's `Slider` rotated a quarter turn keeps its horizontal touch
 * geometry and its horizontal thumb, which is why every Compose equaliser built
 * that way feels wrong under the finger. These are a track, a fill and a knob
 * on a canvas, taking the gesture on first touch the way [TonePad] does.
 *
 * The fill runs from the centre rather than the bottom because the value it is
 * showing is signed: a band at −6 dB and a band at +6 dB are equal and opposite,
 * and a bar growing from the floor would draw them as a short one and a tall
 * one.
 */
@Composable
private fun BandSliders(
    bands: List<Float>,
    enabled: Boolean,
    onChange: (List<Float>) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ROW_INSET - 4.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        EqLayout.MANUAL_BANDS_HZ.forEachIndexed { index, hz ->
            val value = bands.getOrElse(index) { 0f }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = formatGain(value),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (abs(value) < 0.05f) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    maxLines = 1,
                )
                Spacer(Modifier.height(8.dp))
                BandFader(
                    enabled = enabled,
                    value = value,
                    onChange = { updated ->
                        onChange(bands.toMutableList().also { it[index] = updated })
                    },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = formatFrequency(hz),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun BandFader(
    value: Float,
    enabled: Boolean,
    onChange: (Float) -> Unit,
    range: Float = EqLayout.MANUAL_RANGE_DB,
) {
    val haptics = rememberHaptics()
    val trackColor = MaterialTheme.colorScheme.outline
    val fillColor = MaterialTheme.colorScheme.primary
    val knobColor = MaterialTheme.colorScheme.background
    // See [TonePad]: the gesture block outlives the composition that made it.
    // [onChange] too, and that one matters most: the caller's lambda closes
    // over the whole band list, so a stale copy writes every *other* band
    // back to whatever it was when this fader first composed.
    val latest by rememberUpdatedState(value)
    val currentOnChange by rememberUpdatedState(onChange)

    Canvas(
        modifier = Modifier
            .width(FADER_WIDTH)
            .height(FADER_HEIGHT)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    var last = latest
                    fun report(offset: Offset) {
                        val inset = KNOB_RADIUS.toPx()
                        val usable = (size.height - inset * 2).coerceAtLeast(1f)
                        val fraction = ((offset.y - inset) / usable).coerceIn(0f, 1f)
                        val raw = (1f - fraction * 2f) * range
                        val snapped = snapGain(raw, range)
                        if (abs(snapped - last) > 0.001f) {
                            // A tick per step, and the step at zero is the one
                            // people are aiming for when they undo a band.
                            haptics.play(Haptic.Tick)
                            last = snapped
                            currentOnChange(snapped)
                        }
                    }
                    report(down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        if (change.positionChanged()) {
                            change.consume()
                            report(change.position)
                        }
                    }
                }
            },
    ) {
        val inset = KNOB_RADIUS.toPx()
        val usable = size.height - inset * 2
        val centreY = inset + usable / 2
        val trackWidth = TRACK_WIDTH.toPx()
        val centreX = size.width / 2
        val knobY = inset + usable * (1f - (value / range + 1f) / 2f)

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(centreX - trackWidth / 2, inset),
            size = Size(trackWidth, usable),
            cornerRadius = CornerRadius(trackWidth / 2),
        )
        if (abs(value) > 0.05f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(centreX - trackWidth / 2, minOf(centreY, knobY)),
                size = Size(trackWidth, abs(centreY - knobY)),
                cornerRadius = CornerRadius(trackWidth / 2),
            )
        }
        // The zero line, drawn over the track so it survives a full-scale fill.
        drawLine(
            color = trackColor.copy(alpha = 0.9f),
            start = Offset(centreX - trackWidth, centreY),
            end = Offset(centreX + trackWidth, centreY),
            strokeWidth = 1.dp.toPx(),
        )
        drawCircle(
            color = Color.Black.copy(alpha = 0.18f),
            radius = inset + 1.5f,
            center = Offset(centreX, knobY + 1.5f),
        )
        drawCircle(color = knobColor, radius = inset, center = Offset(centreX, knobY))
    }
}

/**
 * Half-decibel steps, with a wider one at zero.
 *
 * Flat is the value a band gets dragged back to far more often than any other,
 * and it is the one value a finger cannot hit reliably on a 150 dp travel — so
 * it is given a detent to fall into rather than a coordinate to find.
 */
private fun snapGain(raw: Float, range: Float): Float {
    if (abs(raw) < ZERO_DETENT_DB) return 0f
    return ((raw * 2f).roundToInt() / 2f).coerceIn(-range, range)
}

private fun formatGain(value: Float): String = when {
    abs(value) < 0.05f -> "0"
    value > 0 -> "+" + trimGain(value)
    else -> trimGain(value)
}

/** "+6" rather than "+6.0", but "+6.5" when the half matters. */
private fun trimGain(value: Float): String =
    if (abs(value - value.roundToInt()) < 0.05f) {
        value.roundToInt().toString()
    } else {
        String.format(Locale.getDefault(), "%.1f", value)
    }

/** "60", "2.5k", "14k" — the labels a hardware equaliser prints. */
private fun formatFrequency(hz: Float): String = when {
    hz < 1_000f -> hz.roundToInt().toString()
    hz % 1_000f == 0f -> "${(hz / 1_000f).roundToInt()}k"
    else -> String.format(Locale.getDefault(), "%.1fk", hz / 1_000f)
}

// ---- Balance ---------------------------------------------------------------

/**
 * L and R with the trim between them, and a detent at centre for the same
 * reason [snapGain] has one: dead centre is where this spends its life, and it
 * is the one position a drag cannot land on by aim alone.
 */
@Composable
private fun BalanceControl(
    balance: Float,
    enabled: Boolean,
    onChange: (Float) -> Unit,
) {
    val haptics = rememberHaptics()
    val trackColor = MaterialTheme.colorScheme.outline
    val fillColor = MaterialTheme.colorScheme.primary
    val knobColor = MaterialTheme.colorScheme.background
    // See [TonePad]: the gesture block outlives the composition that made it.
    val latest by rememberUpdatedState(balance)
    val currentOnChange by rememberUpdatedState(onChange)

    Column(Modifier.padding(horizontal = ROW_INSET, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.equalizer_balance_left),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = String.format(Locale.getDefault(), "%.2f", balance),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.equalizer_balance_right),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(KNOB_RADIUS * 2 + 8.dp)
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        var last = latest
                        fun report(offset: Offset) {
                            val inset = KNOB_RADIUS.toPx()
                            val usable = (size.width - inset * 2).coerceAtLeast(1f)
                            val fraction = ((offset.x - inset) / usable).coerceIn(0f, 1f)
                            val raw = fraction * 2f - 1f
                            val snapped = if (abs(raw) < BALANCE_DETENT) 0f else raw
                            if (abs(snapped - last) > 0.004f) {
                                if (snapped == 0f && last != 0f) haptics.play(Haptic.Tick)
                                last = snapped
                                currentOnChange(snapped)
                            }
                        }
                        report(down.position)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            if (change.positionChanged()) {
                                change.consume()
                                report(change.position)
                            }
                        }
                    }
                },
        ) {
            val inset = KNOB_RADIUS.toPx()
            val usable = size.width - inset * 2
            val centreY = size.height / 2
            val centreX = inset + usable / 2
            val trackHeight = TRACK_WIDTH.toPx()
            val knobX = inset + usable * (balance + 1f) / 2f

            drawRoundRect(
                color = trackColor,
                topLeft = Offset(inset, centreY - trackHeight / 2),
                size = Size(usable, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2),
            )
            if (abs(balance) > 0.004f) {
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(minOf(centreX, knobX), centreY - trackHeight / 2),
                    size = Size(abs(centreX - knobX), trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2),
                )
            }
            drawCircle(
                color = Color.Black.copy(alpha = 0.18f),
                radius = inset + 1.5f,
                center = Offset(knobX, centreY + 1.5f),
            )
            drawCircle(color = knobColor, radius = inset, center = Offset(knobX, centreY))
        }
    }
}

// ---- Presets ---------------------------------------------------------------

@Composable
private fun PresetSheet(selected: EqualizerPreset, onSelect: (EqualizerPreset) -> Unit) {
    val haptics = rememberHaptics()
    Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        Text(
            text = stringResource(R.string.equalizer_preset),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, bottom = 14.dp),
        )
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outline,
        )
        // Seventeen curves is taller than the sheet on most phones, and laid
        // out straight the ones past the fold were simply unreachable. The
        // title and its rule stay put while the list underneath scrolls;
        // `fill = false` keeps a short list from stretching the sheet to the
        // full height it is allowed.
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            EqualizerPreset.entries.forEach { preset ->
                // Custom is a state the bands can be in, not a curve anyone can
                // choose, so it is only ever shown when it is the one in force.
                if (preset == EqualizerPreset.CUSTOM && selected != EqualizerPreset.CUSTOM) {
                    return@forEach
                }
                val chosen = preset == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = preset != EqualizerPreset.CUSTOM) {
                            haptics.play(Haptic.Select)
                            onSelect(preset)
                        }
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = preset.localizedLabel(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    if (chosen) {
                        Icon(
                            SfIcons.Check,
                            contentDescription = stringResource(R.string.selected),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
        }
        }
    }
}

@Composable
private fun EqualizerMode.localizedLabel(): String = stringResource(
    when (this) {
        EqualizerMode.DYNAMIC -> R.string.equalizer_dynamic
        EqualizerMode.MANUAL -> R.string.equalizer_manual
    },
)

@Composable
private fun EqualizerPreset.localizedLabel(): String = stringResource(
    when (this) {
        EqualizerPreset.FLAT -> R.string.eq_preset_flat
        EqualizerPreset.ACOUSTIC -> R.string.eq_preset_acoustic
        EqualizerPreset.BASS_BOOST -> R.string.eq_preset_bass_boost
        EqualizerPreset.BASS_CUT -> R.string.eq_preset_bass_cut
        EqualizerPreset.VOCAL -> R.string.eq_preset_vocal
        EqualizerPreset.TREBLE_BOOST -> R.string.eq_preset_treble_boost
        EqualizerPreset.TREBLE_CUT -> R.string.eq_preset_treble_cut
        EqualizerPreset.LOUDNESS -> R.string.eq_preset_loudness
        EqualizerPreset.SPOKEN_WORD -> R.string.eq_preset_spoken_word
        EqualizerPreset.ELECTRONIC -> R.string.eq_preset_electronic
        EqualizerPreset.ROCK -> R.string.eq_preset_rock
        EqualizerPreset.HIP_HOP -> R.string.eq_preset_hip_hop
        EqualizerPreset.JAZZ -> R.string.eq_preset_jazz
        EqualizerPreset.CLASSICAL -> R.string.eq_preset_classical
        EqualizerPreset.SMALL_SPEAKERS -> R.string.eq_preset_small_speakers
        EqualizerPreset.LATE_NIGHT -> R.string.eq_preset_late_night
        EqualizerPreset.CUSTOM -> R.string.eq_preset_custom
    },
)

private val PAD_HEIGHT = 230.dp
private val PUCK_RADIUS = 19.dp
private val DOT_RADIUS = 2.5.dp
private val FADER_HEIGHT = 150.dp
private val FADER_WIDTH = 34.dp
private val TRACK_WIDTH = 5.dp
private val KNOB_RADIUS = 10.dp

/** How close to flat a band has to be dragged before it snaps there. */
private const val ZERO_DETENT_DB = 0.6f

/** Same, for the balance trim's own centre. */
private const val BALANCE_DETENT = 0.04f
