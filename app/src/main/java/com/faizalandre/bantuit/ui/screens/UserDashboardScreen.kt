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
import com.faizalandre.bantuit.model.AppUser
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
fun UserDashboardScreen(
    user: AppUser?,
    tickets: List<Ticket>,
    settings: AccessibilitySettings,
    speaker: TtsSpeaker,
    onCreateTicket: () -> Unit,
    onMyTickets: () -> Unit,
    onKnowledge: () -> Unit,
    onAccessibility: () -> Unit,
    onLogout: () -> Unit
) {
    val unreadTickets = tickets.filter { ticket -> ticket.unreadForUser }
    val onsiteTickets = tickets.filter { ticket -> ticket.status == TicketStatus.ONSITE_REQUESTED }
    val guideText = "Dashboard pengguna. Kamu bisa membuat tiket baru, melihat ACK support, mengecek solusi, memberi feedback, dan meminta onsite jika masalah belum selesai."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader(
            title = "Halo, ${user?.name ?: "Pengguna"}",
            subtitle = "Laporkan kendala IT dan pantau statusnya.",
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

        if (unreadTickets.isNotEmpty()) {
            val latest = unreadTickets.maxBy { ticket -> ticket.updatedAt }

            NotificationCard(
                title = "Update tiket baru",
                message = latest.notificationMessage.ifBlank {
                    "Ada pembaruan dari support pada tiket ${latest.title}."
                },
                actionText = "Cek Tiket",
                onAction = onMyTickets
            )
        }

        if (onsiteTickets.isNotEmpty()) {
            NotificationCard(
                title = "Permintaan onsite tercatat",
                message = "Ada ${onsiteTickets.size} tiket yang butuh pengecekan onsite. Support akan menindaklanjuti dari detail tiket.",
                actionText = "Lihat Detail",
                onAction = onMyTickets
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoCard(
                title = "Total",
                value = tickets.size.toString(),
                modifier = Modifier.weight(1f)
            )

            InfoCard(
                title = "Proses",
                value = tickets.count {
                    it.status == TicketStatus.PROCESS || it.status == TicketStatus.ACKNOWLEDGED
                }.toString(),
                modifier = Modifier.weight(1f)
            )

            InfoCard(
                title = "Selesai",
                value = tickets.count { it.status == TicketStatus.DONE }.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        MenuButton(
            label = "Buat Tiket Baru",
            description = "Laporkan masalah internet, perangkat, akun, aplikasi, atau printer.",
            onClick = onCreateTicket
        )

        MenuButton(
            label = "Tiket Saya",
            description = "Lihat ACK, solusi support, feedback, dan status onsite.",
            onClick = onMyTickets
        )

        MenuButton(
            label = "Panduan IT Mandiri",
            description = "Baca solusi masalah IT yang sering terjadi.",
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