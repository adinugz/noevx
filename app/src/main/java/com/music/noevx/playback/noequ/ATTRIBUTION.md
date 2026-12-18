# JadOO DSP engine — attribution

The DSP engine files in this folder (DspEngine, DigitalFilterEngine,
EqBands, LoudnessContour, SbcEngine, DpResponse, DeviceType, DbfbMode, HdrMode,
SurroundMode, PeqBandCodec) are from JadOO DSP v1.7.1 by
Rudraksh Chatterjee, used under the GNU General Public License v3.0.

Source: https://github.com/rudrakshchatterjee3-creator/JadOO-DSP
(commit aa02ce6, tag v1.7.1). The full licence text is the LICENSE
file at the root of this repository; noevx itself is GPL-3.0.

Local changes, kept minimal: package renamed to
com.music.noevx.playback.noequ, Android string-resource label members
removed (noevx has its own UI strings), and the noevx-side
DeviceType.crossfeedFactor() extension retained at the end of
DeviceType.kt. NoequBridge.kt is noevx's own adapter and is not part
of JadOO DSP. The 27-band FineEqBands/PreEqResample objects ship
inside EqBands.kt because DspEngine references them internally; the
27-band UI is not enabled in noevx.
