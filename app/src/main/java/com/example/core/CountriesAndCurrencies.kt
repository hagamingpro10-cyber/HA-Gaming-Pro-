package com.example.core

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

data class AfricanCountryOption(
    val name: String,
    val flag: String,
    val defaultCurrencyCode: String
)

data class CurrencyOption(
    val code: String,
    val label: String,
    val symbol: String,
    val flag: String,
    /** Approximate exchange rate: 1 XOF (FCFA) = ratePerXof target currency */
    val ratePerXof: Double,
    val decimals: Int = 2,
    val symbolAfter: Boolean = true
)

object CountriesAndCurrencies {

    const val COUNTRY_NOT_LISTED_LABEL = "Autre pays (hors liste)"

    /** All 54 African countries with French names, flags, and default local currency code. */
    val AFRICAN_COUNTRIES: List<AfricanCountryOption> = listOf(
        AfricanCountryOption("Afrique du Sud", "🇿🇦", "ZAR"),
        AfricanCountryOption("Algérie", "🇩🇿", "DZD"),
        AfricanCountryOption("Angola", "🇦🇴", "AOA"),
        AfricanCountryOption("Bénin", "🇧🇯", "XOF"),
        AfricanCountryOption("Botswana", "🇧🇼", "BWP"),
        AfricanCountryOption("Burkina Faso", "🇧🇫", "XOF"),
        AfricanCountryOption("Burundi", "🇧🇮", "BIF"),
        AfricanCountryOption("Cameroun", "CM".toFlag(), "XAF"),
        AfricanCountryOption("Cap-Vert", "🇨🇻", "CVE"),
        AfricanCountryOption("Comores", "🇰🇲", "KMF"),
        AfricanCountryOption("Congo-Brazzaville", "🇨🇬", "XAF"),
        AfricanCountryOption("Côte d'Ivoire", "🇨🇮", "XOF"),
        AfricanCountryOption("Djibouti", "🇩🇯", "DJF"),
        AfricanCountryOption("Égypte", "🇪🇬", "EGP"),
        AfricanCountryOption("Érythrée", "🇪🇷", "USD"),
        AfricanCountryOption("Eswatini", "🇸🇿", "ZAR"),
        AfricanCountryOption("Éthiopie", "🇪🇹", "ETB"),
        AfricanCountryOption("Gabon", "🇬🇦", "XAF"),
        AfricanCountryOption("Gambie", "🇬🇲", "GMD"),
        AfricanCountryOption("Ghana", "🇬🇭", "GHS"),
        AfricanCountryOption("Guinée", "🇬🇳", "GNF"),
        AfricanCountryOption("Guinée-Bissau", "🇬🇼", "XOF"),
        AfricanCountryOption("Guinée équatoriale", "🇬🇶", "XAF"),
        AfricanCountryOption("Kenya", "🇰🇪", "KES"),
        AfricanCountryOption("Lesotho", "🇱🇸", "ZAR"),
        AfricanCountryOption("Liberia", "🇱🇷", "LRD"),
        AfricanCountryOption("Libye", "🇱🇾", "LYD"),
        AfricanCountryOption("Madagascar", "🇲🇬", "MGA"),
        AfricanCountryOption("Malawi", "🇲🇼", "MWK"),
        AfricanCountryOption("Mali", "🇲🇱", "XOF"),
        AfricanCountryOption("Maroc", "🇲🇦", "MAD"),
        AfricanCountryOption("Maurice", "🇲🇺", "MUR"),
        AfricanCountryOption("Mauritanie", "🇲🇷", "MRU"),
        AfricanCountryOption("Mozambique", "🇲🇿", "MZN"),
        AfricanCountryOption("Namibie", "🇳🇦", "ZAR"),
        AfricanCountryOption("Niger", "🇳🇪", "XOF"),
        AfricanCountryOption("Nigeria", "🇳🇬", "NGN"),
        AfricanCountryOption("Ouganda", "🇺🇬", "UGX"),
        AfricanCountryOption("République centrafricaine", "🇨🇫", "XAF"),
        AfricanCountryOption("RDC (Congo-Kinshasa)", "🇨🇩", "CDF"),
        AfricanCountryOption("Rwanda", "🇷🇼", "RWF"),
        AfricanCountryOption("São Tomé-et-Príncipe", "🇸🇹", "EUR"),
        AfricanCountryOption("Sénégal", "🇸🇳", "XOF"),
        AfricanCountryOption("Seychelles", "🇸🇨", "SCR"),
        AfricanCountryOption("Sierra Leone", "🇸🇱", "SLL"),
        AfricanCountryOption("Somalie", "🇸🇴", "USD"),
        AfricanCountryOption("Soudan", "🇸🇩", "USD"),
        AfricanCountryOption("Soudan du Sud", "🇸🇸", "USD"),
        AfricanCountryOption("Tanzanie", "🇹🇿", "TZS"),
        AfricanCountryOption("Tchad", "🇹🇩", "XAF"),
        AfricanCountryOption("Togo", "🇹🇬", "XOF"),
        AfricanCountryOption("Tunisie", "🇹🇳", "TND"),
        AfricanCountryOption("Zambie", "🇿🇲", "ZMW"),
        AfricanCountryOption("Zimbabwe", "🇿🇼", "USD")
    )

    /** Wide selection of African and international currencies (base reference = XOF FCFA). */
    val SUPPORTED_CURRENCIES: List<CurrencyOption> = listOf(
        CurrencyOption("XOF", "Franc CFA (UEMOA)", "FCFA", "🇨🇮", 1.0, decimals = 0),
        CurrencyOption("XAF", "Franc CFA (CEMAC)", "FCFA", "🇨🇲", 1.0, decimals = 0),
        CurrencyOption("EUR", "Euro", "€", "🇪🇺", 1.0 / 655.957, decimals = 2),
        CurrencyOption("USD", "Dollar américain", "$", "🇺🇸", 1.0 / 610.0, decimals = 2, symbolAfter = false),
        CurrencyOption("CAD", "Dollar canadien", "CA$", "🇨🇦", 1.0 / 445.0, decimals = 2, symbolAfter = false),
        CurrencyOption("GBP", "Livre sterling", "£", "🇬🇧", 1.0 / 775.0, decimals = 2, symbolAfter = false),
        CurrencyOption("CHF", "Franc suisse", "CHF", "🇨🇭", 1.0 / 690.0, decimals = 2),
        CurrencyOption("GNF", "Franc guinéen", "GNF", "🇬🇳", 14.1, decimals = 0),
        CurrencyOption("NGN", "Naira nigérian", "₦", "🇳🇬", 2.60, decimals = 0, symbolAfter = false),
        CurrencyOption("GHS", "Cedi ghanéen", "GH₵", "🇬🇭", 0.0255, decimals = 2, symbolAfter = false),
        CurrencyOption("MAD", "Dirham marocain", "MAD", "🇲🇦", 0.0164, decimals = 2),
        CurrencyOption("DZD", "Dinar algérien", "DZD", "🇩🇿", 0.220, decimals = 0),
        CurrencyOption("TND", "Dinar tunisien", "TND", "🇹🇳", 0.00515, decimals = 2),
        CurrencyOption("EGP", "Livre égyptienne", "EGP", "🇪🇬", 0.081, decimals = 2),
        CurrencyOption("LYD", "Dinar libyen", "LYD", "🇱🇾", 0.008, decimals = 2),
        CurrencyOption("MRU", "Ouguiya mauritanien", "MRU", "🇲🇷", 0.065, decimals = 2),
        CurrencyOption("CDF", "Franc congolais", "FC", "🇨🇩", 4.65, decimals = 0),
        CurrencyOption("RWF", "Franc rwandais", "RWF", "🇷🇼", 2.25, decimals = 0),
        CurrencyOption("BIF", "Franc burundais", "BIF", "🇧🇮", 4.75, decimals = 0),
        CurrencyOption("KES", "Shilling kényan", "KSh", "🇰🇪", 0.212, decimals = 0),
        CurrencyOption("UGX", "Shilling ougandais", "UGX", "🇺🇬", 6.05, decimals = 0),
        CurrencyOption("TZS", "Shilling tanzanien", "TZS", "🇹🇿", 4.35, decimals = 0),
        CurrencyOption("ZAR", "Rand sud-africain", "R", "🇿🇦", 0.030, decimals = 2, symbolAfter = false),
        CurrencyOption("MGA", "Ariary malgache", "Ar", "🇲🇬", 7.45, decimals = 0),
        CurrencyOption("MUR", "Roupie mauricienne", "MUR", "🇲🇺", 0.076, decimals = 2),
        CurrencyOption("CVE", "Escudo cap-verdien", "CVE", "🇨🇻", 0.168, decimals = 0),
        CurrencyOption("ETB", "Birr éthiopien", "ETB", "🇪🇹", 0.20, decimals = 2),
        CurrencyOption("AOA", "Kwanza angolais", "Kz", "🇦🇴", 1.50, decimals = 0),
        CurrencyOption("MZN", "Metical mozambicain", "MT", "🇲🇿", 0.105, decimals = 2),
        CurrencyOption("ZMW", "Kwacha zambien", "ZMW", "🇿🇲", 0.044, decimals = 2),
        CurrencyOption("BWP", "Pula botswanais", "P", "🇧🇼", 0.022, decimals = 2),
        CurrencyOption("KMF", "Franc comorien", "KMF", "🇰🇲", 0.75, decimals = 0),
        CurrencyOption("DJF", "Franc djiboutien", "DJF", "🇩🇯", 0.29, decimals = 0),
        CurrencyOption("GMD", "Dalasi gambien", "GMD", "🇬🇲", 0.115, decimals = 2),
        CurrencyOption("LRD", "Dollar libérien", "LRD", "🇱🇷", 0.31, decimals = 0),
        CurrencyOption("MWK", "Kwacha malawite", "MWK", "🇲🇼", 2.85, decimals = 0),
        CurrencyOption("SCR", "Roupie seychelloise", "SCR", "🇸🇨", 0.023, decimals = 2),
        CurrencyOption("SLL", "Leone sierra-léonais", "SLE", "🇸🇱", 0.037, decimals = 2)
    )

    fun findCurrency(code: String?): CurrencyOption {
        val clean = code?.trim()?.uppercase(Locale.US).orEmpty()
        return SUPPORTED_CURRENCIES.firstOrNull { it.code == clean } ?: SUPPORTED_CURRENCIES.first()
    }

    fun defaultCurrencyForCountry(countryName: String): CurrencyOption? {
        val clean = countryName.trim()
        if (clean.isEmpty()) return null
        val match = AFRICAN_COUNTRIES.firstOrNull {
            it.name.equals(clean, ignoreCase = true)
        } ?: return null
        return SUPPORTED_CURRENCIES.firstOrNull { it.code == match.defaultCurrencyCode }
    }

    fun formatAmountFromFcfa(amountFcfa: Long, currencyCode: String?): String {
        val currency = findCurrency(currencyCode)
        val converted = amountFcfa.toDouble() * currency.ratePerXof
        val symbols = DecimalFormatSymbols(Locale.FRANCE).apply {
            groupingSeparator = ' '
            decimalSeparator = ','
        }
        val formattedNumber = if (currency.decimals <= 0) {
            val rounded = kotlin.math.round(converted).toLong()
            DecimalFormat("#,##0", symbols).format(rounded)
        } else {
            DecimalFormat("#,##0.00", symbols).format(converted)
        }
        return if (currency.symbolAfter) {
            "$formattedNumber ${currency.symbol}"
        } else {
            "${currency.symbol}$formattedNumber"
        }
    }

    fun formatPlanPriceWithRef(amountFcfa: Long, currencyCode: String?): String {
        val currency = findCurrency(currencyCode)
        val local = formatAmountFromFcfa(amountFcfa, currency.code)
        return if (currency.code == "XOF" || currency.code == "XAF") {
            local
        } else {
            "$local (≈ $amountFcfa FCFA)"
        }
    }

    private fun String.toFlag(): String {
        if (length != 2) return "🌍"
        val first = Character.codePointAt(uppercase(Locale.US), 0) - 0x41 + 0x1F1E6
        val second = Character.codePointAt(uppercase(Locale.US), 1) - 0x41 + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }
}
