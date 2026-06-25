package com.faizalandre.bantuit.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.faizalandre.bantuit.model.AccessibilitySettings
import com.faizalandre.bantuit.model.Ticket
import com.faizalandre.bantuit.model.TicketStatus
import com.faizalandre.bantuit.ui.components.AppLogo
import com.faizalandre.bantuit.ui.components.FooterWatermark
import com.faizalandre.bantuit.ui.components.InfoCard
import com.faizalandre.bantuit.ui.components.MenuButton
import com.faizalandre.bantuit.ui.components.NotificationCard
import com.faizalandre.bantuit.ui.components.ScreenHeader
import com.faizalandre.bantuit.util.TtsSpeaker

@Composable
fun AdminDashboardScreen(
    tickets: List<Ticket>,
    settings: AccessibilitySettings,
    speaker: TtsSpeaker,
    onAllTickets: () -> Unit,
    onKnowledge: () -> Unit,
    onAccessibility: () -> Unit,
    onLogout: () -> Unit
) {
    val newUpdates = tickets.filter { ticket -> ticket.unreadForAdmin }
    val onsiteRequests = tickets.filter { ticket -> ticket.status == TicketStatus.ONSITE_REQUESTED }
    val guideText = "Dashboard admin. Admin dapat melihat semua tiket, memberi ACK, menulis solusi, membaca feedback user, dan memproses onsite."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader(
            title = "Admin Helpdesk",
            subtitle = "Kelola laporan kendala IT pengguna.",
            rightAction = {
                Button(onClick = onLogout) {
                    Text("Keluar")
                }
            }
        )

        AppLogo(
            modifier = Modifier.padding(horizontal = 16.dp),
            showText = false
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (newUpdates.isNotEmpty()) {
            val latest = newUpdates.maxBy { ticket -> ticket.updatedAt }

            NotificationCard(
                title = "Notifikasi baru",
                message = latest.notificationMessage.ifBlank {
                    "Ada update baru pada tiket ${latest.title}."
                },
                actionText = "Buka Tiket",
                onAction = onAllTickets
            )
        }

        if (onsiteRequests.isNotEmpty()) {
            NotificationCard(
                title = "Perlu cek onsite",
                message = "Ada ${onsiteRequests.size} tiket yang diminta cek onsite karena solusi belum berhasil.",
                actionText = "Tindak Lanjuti",
                onAction = onAllTickets
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoCard(
                title = "Menunggu",
                value = tickets.count { it.status == TicketStatus.WAITING }.toString(),
                modifier = Modifier.weight(1f)
            )

            InfoCard(
                title = "ACK",
                value = tickets.count { it.status == TicketStatus.ACKNOWLEDGED }.toString(),
                modifier = Modifier.weight(1f)
            )

            InfoCard(
                title = "Onsite",
                value = onsiteRequests.size.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        MenuButton(
            label = "Kelola Tiket",
            description = "Beri ACK, solusi, status, dan tindak lanjut onsite.",
            onClick = onAllTickets
        )

        MenuButton(
            label = "Panduan IT",
            description = "Lihat panduan solusi masalah IT umum.",
            onClick = onKnowledge
        )

        MenuButton(
            label = "Tampilan & Bantuan",
            description = "Atur mode warna, ukuran teks, kontras, dan bantuan suara.",
            onClick = onAccessibility
        )

        if (settings.speechGuide) {
            Button(
                onClick = {
                    speaker.speak(guideText)
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text("Dengarkan Panduan")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        FooterWatermark()
    }
}