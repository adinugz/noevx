package com.music.noevx.data.listentogether

/**
 * The public invite URL for a party, and the shapes that are accepted back.
 *
 * Shared because both applications have to agree on it exactly: a link built on one and opened on
 * the other must resolve to the same code, and a link that is not one of these shapes must be
 * refused on both rather than half-parsed into a join attempt.
 *
 * Two shapes are accepted: the worker's invite page (`$ORIGIN/invite/CODE`) and the app deep
 * link (`noevx://party/CODE`, optionally carrying `?server=`). The deep link is what the
 * invite page hands to a phone; accepting it here means pasting either form into a join
 * field resolves to the same code. The server query, when present, is deliberately not
 * honoured by parse: joining always uses the device's own default or custom server, so a
 * pasted link can never silently redirect a join to a stranger's server.
 */
object JamInvite {

    const val ORIGIN = "https://noevx.noenu.my.id"

    private const val OLD_ORIGIN = "https://noevx-lt.alexandrosastro.workers.dev"

    /** How many characters a party code carries. */
    const val CODE_LENGTH = 6

    /** The normalized party code, for either accepted invite shape, or null. */
    fun parse(value: String?): String? {
        val text = value?.trim() ?: return null
        val prefix = "$ORIGIN/invite/"
        val oldPrefix = "$OLD_ORIGIN/invite/"
        val raw = when {
            text.startsWith(prefix, ignoreCase = true) -> text.substring(prefix.length)
            text.startsWith(oldPrefix, ignoreCase = true) -> text.substring(oldPrefix.length)
            text.startsWith("noevx://party/", ignoreCase = true) -> text.substring("noevx://party/".length)
            else -> return null
        }
        val code = raw.substringBefore('?').substringBefore('#').trim()
        if (code.length != CODE_LENGTH || !code.all(Char::isLetterOrDigit)) return null
        return code.uppercase()
    }

    fun url(code: String): String = "$ORIGIN/invite/${code.uppercase()}"

    /** The app deep link for a party, as the invite page hands it out. */
    fun deepLink(code: String): String = "noevx://party/${code.uppercase()}?server=$ORIGIN"
}
