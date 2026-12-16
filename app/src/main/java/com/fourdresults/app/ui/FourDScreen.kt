package com.fourdresults.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fourdresults.app.model.FourDDrawResult
import com.fourdresults.app.model.PrizeMatch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FourDScreen(viewModel: FourDViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    var showInfoDialog by remember { mutableStateOf(false) }
    var showCalculatorDialog by remember { mutableStateOf(false) }

    val queryMatches = remember(state.searchQuery, state.currentDraws) {
        if (state.searchQuery.length == 4) state.findMatches(listOf(state.searchQuery)) else emptyList()
    }
    val savedMatches = remember(state.savedNumbers, state.currentDraws) {
        state.findMatches(state.savedNumbers)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("4D Results", fontWeight = FontWeight.Bold)
                        Text(
                            if (state.isSampleData) "Ad-Free Edition • Preview Mode" else "Ad-Free Edition",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showCalculatorDialog = true }) {
                        Icon(Icons.Outlined.Calculate, contentDescription = "Payout Calculator")
                    }
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { showInfoDialog = true }) {
                        Icon(Icons.Outlined.Info, contentDescription = "Disclaimer")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Check 4D number (e.g. 4829)") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.length == 4 && !state.savedNumbers.contains(state.searchQuery)) {
                        IconButton(onClick = { viewModel.saveCurrentSearchNumber() }) {
                            Icon(Icons.Outlined.Add, contentDescription = "Save number")
                        }
                    } else if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp)
            )

            if (state.savedNumbers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Saved:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    state.savedNumbers.forEach { num ->
                        val hasWin = savedMatches.any { it.number == num }
                        InputChip(
                            selected = state.searchQuery == num,
                            onClick = { viewModel.updateSearchQuery(num) },
                            label = {
                                Text(
                                    if (hasWin) "$num ★" else num,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (hasWin) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    Icons.Outlined.Close,
                                    contentDescription = "Remove $num",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { viewModel.removeSavedNumber(num) }
                                )
                            }
                        )
                    }
                }
            }

            if (state.searchQuery.length == 4) {
                Spacer(modifier = Modifier.height(8.dp))
                QuickMatchBanner(
                    title = "Matches for ${state.searchQuery} across all operators:",
                    matches = queryMatches,
                    onSelectOperator = { viewModel.selectOperator(it) }
                )
            } else if (savedMatches.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                QuickMatchBanner(
                    title = "Saved numbers matched in this draw:",
                    matches = savedMatches,
                    onSelectOperator = { viewModel.selectOperator(it) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (state.dateGroups.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.previousDate() },
                        enabled = state.selectedDateIndex < state.dateGroups.lastIndex
                    ) {
                        Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous Draw")
                    }
                    Text(
                        text = state.activeDateGroup?.dateLabel ?: "",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(
                        onClick = { viewModel.nextDate() },
                        enabled = state.selectedDateIndex > 0
                    ) {
                        Icon(Icons.Outlined.ChevronRight, contentDescription = "Next Draw")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.currentDraws.forEach { draw ->
                    val opColor = Color(draw.operator.accentHex)
                    FilterChip(
                        selected = draw.operator == state.selectedOperator,
                        onClick = { viewModel.selectOperator(draw.operator) },
                        label = { Text(draw.operator.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = opColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.errorMessage != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(state.errorMessage ?: "Error", color = MaterialTheme.colorScheme.error)
                    }
                }
                else -> {
                    val activeDraw = state.currentDraws.firstOrNull { it.operator == state.selectedOperator }
                        ?: state.currentDraws.firstOrNull()

                    if (activeDraw != null) {
                        DrawResultContent(
                            draw = activeDraw,
                            highlightQuery = state.searchQuery,
                            savedNumbers = state.savedNumbers
                        )
                    }
                }
            }
        }
    }

    if (showCalculatorDialog) {
        PayoutCalculatorDialog(onDismiss = { showCalculatorDialog = false })
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("About & Disclaimer") },
            text = {
                Text(
                    "This app provides 4D draw results for informational purposes only and is completely ad-free. " +
                        "It does not facilitate betting or wagering and is not affiliated with Magnum 4D, Sports Toto, " +
                        "Da Ma Cai, Singapore Pools, or any other lottery operator."
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun QuickMatchBanner(
    title: String,
    matches: List<PrizeMatch>,
    onSelectOperator: (com.fourdresults.app.model.FourDOperator) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (matches.isNotEmpty()) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            if (matches.isEmpty()) {
                Text("No matches found across all 7 operators.", style = MaterialTheme.typography.bodySmall)
            } else {
                matches.forEach { match ->
                    Text(
                        text = "• ${match.number} — ${match.operator.displayName} (${match.prizeTier})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectOperator(match.operator) }
                            .padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PayoutCalculatorDialog(onDismiss: () -> Unit) {
    var stakeText by remember { mutableStateOf("1") }
    var isBig by remember { mutableStateOf(true) }
    val stake = stakeText.toIntOrNull()?.coerceAtLeast(0) ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("4D Payout Calculator") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = stakeText,
                    onValueChange = { stakeText = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("Amount (RM)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isBig,
                        onClick = { isBig = true },
                        label = { Text("Big") }
                    )
                    FilterChip(
                        selected = !isBig,
                        onClick = { isBig = false },
                        label = { Text("Small") }
                    )
                }
                val rows = if (isBig) {
                    listOf(
                        "1st Prize" to 2500 * stake,
                        "2nd Prize" to 1000 * stake,
                        "3rd Prize" to 500 * stake,
                        "Special" to 180 * stake,
                        "Consolation" to 60 * stake
                    )
                } else {
                    listOf(
                        "1st Prize" to 3500 * stake,
                        "2nd Prize" to 2000 * stake,
                        "3rd Prize" to 1000 * stake
                    )
                }
                rows.forEach { (tier, amount) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(tier, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "RM %,d".format(amount),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun DrawResultContent(
    draw: FourDDrawResult,
    highlightQuery: String,
    savedNumbers: List<String>
) {
    val accent = Color(draw.operator.accentHex)

    fun isHighlighted(number: String): Boolean {
        val queryMatch = highlightQuery.isNotEmpty() && number.contains(highlightQuery)
        val savedMatch = savedNumbers.contains(number)
        return queryMatch || savedMatch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.14f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        draw.operator.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Text(draw.drawDate, style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    "Draw ${draw.drawNo}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TopPrizeCard("1ST PRIZE", draw.firstPrize, isHighlighted(draw.firstPrize), accent, Modifier.weight(1f))
            TopPrizeCard("2ND PRIZE", draw.secondPrize, isHighlighted(draw.secondPrize), accent, Modifier.weight(1f))
            TopPrizeCard("3RD PRIZE", draw.thirdPrize, isHighlighted(draw.thirdPrize), accent, Modifier.weight(1f))
        }

        PrizeGridCard("SPECIAL PRIZES", draw.specialPrizes, ::isHighlighted, accent)
        PrizeGridCard("CONSOLATION PRIZES", draw.consolationPrizes, ::isHighlighted, accent)

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun TopPrizeCard(
    label: String,
    number: String,
    isMatch: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.then(
            if (isMatch) Modifier.border(2.dp, accentColor, RoundedCornerShape(12.dp))
            else Modifier
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isMatch) accentColor.copy(alpha = 0.16f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = number,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun PrizeGridCard(
    title: String,
    numbers: List<String>,
    isHighlighted: (String) -> Boolean,
    accentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(10.dp))
            numbers.chunked(5).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { num ->
                        val isMatch = isHighlighted(num)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isMatch) accentColor.copy(alpha = 0.25f)
                                    else Color.Transparent
                                )
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = num,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isMatch) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
