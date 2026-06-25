package com.faizalandre.bantuit.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.faizalandre.bantuit.model.AccessibilitySettings
import com.faizalandre.bantuit.model.AppUser
import com.faizalandre.bantuit.model.Ticket
import com.faizalandre.bantuit.model.TicketCategory
import com.faizalandre.bantuit.model.TicketPriority
import com.faizalandre.bantuit.ui.components.FooterWatermark
import com.faizalandre.bantuit.ui.components.OptionSelector
import com.faizalandre.bantuit.ui.components.ScreenHeader
import com.faizalandre.bantuit.util.ImageStorage
import com.faizalandre.bantuit.util.TtsSpeaker

@Composable
fun CreateTicketScreen(
    user: AppUser?,
    settings: AccessibilitySettings,
    speaker: TtsSpeaker,
    onBack: () -> Unit,
    onSubmit: (Ticket) -> Unit
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TicketCategory.INTERNET.label) }
    var selectedPriority by remember { mutableStateOf(TicketPriority.MEDIUM.label) }
    var attachmentPhotoBase64 by remember { mutableStateOf("") }
    var attachmentNote by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var pendingTicket by remember { mutableStateOf<Ticket?>(null) }

    val attachmentBitmap = remember(attachmentPhotoBase64) {
        ImageStorage.base64ToBitmap(attachmentPhotoBase64)?.asImageBitmap()
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val encodedImage = ImageStorage.uriToCompressedBase64(
                context = context,
                uri = uri
            )

            if (encodedImage != null) {
                attachmentPhotoBase64 = encodedImage
                errorMessage = ""
            } else {
                errorMessage = "Foto gagal dipilih. Coba pilih foto lain."
            }
        }
    }

    if (showSuccessDialog && pendingTicket != null) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text("Tiket berhasil disimpan")
            },
            text = {
                Text("Laporan akan disimpan ke Firebase Firestore. Setelah berhasil, tiket bisa dilihat oleh admin di HP atau ruang kedua.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ticket = pendingTicket

                        showSuccessDialog = false
                        pendingTicket = null

                        if (ticket != null) {
                            onSubmit(ticket)
                        }
                    }
                ) {
                    Text("Simpan ke Firebase")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader(
            title = "Buat Tiket",
            subtitle = "Isi laporan kendala IT dengan jelas.",
            onBack = onBack
        )

        Card(
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Form Laporan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("Judul masalah")
                    },
                    placeholder = {
                        Text("Contoh: WiFi tidak tersambung")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "Kolom judul masalah"
                        }
                )

                Spacer(modifier = Modifier.height(12.dp))

                OptionSelector(
                    label = "Kategori",
                    selected = selectedCategory,
                    options = TicketCategory.entries.map { it.label },
                    onSelected = {
                        selectedCategory = it
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                OptionSelector(
                    label = "Prioritas",
                    selected = selectedPriority,
                    options = TicketPriority.entries.map { it.label },
                    onSelected = {
                        selectedPriority = it
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    label = {
                        Text("Deskripsi masalah")
                    },
                    placeholder = {
                        Text("Jelaskan masalah, kapan terjadi, dan langkah yang sudah dicoba.")
                    },
                    minLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "Kolom deskripsi masalah"
                        }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Justifikasi / Lampiran Foto",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Tambahkan bukti visual seperti screenshot error, kondisi perangkat, atau tampilan koneksi. Foto akan dikompres agar bisa disimpan di Firebase.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = attachmentNote,
                    onValueChange = {
                        attachmentNote = it
                    },
                    label = {
                        Text("Catatan justifikasi foto")
                    },
                    placeholder = {
                        Text("Contoh: Screenshot error saat login aplikasi.")
                    },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (attachmentBitmap != null) {
                    Image(
                        bitmap = attachmentBitmap,
                        contentDescription = "Preview lampiran foto",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            attachmentPhotoBase64 = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Hapus Foto")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            photoPicker.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ganti Foto")
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pilih Foto Lampiran")
                    }
                }

                if (errorMessage.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (title.isBlank() || description.isBlank()) {
                            errorMessage = "Judul dan deskripsi wajib diisi."

                            if (settings.speechGuide) {
                                speaker.speak(errorMessage)
                            }

                            return@Button
                        }

                        val ticket = Ticket(
                            id = "TCK-${System.currentTimeMillis()}",
                            creatorEmail = user?.email ?: "unknown",
                            creatorName = user?.name ?: "Pengguna",
                            title = title.trim(),
                            category = TicketCategory.entries.first {
                                it.label == selectedCategory
                            },
                            priority = TicketPriority.entries.first {
                                it.label == selectedPriority
                            },
                            description = description.trim(),
                            attachmentPhotoBase64 = attachmentPhotoBase64,
                            attachmentNote = attachmentNote.trim()
                        )

                        if (settings.speechGuide) {
                            speaker.speak("Tiket siap disimpan ke Firebase.")
                        }

                        pendingTicket = ticket
                        showSuccessDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Kirim Tiket")
                }
            }
        }

        FooterWatermark()
    }
}