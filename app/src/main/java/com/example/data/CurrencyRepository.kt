package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CurrencyInfo(
    val code: String,
    val name: String,
    val symbol: String
)

object SupportedCurrencies {
    val catalog: List<CurrencyInfo> = listOf(
        CurrencyInfo("USD", "US Dollar", "$"),
        CurrencyInfo("EUR", "Euro", "€"),
        CurrencyInfo("GBP", "British Pound", "£"),
        CurrencyInfo("INR", "Indian Rupee", "₹"),
        CurrencyInfo("JPY", "Japanese Yen", "¥"),
        CurrencyInfo("CAD", "Canadian Dollar", "CA$"),
        CurrencyInfo("AUD", "Australian Dollar", "A$"),
        CurrencyInfo("CHF", "Swiss Franc", "CHF"),
        CurrencyInfo("CNY", "Chinese Yuan", "¥"),
        CurrencyInfo("SGD", "Singapore Dollar", "S$"),
        CurrencyInfo("AED", "UAE Dirham", "د.إ"),
        CurrencyInfo("SAR", "Saudi Riyal", "﷼"),
        CurrencyInfo("KRW", "South Korean Won", "₩"),
        CurrencyInfo("HKD", "Hong Kong Dollar", "HK$"),
        CurrencyInfo("NZD", "New Zealand Dollar", "NZ$"),
        CurrencyInfo("SEK", "Swedish Krona", "kr"),
        CurrencyInfo("NOK", "Norwegian Krone", "kr"),
        CurrencyInfo("DKK", "Danish Krone", "kr"),
        CurrencyInfo("MXN", "Mexican Peso", "MX$"),
        CurrencyInfo("BRL", "Brazilian Real", "R$"),
        CurrencyInfo("ZAR", "South African Rand", "R"),
        CurrencyInfo("TRY", "Turkish Lira", "₺"),
        CurrencyInfo("THB", "Thai Baht", "฿"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "RM"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "Rp"),
        CurrencyInfo("PHP", "Philippine Peso", "₱"),
        CurrencyInfo("PLN", "Polish Zloty", "zł"),
        CurrencyInfo("ILS", "Israeli Shekel", "₪"),
        CurrencyInfo("PKR", "Pakistani Rupee", "₨"),
        CurrencyInfo("BDT", "Bangladeshi Taka", "৳"),
        CurrencyInfo("EGP", "Egyptian Pound", "E£"),
        CurrencyInfo("NGN", "Nigerian Naira", "₦"),
        CurrencyInfo("KES", "Kenyan Shilling", "KSh"),
        CurrencyInfo("VND", "Vietnamese Dong", "₫")
    )

    private val byCode = catalog.associateBy { it.code }

    fun find(code: String): CurrencyInfo =
        byCode[code] ?: CurrencyInfo(code = code, name = code, symbol = code)
}

sealed interface RatesFetchResult {
    data class Live(val rates: Map<String, Double>, val updatedLabel: String) : RatesFetchResult
    data class Cached(val rates: Map<String, Double>, val updatedLabel: String) : RatesFetchResult
    data class Failure(val reason: String) : RatesFetchResult
}

class CurrencyRepository(
    private val api: ExchangeRateApi,
    private val prefs: ThemePreferencesRepository
) {
    private val moshi = Moshi.Builder().build()
    private val mapType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        java.lang.Double::class.java
    )
    private val mapAdapter = moshi.adapter<Map<String, Double>>(mapType)

    suspend fun loadCachedRates(): RatesFetchResult.Cached? {
        val snapshot = prefs.cachedRates.firstOrNull() ?: return null
        val parsed = runCatching { mapAdapter.fromJson(snapshot.json) }.getOrNull() ?: return null
        if (parsed.isEmpty()) return null
        val label = snapshot.dateLabel.ifBlank { formatTimestamp(snapshot.updatedAtMillis) }
        return RatesFetchResult.Cached(parsed, label)
    }

    suspend fun fetchLiveRates(): RatesFetchResult {
        return try {
            val response = api.getLatestRates("USD")
            if (response.result == "success" && response.rates.isNotEmpty()) {
                val now = System.currentTimeMillis()
                val label = formatTimestamp(now)
                val json = mapAdapter.toJson(response.rates)
                prefs.saveCachedRates(json = json, dateLabel = label, updatedAtMillis = now)
                RatesFetchResult.Live(rates = response.rates, updatedLabel = label)
            } else {
                loadCachedRates() ?: RatesFetchResult.Failure("Empty exchange rate response")
            }
        } catch (e: Exception) {
            loadCachedRates() ?: RatesFetchResult.Failure(e.localizedMessage ?: "Network unavailable")
        }
    }

    private fun formatTimestamp(millis: Long): String {
        if (millis <= 0L) return "Saved"
        val formatter = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
        return formatter.format(Date(millis))
    }
}
