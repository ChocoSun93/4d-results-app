package com.fourdresults.app.model

import com.google.gson.annotations.SerializedName

enum class FourDOperator(
    val code: String,
    val displayName: String,
    val accentHex: Long
) {
    MAGNUM("magnum", "Magnum 4D", 0xFFF59E0B),
    TOTO("toto", "Sports Toto", 0xFFDC2626),
    DAMACAI("damacai", "Da Ma Cai", 0xFF2563EB),
    SINGAPORE("singapore", "Singapore 4D", 0xFF0284C7),
    SABAH("sabah", "Sabah 88", 0xFFEA580C),
    STC("stc", "Sandakan STC", 0xFF16A34A),
    CASHSWEEP("cashsweep", "CashSweep", 0xFF7C3AED);

    companion object {
        fun fromCode(code: String): FourDOperator? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

data class FourDDrawResult(
    val operator: FourDOperator,
    val drawNo: String,
    val drawDate: String,
    val firstPrize: String,
    val secondPrize: String,
    val thirdPrize: String,
    val specialPrizes: List<String>,
    val consolationPrizes: List<String>
)

data class DrawDateGroup(
    val dateLabel: String,
    val draws: List<FourDDrawResult>
)

data class PrizeMatch(
    val operator: FourDOperator,
    val number: String,
    val prizeTier: String
)

data class FourDApiResponse(
    @SerializedName("draws") val draws: List<FourDDrawDto>
)

data class FourDDrawDto(
    @SerializedName("operator") val operator: String,
    @SerializedName("draw_no") val drawNo: String,
    @SerializedName("draw_date") val drawDate: String,
    @SerializedName("first") val firstPrize: String,
    @SerializedName("second") val secondPrize: String,
    @SerializedName("third") val thirdPrize: String,
    @SerializedName("special") val specialPrizes: List<String>,
    @SerializedName("consolation") val consolationPrizes: List<String>
)
