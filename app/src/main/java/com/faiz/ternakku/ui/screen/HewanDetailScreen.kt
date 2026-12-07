package com.faiz.ternakku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.faiz.ternakku.data.model.Hewan
import com.faiz.ternakku.viewmodel.HewanEvent
import com.faiz.ternakku.viewmodel.HewanUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import java.text.NumberFormat
import java.util.Locale

private val FarmGreen = Color(0xFF2E7D32)
private val FarmBackground = Color(0xFFF2F7EF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    id: Int,
    state: HewanUiState,
    events: Flow<HewanEvent>,
    onLoad: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: (Int) -> Unit,
    onBack: () -> Unit,
    onDeleteSuccess: (String) -> Unit,
    onNotFound: (String) -> Unit
) {
    var hewan by remember(id) { mutableStateOf<Hewan?>(null) }
    var showDeleteConfirmation by rememberSaveable(id) { mutableStateOf(false) }
    var isDeleting by rememberSaveable(id) { mutableStateOf(false) }
    val displayedHewan = hewan ?: state.hewanList.firstOrNull { it.id == id }
    val snackbarHostState = remember { SnackbarHostState() }
    val latestIsDeleting = rememberUpdatedState(isDeleting)
    val latestHewan = rememberUpdatedState(hewan ?: state.hewanList.firstOrNull { it.id == id })
    val latestOnDeleteSuccess = rememberUpdatedState(onDeleteSuccess)
    val latestOnNotFound = rememberUpdatedState(onNotFound)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(events, id, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            events.collect { event ->
                when (event) {
                    is HewanEvent.Success -> {
                        if (latestIsDeleting.value) {
                            isDeleting = false
                            latestOnDeleteSuccess.value(event.message)
                        } else if (event.hewan?.id == id) {
                            hewan = event.hewan
                        }
                    }
                    is HewanEvent.Error -> {
                        if (latestIsDeleting.value) isDeleting = false
                        if (latestHewan.value != null) {
                            snackbarHostState.showSnackbar(event.message)
                        }
                    }
                    is HewanEvent.NotFound -> {
                        isDeleting = false
                        latestOnNotFound.value(event.message)
                    }
                }
            }
        }
    }

    LaunchedEffect(id) {
        onLoad(id)
    }

    if (showDeleteConfirmation && displayedHewan != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Konfirmasi hapus") },
            text = { Text("Yakin menghapus ${displayedHewan.nama}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        isDeleting = true
                        onDelete(id)
                    },
                    enabled = !state.isLoading && !isDeleting
                ) {
                    Text("Hapus", color = Color(0xFFB3261E))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Kembali", color = FarmGreen) }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = FarmBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                displayedHewan != null -> DetailContent(
                    hewan = displayedHewan,
                    isBusy = state.isLoading || isDeleting,
                    onEdit = onEdit,
                    onDelete = { showDeleteConfirmation = true }
                )
                state.isLoading -> CircularProgressIndicator(color = FarmGreen)
                else -> {
                    Text(
                        text = state.errorMessage ?: "Detail hewan tidak tersedia",
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { onLoad(id) }, colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)) {
                        Text("Coba lagi")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    isBusy: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = FarmGreen
            )
            DetailRow("Jenis", hewan.jenis)
            DetailRow("Tanggal lahir", hewan.tanggalLahir?.takeIf { it.isNotBlank() } ?: "-")
            DetailRow("Harga", formatRupiah(hewan.harga))
            DetailRow("Status", hewan.status.replaceFirstChar { it.uppercase() })

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
                ) {
                    Text("Ubah")
                }
                Button(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E))
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Hapus")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Color(0xFF647164), style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}

private fun formatRupiah(value: Int): String {
    val amount = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)
    return "Rp $amount"
}
