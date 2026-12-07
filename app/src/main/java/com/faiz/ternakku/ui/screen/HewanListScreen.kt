package com.faiz.ternakku.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faiz.ternakku.data.model.Hewan
import com.faiz.ternakku.viewmodel.HewanUiState
import java.text.NumberFormat
import java.util.Locale

private val FarmGreen = Color(0xFF2E7D32)
private val FarmBackground = Color(0xFFF2F7EF)
private val MutedText = Color(0xFF5E6B5D)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    state: HewanUiState,
    onSearchQueryChange: (String) -> Unit,
    onLoadHewan: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onAddHewan: () -> Unit,
    onHewanClick: (Int) -> Unit,
    successMessage: String?,
    onSuccessMessageShown: () -> Unit,
    onLogout: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        onLoadHewan()
    }
    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage)
            onSuccessMessageShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("TernakKU", fontWeight = FontWeight.SemiBold) },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Keluar", color = FarmGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FarmBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddHewan,
                containerColor = FarmGreen,
                contentColor = Color.White
            ) {
                Text("+", fontSize = 28.sp, fontWeight = FontWeight.Light)
            }
        },
        containerColor = FarmBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 20.dp,
                top = 12.dp,
                end = 20.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SearchControls(
                    query = state.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onRefresh = onRefresh
                )
            }

            if (state.isLoading && state.hewanList.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        androidx.compose.material3.CircularProgressIndicator(color = FarmGreen)
                    }
                }
            } else {
                if (state.isLoading) {
                    item {
                        androidx.compose.material3.LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = FarmGreen
                        )
                    }
                }

                state.errorMessage?.let { message ->
                    item {
                        ErrorPanel(message = message, onRetry = onRetry)
                    }
                }

                if (!state.isLoading && state.errorMessage == null && state.filteredHewan.isEmpty()) {
                    item {
                        EmptyPanel(
                            message = if (state.searchQuery.isBlank()) {
                                "Belum ada data"
                            } else {
                                "Tidak ditemukan"
                            }
                        )
                    }
                }

                items(state.filteredHewan, key = { it.id }) { hewan ->
                    HewanCard(hewan = hewan, onClick = { onHewanClick(hewan.id) })
                }
            }
        }
    }
}

@Composable
private fun SearchControls(
    query: String,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit
) {
    Column {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Cari nama atau jenis") },
            leadingIcon = { SearchGlyph() },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    TextButton(onClick = { onQueryChange("") }) {
                        Text("×", fontSize = 22.sp, color = MutedText)
                    }
                }
            } else {
                null
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FarmGreen,
                focusedLabelColor = FarmGreen,
                cursorColor = FarmGreen
            )
        )
        TextButton(onClick = onRefresh, modifier = Modifier.align(Alignment.End)) {
            Text("↻ Muat ulang", color = FarmGreen)
        }
    }
}

@Composable
private fun SearchGlyph() {
    Canvas(Modifier.size(20.dp)) {
        val strokeWidth = 2.dp.toPx()
        val radius = size.minDimension * 0.31f
        val center = Offset(size.width * 0.39f, size.height * 0.39f)
        drawCircle(
            color = MutedText,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = MutedText,
            start = Offset(center.x + radius * 0.72f, center.y + radius * 0.72f),
            end = Offset(size.width * 0.88f, size.height * 0.88f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun HewanCard(hewan: Hewan, onClick: () -> Unit) {
    val available = hewan.status.equals("tersedia", ignoreCase = true)
    val statusColor = if (available) FarmGreen else Color(0xFFB3261E)
    val statusBackground = if (available) Color(0xFFE4F2E2) else Color(0xFFFCE8E6)

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = hewan.nama,
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusBackground
                ) {
                    Text(
                        text = if (available) "Tersedia" else "Terjual",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = statusColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Jenis: ${hewan.jenis}", color = MutedText)
            Spacer(Modifier.height(12.dp))
            Text(
                text = formatRupiah(hewan.harga),
                color = FarmGreen,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EmptyPanel(message: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = MutedText, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ErrorPanel(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3F1))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(message, color = Color(0xFFB3261E))
            Button(
                onClick = onRetry,
                modifier = Modifier.padding(top = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
            ) {
                Text("Coba lagi")
            }
        }
    }
}

private fun formatRupiah(value: Int): String {
    val amount = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)
    return "Rp $amount"
}
