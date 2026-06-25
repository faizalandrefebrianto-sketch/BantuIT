package com.faizalandre.bantuit.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.faizalandre.bantuit.model.AccessibilitySettings
import com.faizalandre.bantuit.model.Ticket
import com.faizalandre.bantuit.model.TicketStatus
import com.faizalandre.bantuit.ui.components.EmptyState
import com.faizalandre.bantuit.ui.components.FooterWatermark
import com.faizalandre.bantuit.ui.components.ScreenHeader
import com.faizalandre.bantuit.ui.components.StatusFilterRow
import com.faizalandre.bantuit.ui.components.TicketCard
import com.faizalandre.bantuit.util.TtsSpeaker

@Composable
fun TicketListScreen(
    title: String,
    subtitle: String,
    tickets: List<Ticket>,
    settings: AccessibilitySettings,
    speaker: TtsSpeaker,
    onBack: () -> Unit,
    onTicketClick: (Ticket) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<TicketStatus?>(null) }

    val filteredTickets = tickets.filter { ticket ->
        val matchQuery = query.isBlank() ||
                ticket.title.contains(query, ignoreCase = true) ||
                ticket.description.contains(query, ignoreCase = true) ||
                ticket.category.label.contains(query, ignoreCase = true)

        val matchStatus = statusFilter == null || ticket.status == statusFilter

        matchQuery && matchStatus
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader(
            title = title,
            subtitle = subtitle,
            onBack = onBack
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Cari tiket") },
            placeholder = { Text("Cari judul, kategori, atau deskripsi") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .semantics {
                    contentDescription = "Kolom pencarian tiket"
                }
        )

        Spacer(modifier = Modifier.height(10.dp))

        StatusFilterRow(
            selectedStatus = statusFilter,
            onStatusChange = { statusFilter = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredTickets.isEmpty()) {
            EmptyState("Belum ada tiket yang sesuai.")
        } else {
            filteredTickets.forEach { ticket ->
                TicketCard(
                    ticket = ticket,
                    onClick = {
                        onTicketClick(ticket)
                    }
                )
            }
        }

        if (settings.speechGuide) {
            Button(
                onClick = {
                    speaker.speak(
                        "Halaman daftar tiket. Ada ${filteredTickets.size} tiket yang tampil."
                    )
                },
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Dengarkan Ringkasan")
            }
        }

        FooterWatermark()
    }
}