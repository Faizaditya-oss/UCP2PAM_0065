package com.faiz.ternakku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.faiz.ternakku.data.model.Hewan
import com.faiz.ternakku.data.model.HewanRequest
import com.faiz.ternakku.viewmodel.HewanEvent
import com.faiz.ternakku.viewmodel.HewanUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private val FarmGreen = Color(0xFF2E7D32)
private val FarmBackground = Color(0xFFF2F7EF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    id: Int?,
    state: HewanUiState,
    events: Flow<HewanEvent>,
    onGetById: (Int) -> Unit,
    onCreateHewan: (HewanRequest) -> Unit,
    onUpdateHewan: (Int, HewanRequest) -> Unit,
    onBack: () -> Unit,
    onSaveSuccess: (String) -> Unit
) {
    var nama by rememberSaveable(id) { mutableStateOf("") }
    var jenis by rememberSaveable(id) { mutableStateOf("") }
    var tanggalLahir by rememberSaveable(id) { mutableStateOf<String?>(null) }
    var harga by rememberSaveable(id) { mutableStateOf("") }
    var status by rememberSaveable(id) { mutableStateOf("tersedia") }
    var namaError by rememberSaveable(id) { mutableStateOf<String?>(null) }
    var jenisError by rememberSaveable(id) { mutableStateOf<String?>(null) }
    var hargaError by rememberSaveable(id) { mutableStateOf<String?>(null) }
    var existingHewanLoaded by rememberSaveable(id) { mutableStateOf(false) }
    var showDatePicker by rememberSaveable(id) { mutableStateOf(false) }
    var isSubmitting by rememberSaveable(id) { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val latestIsSubmitting = rememberUpdatedState(isSubmitting)
    val latestOnSaveSuccess = rememberUpdatedState(onSaveSuccess)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(events, id, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            events.collect { event ->
                when (event) {
                    is HewanEvent.Success -> {
                        if (latestIsSubmitting.value) {
                            isSubmitting = false
                            latestOnSaveSuccess.value(event.message)
                        } else if (id != null && !existingHewanLoaded && event.hewan?.id == id) {
                            fillFromHewan(
                                event.hewan,
                                onNama = { nama = it },
                                onJenis = { jenis = it },
                                onTanggalLahir = { tanggalLahir = it },
                                onHarga = { harga = it },
                                onStatus = { status = it }
                            )
                            existingHewanLoaded = true
                        }
                    }
                    is HewanEvent.Error -> {
                        if (latestIsSubmitting.value) isSubmitting = false
                        snackbarHostState.showSnackbar(event.message)
                    }
                    is HewanEvent.NotFound -> {
                        isSubmitting = false
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
            }
        }
    }

    LaunchedEffect(id) {
        if (id != null && !existingHewanLoaded) onGetById(id)
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = tanggalLahir?.let(::dateToUtcMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            tanggalLahir = dateFromUtcMillis(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = FarmGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (id == null) "Tambah Hewan" else "Ubah Hewan") },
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
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            namaError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nama") },
                        singleLine = true,
                        isError = namaError != null,
                        enabled = !state.isLoading && !isSubmitting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = fieldColors()
                    )
                    namaError?.let { FieldError(it) }

                    OutlinedTextField(
                        value = jenis,
                        onValueChange = {
                            jenis = it
                            jenisError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Jenis") },
                        singleLine = true,
                        isError = jenisError != null,
                        enabled = !state.isLoading && !isSubmitting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = fieldColors()
                    )
                    jenisError?.let { FieldError(it) }

                    OutlinedTextField(
                        value = tanggalLahir.orEmpty(),
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Tanggal lahir (opsional)") },
                        placeholder = { Text("YYYY-MM-DD") },
                        readOnly = true,
                        enabled = !state.isLoading && !isSubmitting,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { showDatePicker = true }) {
                                    Text("Pilih", color = FarmGreen)
                                }
                                if (tanggalLahir != null) {
                                    TextButton(onClick = { tanggalLahir = null }) {
                                        Text("Hapus")
                                    }
                                }
                            }
                        },
                        colors = fieldColors()
                    )

                    OutlinedTextField(
                        value = harga,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() }) {
                                harga = input
                                hargaError = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Harga (Rp)") },
                        singleLine = true,
                        isError = hargaError != null,
                        enabled = !state.isLoading && !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        colors = fieldColors()
                    )
                    hargaError?.let { FieldError(it) }

                    Text("Status", fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = status == "tersedia",
                            onClick = { status = "tersedia" },
                            enabled = !state.isLoading && !isSubmitting,
                            label = { Text("Tersedia") }
                        )
                        FilterChip(
                            selected = status == "terjual",
                            onClick = { status = "terjual" },
                            enabled = !state.isLoading && !isSubmitting,
                            label = { Text("Terjual") }
                        )
                    }

                    Button(
                        onClick = {
                            val parsedHarga = harga.toIntOrNull()
                            namaError = if (nama.isBlank()) "Nama wajib diisi" else null
                            jenisError = if (jenis.isBlank()) "Jenis wajib diisi" else null
                            hargaError = when {
                                harga.isBlank() -> "Harga wajib diisi"
                                parsedHarga == null -> "Harga tidak valid"
                                parsedHarga <= 0 -> "Harga harus lebih dari 0"
                                else -> null
                            }

                            if (namaError == null && jenisError == null && hargaError == null) {
                                val request = HewanRequest(
                                    nama = nama.trim(),
                                    jenis = jenis.trim(),
                                    tanggalLahir = tanggalLahir,
                                    harga = parsedHarga!!,
                                    status = status
                                )
                                isSubmitting = true
                                if (id == null) onCreateHewan(request) else onUpdateHewan(id, request)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = !state.isLoading && !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
                    ) {
                        if (state.isLoading || isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Simpan", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FarmGreen,
    focusedLabelColor = FarmGreen,
    cursorColor = FarmGreen
)

@Composable
private fun FieldError(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall
    )
}

private fun fillFromHewan(
    hewan: Hewan,
    onNama: (String) -> Unit,
    onJenis: (String) -> Unit,
    onTanggalLahir: (String?) -> Unit,
    onHarga: (String) -> Unit,
    onStatus: (String) -> Unit
) {
    onNama(hewan.nama)
    onJenis(hewan.jenis)
    onTanggalLahir(hewan.tanggalLahir)
    onHarga(hewan.harga.toString())
    onStatus(hewan.status)
}

private fun dateToUtcMillis(date: String): Long? {
    val parts = date.split('-').mapNotNull { it.toIntOrNull() }
    if (parts.size != 3) return null
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(parts[0], parts[1] - 1, parts[2])
    }.timeInMillis
}

private fun dateFromUtcMillis(millis: Long): String {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = millis
    }
    return String.format(
        Locale.US,
        "%04d-%02d-%02d",
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )
}
