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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.faizalandre.bantuit.model.AccessibilitySettings
import com.faizalandre.bantuit.ui.components.FooterWatermark
import com.faizalandre.bantuit.ui.components.ScreenHeader
import com.faizalandre.bantuit.util.TtsSpeaker

data class KnowledgeItem(
    val title: String,
    val category: String,
    val solution: String
)

@Composable
fun KnowledgeBaseScreen(
    settings: AccessibilitySettings,
    speaker: TtsSpeaker,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val knowledgeItems = listOf(
        KnowledgeItem(
            title = "WiFi tidak tersambung",
            category = "Internet",
            solution = "Periksa mode pesawat, pastikan password WiFi benar, restart router, lalu coba hubungkan ulang perangkat."
        ),
        KnowledgeItem(
            title = "Internet lambat",
            category = "Internet",
            solution = "Dekatkan perangkat ke router, tutup aplikasi yang memakai banyak data, lalu restart modem jika koneksi tetap lambat."
        ),
        KnowledgeItem(
            title = "Laptop terasa lambat",
            category = "Perangkat",
            solution = "Tutup aplikasi yang tidak digunakan, hapus file sementara, cek kapasitas penyimpanan, lalu restart laptop."
        ),
        KnowledgeItem(
            title = "HP cepat panas",
            category = "Perangkat",
            solution = "Tutup aplikasi berat, hindari memakai HP saat dicas, turunkan kecerahan layar, dan cek aplikasi yang berjalan di latar belakang."
        ),
        KnowledgeItem(
            title = "Lupa password akun",
            category = "Akun",
            solution = "Gunakan fitur lupa password, cek email atau nomor pemulihan, lalu buat password baru yang kuat."
        ),
        KnowledgeItem(
            title = "Aplikasi sering keluar sendiri",
            category = "Software",
            solution = "Update aplikasi, hapus cache, restart perangkat, lalu instal ulang aplikasi jika masalah tetap terjadi."
        ),
        KnowledgeItem(
            title = "Printer tidak terdeteksi",
            category = "Printer",
            solution = "Cek kabel atau koneksi WiFi printer, pastikan driver sudah terpasang, lalu coba cetak halaman uji."
        )
    )

    val filteredItems = knowledgeItems.filter { item ->
        query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true) ||
                item.solution.contains(query, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader(
            title = "Panduan IT",
            subtitle = "Solusi mandiri untuk masalah IT umum.",
            onBack = onBack
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Cari panduan") },
            placeholder = { Text("Contoh: WiFi, laptop, printer") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredItems.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Panduan tidak ditemukan.",
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            filteredItems.forEach { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Kategori: ${item.category}",
                            style = MaterialTheme.typography.labelLarge
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = item.solution,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (settings.speechGuide) {
                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = {
                                    speaker.speak("${item.title}. ${item.solution}")
                                }
                            ) {
                                Text("Bacakan Panduan")
                            }
                        }
                    }
                }
            }
        }

        FooterWatermark()
    }
}