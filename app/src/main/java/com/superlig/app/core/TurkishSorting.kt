package com.superlig.app.core

import java.text.Collator
import java.util.Locale

/**
 * Türkçe alfabe kurallarına (Ç, Ğ, İ, I, Ö, Ş, Ü) tam duyarlı sıralama ve arama yardımcıları.
 */
object TurkishSorting {
    private val trLocale = Locale("tr", "TR")

    fun newTurkishCollator(): Collator = Collator.getInstance(trLocale).apply {
        strength = Collator.PRIMARY
    }

    fun compareTurkish(a: String, b: String): Int {
        val collator = Collator.getInstance(trLocale).apply {
            strength = Collator.SECONDARY
        }
        return collator.compare(a, b)
    }

    fun normalizeForSearch(text: String): String {
        return text.trim().lowercase(trLocale)
    }
}
