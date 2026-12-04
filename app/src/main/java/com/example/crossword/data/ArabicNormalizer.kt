package com.example.crossword.data

object ArabicNormalizer {

  private val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u0640]")

  fun normalizeChar(ch: Char): Char =
    when (ch) {
      'أ', 'إ', 'آ', 'ٱ' -> 'ا'
      'ة' -> 'ه'
      'ى' -> 'ي'
      'ؤ', 'ئ' -> 'ء'
      else -> ch
    }

  fun cleanSingleLetter(input: String): Char? {
    val stripped = diacriticsRegex.replace(input, "").trim()
    return stripped.firstOrNull { isArabicLetter(it) }
  }

  fun isArabicLetter(ch: Char): Boolean = ch in '\u0621'..'\u064A'

  fun matches(entered: Char?, expected: Char, strictOrthography: Boolean): Boolean {
    if (entered == null) return false
    if (entered == expected) return true
    if (strictOrthography) return false
    return normalizeChar(entered) == normalizeChar(expected)
  }

  fun orthographyHintFor(answer: String): String? {
    val hasSpecialAlif = answer.any { it == 'أ' || it == 'إ' || it == 'آ' }
    val hasTaMarbuta = answer.endsWith('ة')
    val hasHamza = answer.any { it == 'ء' || it == 'ئ' || it == 'ؤ' }
    val hasAlifMaqsura = answer.endsWith('ى')

    val parts = mutableListOf<String>()
    if (hasSpecialAlif) parts.add("تتضمن ألفاً مهموزة")
    if (hasTaMarbuta) parts.add("تنتهي بتاء مربوطة (ة)")
    if (hasHamza) parts.add("تتضمن همزة")
    if (hasAlifMaqsura) parts.add("تنتهي بألف مقصورة (ى)")

    return if (parts.isEmpty()) null else "تنبيه إملائي: " + parts.joinToString(" • ")
  }
}
