package com.romit.ramrojmel.data.voice

import com.romit.ramrojmel.data.db.TxType

data class ParsedVoiceTx(val amount: Double, val type: TxType, val category: String, val note: String)

object VoiceParser {
    private fun normalizeDigits(text: String): String {
        val gujDigits = charArrayOf('૦', '૧', '૨', '૩', '૪', '૫', '૬', '૭', '૮', '૯')
        var result = text
        gujDigits.forEachIndexed { index, ch -> result = result.replace(ch, ('0' + index)) }
        return result
    }

    fun parse(rawSpeech: String): ParsedVoiceTx {
        val normalized = normalizeDigits(rawSpeech.trim())
        val amount = Regex("""(\d+(\.\d+)?)""").find(normalized)?.value?.toDoubleOrNull() ?: 0.0
        val lower = normalized.lowercase()
        val isIncome = listOf("jama", "income", "salary", "received", "જમા", "આવક", "પગાર", "મળ્યા").any { lower.contains(it) }

        val category = when {
            listOf("tea", "food", "lunch", "dinner", "shak", "ખોરાક", "ચા", "નાસ્તો", "શાક").any { lower.contains(it) } -> "Food / ખાણીપીણી"
            listOf("petrol", "fuel", "bus", "auto", "travel", "પેટ્રોલ", "મુસાફરી", "રીક્ષા").any { lower.contains(it) } -> "Travel / મુસાફરી"
            listOf("bill", "light", "recharge", "rent", "બિલ", "લાઈટ", "રિચાર્જ", "ભાડું").any { lower.contains(it) } -> "Bills / બિલ"
            listOf("medical", "doctor", "medicine", "દવા", "ડોક્ટર").any { lower.contains(it) } -> "Health / આરોગ્ય"
            isIncome -> "Income / આવક"
            else -> "General / સામાન્ય"
        }

        return ParsedVoiceTx(amount, if (isIncome) TxType.INCOME else TxType.EXPENSE, category, rawSpeech)
    }
}
