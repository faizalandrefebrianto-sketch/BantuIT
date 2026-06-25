package com.faizalandre.bantuit.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.faizalandre.bantuit.model.AccessibilitySettings
import com.faizalandre.bantuit.model.Ticket
import com.faizalandre.bantuit.model.TicketStatus
import com.faizalandre.bantuit.model.UserFeedbackStatus
import com.faizalandre.bantuit.ui.components.FooterWatermark
import com.faizalandre.bantuit.ui.components.OptionSelector
import com.faizalandre.bantuit.ui.components.ScreenHeader
import com.faizalandre.bantuit.ui.components.StatusBadge
import com.faizalandre.bantuit.ui.components.formatDate
import com.faizalandre.bantuit.util.ImageStorage
import com.faizalandre.bantuit.util.TtsSpeaker

@Composable
fun TicketDetailScreen(
    ticket: Ticket?,
    isAdmin: Boolean,
    settings: AccessibilitySettings,
    speaker: TtsSpeaker,
    onBack: () -> Unit,
    onSave: (Ticket) -> Unit
) {
    if (ticket == null) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            ScreenHeader(
                title = "Detail Tiket",
                subtitle = "Data tiket tidak ditemukan.",
                onBack = onBack
            )

            FooterWatermark()
        }

        return
    }

    LaunchedEffect(ticket.id, ticket.unreadForUser, ticket.unreadForAdmin, isAdmin) {
        if (isAdmin && ticket.unreadForAdmin) {
            onSave(
                ticket.copy(
                    unreadForAdmin = false
                )
            )
        }

        if (!isAdmin && ticket.unreadForUser) {
            onSave(
                ticket.copy(
                    unreadForUser = false
                )
            )
        }
    }

    var selectedStatus by remember(ticket.id, ticket.status) {
        mutableStateOf(ticket.status.label)
    }

    var adminNote by remember(ticket.id, ticket.adminNote) {
        mutableStateOf(ticket.adminNote)
    }

    var feedbackNote by remember(ticket.id, ticket.userFeedbackNote) {
        mutableStateOf(ticket.userFeedbackNote)
    }

    val readText = """
        Detail tiket.
        Judul ${ticket.title}.
        Kategori ${ticket.category.label}.
        Prioritas ${ticket.priority.label}.
        Status ${ticket.status.label}.
        Deskripsi ${ticket.description}.
        Lampiran foto ${if (ticket.attachmentPhotoPath.isBlank()) "belum ada" else "ada"}.
        Solusi support ${ticket.adminNote.ifBlank { "belum ada solusi" }}.
        Feedback user ${ticket.userFeedback.label}.
    """.trimIndent()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader(
            title = "Detail Tiket",
            subtitle = "Pantau ACK, solusi, feedback, lampiran, dan kebutuhan onsite.",
            onBack = onBack
        )

        Card(
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = ticket.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                StatusBadge(status = ticket.status)

                if (ticket.notificationMessage.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = ticket.notificationMessage,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Pelapor: ${ticket.creatorName}")
                Text(text = "Kategori: ${ticket.category.label}")
                Text(text = "Prioritas: ${ticket.priority.label}")
                Text(text = "Dibuat: ${formatDate(ticket.createdAt)}")
                Text(text = "Diperbarui: ${formatDate(ticket.updatedAt)}")

                if (ticket.ackAt > 0L) {
                    Text(text = "ACK support: ${formatDate(ticket.ackAt)}")
                }

                if (ticket.solvedAt > 0L) {
                    Text(text = "Dikonfirmasi selesai: ${formatDate(ticket.solvedAt)}")
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Deskripsi Masalah",
                    fontWeight = FontWeight.Bold
                )

                Text(text = ticket.description)

                Spacer(modifier = Modifier.height(14.dp))

                TicketAttachmentSection(ticket = ticket)

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ACK dan Solusi Support",
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = ticket.adminNote.ifBlank {
                        "Support belum memberi ACK atau solusi."
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Feedback Pengguna",
                    fontWeight = FontWeight.Bold
                )

                Text(text = ticket.userFeedback.label)

                if (ticket.userFeedbackNote.isNotBlank()) {
                    Text(text = ticket.userFeedbackNote)
                }
            }
        }

        if (isAdmin) {
            AdminActionPanel(
                ticket = ticket,
                selectedStatus = selectedStatus,
                onStatusChange = {
                    selectedStatus = it
                },
                adminNote = adminNote,
                onAdminNoteChange = {
                    adminNote = it
                },
                settings = settings,
                speaker = speaker,
                onSave = onSave
            )
        } else {
            UserFeedbackPanel(
                ticket = ticket,
                feedbackNote = feedbackNote,
                onFeedbackNoteChange = {
                    feedbackNote = it
                },
                settings = settings,
                speaker = speaker,
                onSave = onSave
            )
        }

        if (settings.speechGuide) {
            Button(
                onClick = {
                    speaker.speak(readText)
                },
                modifier = Modifier.padding(16.dp)
            ) {
                Text(text = "Dengarkan Detail")
            }
        }

        FooterWatermark()
    }
}

@Composable
private fun TicketAttachmentSection(ticket: Ticket) {
    Text(
        text = "Justifikasi / Lampiran Foto",
        fontWeight = FontWeight.Bold
    )

    if (ticket.attachmentNote.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = ticket.attachmentNote)
    }

    val bitmap = remember(ticket.attachmentPhotoBase64, ticket.attachmentPhotoPath) {
        if (ticket.attachmentPhotoBase64.isNotBlank()) {
            ImageStorage.base64ToBitmap(ticket.attachmentPhotoBase64)?.asImageBitmap()
        } else {
            ImageStorage.loadBitmap(ticket.attachmentPhotoPath)?.asImageBitmap()
        }
    }

    if (bitmap != null) {
        Spacer(modifier = Modifier.height(10.dp))

        Image(
            bitmap = bitmap,
            contentDescription = "Lampiran foto tiket",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        )
    } else {
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Belum ada foto lampiran.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun AdminActionPanel(
    ticket: Ticket,
    selectedStatus: String,
    onStatusChange: (String) -> Unit,
    adminNote: String,
    onAdminNoteChange: (String) -> Unit,
    settings: AccessibilitySettings,
    speaker: TtsSpeaker,
    onSave: (Ticket) -> Unit
) {
    var showSavedDialog by remember {
        mutableStateOf(false)
    }

    var savedMessage by remember {
        mutableStateOf("")
    }

    if (showSavedDialog) {
        AlertDialog(
            onDismissRequest = {
                showSavedDialog = false
            },
            title = {
                Text("Berhasil disimpan")
            },
            text = {
                Text(
                    savedMessage.ifBlank {
                        "Perubahan tiket berhasil disimpan."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSavedDialog = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    Card(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Aksi Support",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionSelector(
                label = "Status Tiket",
                selected = selectedStatus,
                options = TicketStatus.entries.map { it.label },
                onSelected = onStatusChange
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = adminNote,
                onValueChange = onAdminNoteChange,
                label = {
                    Text("ACK, solusi, atau catatan support")
                },
                placeholder = {
                    Text("Contoh: ACK diterima. Restart modem 30 detik, lalu coba koneksi ulang.")
                },
                minLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "Kolom ACK, solusi, atau catatan support"
                    }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val note = adminNote.trim()

                    val updatedTicket = ticket.copy(
                        status = TicketStatus.ACKNOWLEDGED,
                        adminNote = note,
                        ackAt = if (ticket.ackAt > 0L) {
                            ticket.ackAt
                        } else {
                            System.currentTimeMillis()
                        },
                        userFeedback = UserFeedbackStatus.NONE,
                        userFeedbackNote = "",
                        onsiteRequested = false,
                        unreadForUser = true,
                        unreadForAdmin = false,
                        notificationMessage = "Support sudah memberi ACK dan solusi awal. Coba solusi tersebut lalu konfirmasi hasilnya."
                    )

                    if (settings.speechGuide) {
                        speaker.speak("ACK dan solusi berhasil dikirim ke pengguna.")
                    }

                    onSave(updatedTicket)

                    savedMessage =
                        "ACK dan solusi berhasil dikirim. Pengguna akan melihat update pada detail tiket dan notification bar."

                    showSavedDialog = true
                },
                enabled = adminNote.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(text = "Kirim ACK + Solusi")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    val newStatus = TicketStatus.entries.first {
                        it.label == selectedStatus
                    }

                    val notification = when (newStatus) {
                        TicketStatus.WAITING -> {
                            "Tiket dikembalikan ke status menunggu."
                        }

                        TicketStatus.ACKNOWLEDGED -> {
                            "Support sudah memberi ACK dan solusi awal."
                        }

                        TicketStatus.PROCESS -> {
                            "Support sedang memproses tiket."
                        }

                        TicketStatus.ONSITE_REQUESTED -> {
                            "Support menandai tiket butuh pengecekan onsite."
                        }

                        TicketStatus.DONE -> {
                            "Support menandai tiket selesai."
                        }

                        TicketStatus.REJECTED -> {
                            "Support menolak tiket. Cek catatan support untuk detailnya."
                        }
                    }

                    val updatedTicket = ticket.copy(
                        status = newStatus,
                        adminNote = adminNote.trim(),
                        onsiteRequested = newStatus == TicketStatus.ONSITE_REQUESTED,
                        unreadForUser = true,
                        unreadForAdmin = false,
                        notificationMessage = notification,
                        solvedAt = if (newStatus == TicketStatus.DONE) {
                            System.currentTimeMillis()
                        } else {
                            ticket.solvedAt
                        }
                    )

                    if (settings.speechGuide) {
                        speaker.speak("Perubahan tiket berhasil disimpan.")
                    }

                    onSave(updatedTicket)

                    savedMessage =
                        "Status tiket berhasil disimpan. Notification bar akan menampilkan update perubahan tiket."

                    showSavedDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(text = "Simpan Status")
            }
        }
    }
}

@Composable
private fun UserFeedbackPanel(
    ticket: Ticket,
    feedbackNote: String,
    onFeedbackNoteChange: (String) -> Unit,
    settings: AccessibilitySettings,
    speaker: TtsSpeaker,
    onSave: (Ticket) -> Unit
) {
    if (ticket.adminNote.isBlank()) {
        return
    }

    var showSavedDialog by remember {
        mutableStateOf(false)
    }

    var savedMessage by remember {
        mutableStateOf("")
    }

    if (showSavedDialog) {
        AlertDialog(
            onDismissRequest = {
                showSavedDialog = false
            },
            title = {
                Text("Berhasil disimpan")
            },
            text = {
                Text(
                    savedMessage.ifBlank {
                        "Feedback berhasil dikirim."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSavedDialog = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    Card(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Konfirmasi Solusi",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("Beri feedback setelah mencoba solusi dari support.")

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = feedbackNote,
                onValueChange = onFeedbackNoteChange,
                label = {
                    Text("Catatan tambahan")
                },
                placeholder = {
                    Text("Contoh: Masih putus setelah restart modem.")
                },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        val updatedTicket = ticket.copy(
                            status = TicketStatus.DONE,
                            userFeedback = UserFeedbackStatus.SOLVED,
                            userFeedbackNote = feedbackNote.trim().ifBlank {
                                "Pengguna mengonfirmasi solusi berhasil."
                            },
                            onsiteRequested = false,
                            unreadForUser = false,
                            unreadForAdmin = true,
                            notificationMessage = "Pengguna mengonfirmasi solusi berhasil.",
                            solvedAt = System.currentTimeMillis()
                        )

                        if (settings.speechGuide) {
                            speaker.speak("Terima kasih. Tiket ditandai selesai.")
                        }

                        onSave(updatedTicket)

                        savedMessage =
                            "Feedback berhasil disimpan. Admin akan melihat bahwa solusi sudah berhasil."

                        showSavedDialog = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text("Sudah Solve")
                }

                Spacer(modifier = Modifier.width(10.dp))

                OutlinedButton(
                    onClick = {
                        val updatedTicket = ticket.copy(
                            status = TicketStatus.PROCESS,
                            userFeedback = UserFeedbackStatus.NOT_SOLVED,
                            userFeedbackNote = feedbackNote.trim().ifBlank {
                                "Solusi belum menyelesaikan masalah."
                            },
                            onsiteRequested = false,
                            unreadForUser = false,
                            unreadForAdmin = true,
                            notificationMessage = "Pengguna memberi feedback bahwa solusi belum berhasil."
                        )

                        if (settings.speechGuide) {
                            speaker.speak("Feedback solusi belum berhasil dikirim ke support.")
                        }

                        onSave(updatedTicket)

                        savedMessage =
                            "Feedback berhasil disimpan. Admin akan melihat bahwa solusi belum berhasil."

                        showSavedDialog = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text("Belum Solve")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    val updatedTicket = ticket.copy(
                        status = TicketStatus.ONSITE_REQUESTED,
                        userFeedback = UserFeedbackStatus.ONSITE_REQUESTED,
                        userFeedbackNote = feedbackNote.trim().ifBlank {
                            "Solusi belum menyelesaikan masalah. Pengguna meminta pengecekan onsite."
                        },
                        onsiteRequested = true,
                        unreadForUser = false,
                        unreadForAdmin = true,
                        notificationMessage = "Pengguna meminta pengecekan onsite karena solusi belum berhasil."
                    )

                    if (settings.speechGuide) {
                        speaker.speak("Permintaan cek onsite dikirim ke support.")
                    }

                    onSave(updatedTicket)

                    savedMessage =
                        "Permintaan onsite berhasil disimpan. Admin akan melihat kebutuhan cek langsung."

                    showSavedDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Minta Cek Onsite")
            }
        }
    }
}