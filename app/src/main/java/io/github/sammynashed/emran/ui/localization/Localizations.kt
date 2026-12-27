package io.github.sammynashed.emran.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf

object Localizations {
    private val translations = mapOf(
        "dhikr_new_tasbih" to mapOf("en" to "New Tasbih Counter", "ar" to "عداد تسبيح جديد", "id" to "Penghitung Tasbih Baru"),
        "dhikr_create" to mapOf("en" to "Create", "ar" to "إنشاء العداد", "id" to "Buat"),
        "dhikr_cancel" to mapOf("en" to "Cancel", "ar" to "إلغاء", "id" to "Batal"),
        "dhikr_arabic_req" to mapOf("en" to "Arabic Text (Required)", "ar" to "النص العربي (مطلوب)", "id" to "Teks Arab (Wajib)"),
        "dhikr_trans_opt" to mapOf("en" to "English Translation (Optional)", "ar" to "الترجمة أو التفسير (اختياري)", "id" to "Terjemahan (Opsional)"),
        "dhikr_target_goal" to mapOf("en" to "Target Goal", "ar" to "العدد المستهدف", "id" to "Target Jumlah"),
        "quran_err_fmt" to mapOf("en" to "Error: %s", "ar" to "خطأ: %s"),
        "quran_retry" to mapOf("en" to "Retry", "ar" to "أعد المحاولة", "id" to "Coba lagi"),
    )

    fun string(key: String, lang: String, default: String = key): String {
        return translations[key]?.get(lang) ?: translations[key]?.get("en") ?: default
    }
}

/** The app language: "id" (Bahasa Indonesia, the default for new installs), "en" or "ar". */
val LocalAppLanguage = compositionLocalOf { "id" }

@Composable
@ReadOnlyComposable
fun String.toAppNumerals(): String {
    return this.map { char ->
        when (char) {
            '٠' -> '0'
            '١' -> '1'
            '٢' -> '2'
            '٣' -> '3'
            '٤' -> '4'
            '٥' -> '5'
            '٦' -> '6'
            '٧' -> '7'
            '٨' -> '8'
            '٩' -> '9'
            else -> char
        }
    }.joinToString("")
}

@Composable
@ReadOnlyComposable
fun Int.toAppNumerals(): String = this.toString().toAppNumerals()

@Composable
@ReadOnlyComposable
fun Long.toAppNumerals(): String = this.toString().toAppNumerals()

@Composable
fun Text(
    text: String,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    color: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    fontSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    fontStyle: androidx.compose.ui.text.font.FontStyle? = null,
    fontWeight: androidx.compose.ui.text.font.FontWeight? = null,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    textDecoration: androidx.compose.ui.text.style.TextDecoration? = null,
    textAlign: androidx.compose.ui.text.style.TextAlign? = null,
    lineHeight: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    overflow: androidx.compose.ui.text.style.TextOverflow = androidx.compose.ui.text.style.TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (androidx.compose.ui.text.TextLayoutResult) -> Unit = {},
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current,
    bypassNumerals: Boolean = false
) {
    // Bahasa Indonesia: screens hand this their English string; IndonesianUi translates the
    // main ones centrally (see Indonesian.kt). Arabic and English pass through unchanged.
    val shown = if (LocalAppLanguage.current == "id") IndonesianUi.translate(text) else text
    androidx.compose.material3.Text(
        text = if (bypassNumerals) shown else shown.toAppNumerals(),
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = { r -> reportOverflow(r, maxLines, overflow); onTextLayout(r) },
        style = style
    )
}

@Composable
fun Text(
    text: androidx.compose.ui.text.AnnotatedString,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    color: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    fontSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    fontStyle: androidx.compose.ui.text.font.FontStyle? = null,
    fontWeight: androidx.compose.ui.text.font.FontWeight? = null,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    textDecoration: androidx.compose.ui.text.style.TextDecoration? = null,
    textAlign: androidx.compose.ui.text.style.TextAlign? = null,
    lineHeight: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    overflow: androidx.compose.ui.text.style.TextOverflow = androidx.compose.ui.text.style.TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (androidx.compose.ui.text.TextLayoutResult) -> Unit = {},
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current,
    bypassNumerals: Boolean = false
) {
    val translated = if (LocalAppLanguage.current == "id") IndonesianUi.translate(text.text) else text.text
    val formattedText = if (bypassNumerals) translated else translated.toAppNumerals()
    val builder = androidx.compose.ui.text.AnnotatedString.Builder(formattedText)
    // Spans only line up when nothing was translated (same length); a translated line
    // (e.g. the Home countdown) is shown plain rather than with shifted styles.
    if (translated.length == text.text.length) {
        text.spanStyles.forEach { builder.addStyle(it.item, it.start, it.end) }
        text.paragraphStyles.forEach { builder.addStyle(it.item, it.start, it.end) }
        text.getStringAnnotations(0, text.length).forEach { builder.addStringAnnotation(it.tag, it.item, it.start, it.end) }
    }
    
    androidx.compose.material3.Text(
        text = builder.toAnnotatedString(),
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = { r -> reportOverflow(r, maxLines, overflow); onTextLayout(r) },
        style = style
    )
}



/**
 * Debug builds only: any text that does not fit the room it was given (cut off, running into its neighbour,
 * or shortened with "…") reports itself in logcat under TEXTCLIP, so a sweep over every screen and font size
 * can prove nothing breaks instead of hoping a screenshot catches it.
 */
private val reported = java.util.Collections.synchronizedSet(HashSet<String>())

private fun reportOverflow(
    r: androidx.compose.ui.text.TextLayoutResult,
    maxLines: Int,
    overflow: androidx.compose.ui.text.style.TextOverflow,
) {
    if (!io.github.sammynashed.emran.BuildConfig.DEBUG || !r.hasVisualOverflow) return
    val kind = when {
        overflow == androidx.compose.ui.text.style.TextOverflow.Ellipsis -> "TRUNC"  // shortened with "…"
        r.didOverflowWidth -> "CUT-W"  // runs past its box sideways (into a neighbour)
        else -> "CUT-H"  // lines cut off at the top or bottom
    }
    val line = "$kind \"${r.layoutInput.text.text.replace('\n', ' ').take(48)}\" box=${r.layoutInput.constraints.maxWidth}x${r.layoutInput.constraints.maxHeight}"
    if (!reported.add(line)) return  // Home redraws every second: say each problem once per launch
    android.util.Log.w(
        "TEXTCLIP",
        "$kind \"${r.layoutInput.text.text.replace('\n', ' ').take(48)}\" size=${r.size} box=${r.layoutInput.constraints.maxWidth}x${r.layoutInput.constraints.maxHeight} lines=${r.lineCount}/$maxLines",
    )
}
