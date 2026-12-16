package com.fourdresults.app.data

import com.fourdresults.app.model.FourDDrawResult
import com.fourdresults.app.model.FourDOperator
import kotlinx.coroutines.delay

data class FetchResult(
    val draws: List<FourDDrawResult>,
    val isSampleData: Boolean
)

interface FourDRepository {
    suspend fun fetchLatestResults(): FetchResult
}

class HybridFourDRepository(
    private val apiService: FourDApiService = NetworkModule.apiService
) : FourDRepository {

    override suspend fun fetchLatestResults(): FetchResult {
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
                return FetchResult(draws = mapped, isSampleData = false)
            }
        }

        // Offline / unconfigured preview data for all 7 operators
        delay(200)
        return FetchResult(draws = sampleDraws(), isSampleData = true)
    }

    private fun sampleDraws(): List<FourDDrawResult> = listOf(
        FourDDrawResult(
            operator = FourDOperator.MAGNUM,
            drawNo = "012/26",
            drawDate = "Sample Preview Draw",
            firstPrize = "4829",
            secondPrize = "1053",
            thirdPrize = "7741",
            specialPrizes = listOf("2310", "5591", "8842", "0194", "6372", "9405", "3188", "7026", "4419", "1630"),
            consolationPrizes = listOf("0842", "1927", "3451", "5088", "6193", "7240", "8315", "9562", "2704", "4911")
        ),
        FourDDrawResult(
            operator = FourDOperator.TOTO,
            drawNo = "5984/26",
            drawDate = "Sample Preview Draw",
            firstPrize = "9134",
            secondPrize = "2607",
            thirdPrize = "5812",
            specialPrizes = listOf("1409", "3921", "6745", "8032", "0517", "2284", "4690", "7351", "9816", "5103"),
            consolationPrizes = listOf("0294", "1758", "3062", "4481", "5920", "6314", "7809", "8547", "9023", "1165")
        ),
        FourDDrawResult(
            operator = FourDOperator.DAMACAI,
            drawNo = "5810/26",
            drawDate = "Sample Preview Draw",
            firstPrize = "3075",
            secondPrize = "8419",
            thirdPrize = "6290",
            specialPrizes = listOf("0912", "1843", "2765", "3508", "4196", "5327", "6841", "7490", "8205", "9634"),
            consolationPrizes = listOf("1028", "2394", "3710", "4852", "5169", "6407", "7931", "8156", "9380", "0472")
        ),
        FourDDrawResult(
            operator = FourDOperator.SINGAPORE,
            drawNo = "5240",
            drawDate = "Sample Preview Draw",
            firstPrize = "6502",
            secondPrize = "1389",
            thirdPrize = "4721",
            specialPrizes = listOf("0731", "1590", "2486", "3812", "4905", "5624", "6178", "7349", "8063", "9215"),
            consolationPrizes = listOf("0384", "1629", "2950", "3147", "4268", "5891", "6703", "7412", "8536", "9940")
        ),
        FourDDrawResult(
            operator = FourDOperator.SABAH,
            drawNo = "312/26",
            drawDate = "Sample Preview Draw",
            firstPrize = "7410",
            secondPrize = "2904",
            thirdPrize = "5368",
            specialPrizes = listOf("0185", "1942", "2637", "3401", "4879", "5210", "6593", "7046", "8325", "9714"),
            consolationPrizes = listOf("0561", "1298", "2473", "3890", "4125", "5642", "6907", "7384", "8159", "9430")
        ),
        FourDDrawResult(
            operator = FourDOperator.STC,
            drawNo = "204/26",
            drawDate = "Sample Preview Draw",
            firstPrize = "1982",
            secondPrize = "6045",
            thirdPrize = "8371",
            specialPrizes = listOf("0412", "1736", "2589", "3904", "4621", "5178", "6830", "7295", "8463", "9057"),
            consolationPrizes = listOf("0723", "1450", "2816", "3397", "4902", "5514", "6189", "7640", "8275", "9831")
        ),
        FourDDrawResult(
            operator = FourDOperator.CASHSWEEP,
            drawNo = "158/26",
            drawDate = "Sample Preview Draw",
            firstPrize = "5209",
            secondPrize = "8734",
            thirdPrize = "1460",
            specialPrizes = listOf("0648", "1325", "2971", "3180", "4503", "5962", "6417", "7854", "8096", "9341"),
            consolationPrizes = listOf("0915", "1682", "2340", "3759", "4028", "5471", "6893", "7126", "8604", "9572")
        )
    )
}
