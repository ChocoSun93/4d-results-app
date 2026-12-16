package com.fourdresults.app.data

import com.fourdresults.app.model.DrawDateGroup
import com.fourdresults.app.model.FourDDrawResult
import com.fourdresults.app.model.FourDOperator
import kotlinx.coroutines.delay

data class FetchResult(
    val dateGroups: List<DrawDateGroup>,
    val isSampleData: Boolean
)

interface FourDRepository {
    suspend fun fetchResults(): FetchResult
}

class HybridFourDRepository(
    private val apiService: FourDApiService = NetworkModule.apiService
) : FourDRepository {

    override suspend fun fetchResults(): FetchResult {
        if (NetworkModule.isConfigured()) {
            val response = apiService.getLatestResults()
            val mapped = response.draws.mapNotNull { dto ->
                val op = FourDOperator.fromCode(dto.operator) ?: return@mapNotNull null
                FourDDrawResult(
                    operator = op,
                    drawNo = dto.drawNo,
                    drawDate = dto.drawDate,
                    firstPrize = dto.firstPrize,
                    secondPrize = dto.secondPrize,
                    thirdPrize = dto.thirdPrize,
                    specialPrizes = dto.specialPrizes,
                    consolationPrizes = dto.consolationPrizes
                )
            }
            if (mapped.isNotEmpty()) {
                val grouped = mapped.groupBy { it.drawDate }
                    .map { (date, list) -> DrawDateGroup(dateLabel = date, draws = list) }
                return FetchResult(dateGroups = grouped, isSampleData = false)
            }
        }

        delay(200)
        return FetchResult(
            dateGroups = listOf(
                DrawDateGroup("Latest Draw (Preview)", sampleDraws("Latest Draw", 0)),
                DrawDateGroup("Previous Draw (Preview)", sampleDraws("Previous Draw", 1)),
                DrawDateGroup("2 Draws Ago (Preview)", sampleDraws("2 Draws Ago", 2))
            ),
            isSampleData = true
        )
    }

    private fun sampleDraws(dateLabel: String, offset: Int): List<FourDDrawResult> {
        val shift = offset * 111
        fun shiftNum(base: String): String {
            val n = (base.toIntOrNull() ?: 0) + shift
            return (n % 10000).toString().padStart(4, '0')
        }
        return listOf(
            FourDDrawResult(
                operator = FourDOperator.MAGNUM,
                drawNo = "${12 - offset}/26",
                drawDate = dateLabel,
                firstPrize = shiftNum("4829"),
                secondPrize = shiftNum("1053"),
                thirdPrize = shiftNum("7741"),
                specialPrizes = listOf("2310", "5591", "8842", "0194", "6372", "9405", "3188", "7026", "4419", "1630").map(::shiftNum),
                consolationPrizes = listOf("0842", "1927", "3451", "5088", "6193", "7240", "8315", "9562", "2704", "4911").map(::shiftNum)
            ),
            FourDDrawResult(
                operator = FourDOperator.TOTO,
                drawNo = "${5984 - offset}/26",
                drawDate = dateLabel,
                firstPrize = shiftNum("9134"),
                secondPrize = shiftNum("2607"),
                thirdPrize = shiftNum("5812"),
                specialPrizes = listOf("1409", "3921", "6745", "8032", "0517", "2284", "4690", "7351", "9816", "5103").map(::shiftNum),
                consolationPrizes = listOf("0294", "1758", "3062", "4481", "5920", "6314", "7809", "8547", "9023", "1165").map(::shiftNum)
            ),
            FourDDrawResult(
                operator = FourDOperator.DAMACAI,
                drawNo = "${5810 - offset}/26",
                drawDate = dateLabel,
                firstPrize = shiftNum("3075"),
                secondPrize = shiftNum("8419"),
                thirdPrize = shiftNum("6290"),
                specialPrizes = listOf("0912", "1843", "2765", "3508", "4196", "5327", "6841", "7490", "8205", "9634").map(::shiftNum),
                consolationPrizes = listOf("1028", "2394", "3710", "4852", "5169", "6407", "7931", "8156", "9380", "0472").map(::shiftNum)
            ),
            FourDDrawResult(
                operator = FourDOperator.SINGAPORE,
                drawNo = "${5240 - offset}",
                drawDate = dateLabel,
                firstPrize = shiftNum("6502"),
                secondPrize = shiftNum("1389"),
                thirdPrize = shiftNum("4721"),
                specialPrizes = listOf("0731", "1590", "2486", "3812", "4905", "5624", "6178", "7349", "8063", "9215").map(::shiftNum),
                consolationPrizes = listOf("0384", "1629", "2950", "3147", "4268", "5891", "6703", "7412", "8536", "9940").map(::shiftNum)
            ),
            FourDDrawResult(
                operator = FourDOperator.SABAH,
                drawNo = "${312 - offset}/26",
                drawDate = dateLabel,
                firstPrize = shiftNum("7410"),
                secondPrize = shiftNum("2904"),
                thirdPrize = shiftNum("5368"),
                specialPrizes = listOf("0185", "1942", "2637", "3401", "4879", "5210", "6593", "7046", "8325", "9714").map(::shiftNum),
                consolationPrizes = listOf("0561", "1298", "2473", "3890", "4125", "5642", "6907", "7384", "8159", "9430").map(::shiftNum)
            ),
            FourDDrawResult(
                operator = FourDOperator.STC,
                drawNo = "${204 - offset}/26",
                drawDate = dateLabel,
                firstPrize = shiftNum("1982"),
                secondPrize = shiftNum("6045"),
                thirdPrize = shiftNum("8371"),
                specialPrizes = listOf("0412", "1736", "2589", "3904", "4621", "5178", "6830", "7295", "8463", "9057").map(::shiftNum),
                consolationPrizes = listOf("0723", "1450", "2816", "3397", "4902", "5514", "6189", "7640", "8275", "9831").map(::shiftNum)
            ),
            FourDDrawResult(
                operator = FourDOperator.CASHSWEEP,
                drawNo = "${158 - offset}/26",
                drawDate = dateLabel,
                firstPrize = shiftNum("5209"),
                secondPrize = shiftNum("8734"),
                thirdPrize = shiftNum("1460"),
                specialPrizes = listOf("0648", "1325", "2971", "3180", "4503", "5962", "6417", "7854", "8096", "9341").map(::shiftNum),
                consolationPrizes = listOf("0915", "1682", "2340", "3759", "4028", "5471", "6893", "7126", "8604", "9572").map(::shiftNum)
            )
        )
    }
}
