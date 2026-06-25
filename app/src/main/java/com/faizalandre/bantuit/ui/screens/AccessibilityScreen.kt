package com.faizalandre.bantuit.ui.screens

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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.faizalandre.bantuit.model.AccessibilitySettings
import com.faizalandre.bantuit.ui.components.FooterWatermark
import com.faizalandre.bantuit.ui.components.ScreenHeader
import com.faizalandre.bantuit.util.TtsSpeaker

@Composable
fun AccessibilityScreen(
    settings: AccessibilitySettings,
    onSettingsChange: (AccessibilitySettings) -> Unit,
    speaker: TtsSpeaker,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader(
            title = "Tampilan & Bantuan",
            subtitle = "Atur aplikasi agar lebih nyaman dipakai.",
            onBack = onBack
        )

        Card(
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                AccessibilitySwitch(
                    title = "Mode Gelap",
                    description = "Mengubah tampilan menjadi gelap agar mata lebih nyaman.",
                    checked = settings.darkMode,
                    onCheckedChange = {
                        onSettingsChange(settings.copy(darkMode = it))
                    }
                )

                AccessibilitySwitch(
                    title = "Ukuran Teks",
                    description = "Memperbesar ukuran teks di seluruh aplikasi.",
                    checked = settings.largeText,
                    onCheckedChange = {
                        onSettingsChange(settings.copy(largeText = it))
                    }
                )

                AccessibilitySwitch(
                    title = "Kontras",
                    description = "Membuat warna teks dan latar lebih tegas.",
                    checked = settings.highContrast,
                    onCheckedChange = {
                        onSettingsChange(settings.copy(highContrast = it))
                    }
                )

                AccessibilitySwitch(
                    title = "Bantuan Suara",
                    description = "Membacakan instruksi halaman dan isi tiket.",
                    checked = settings.speechGuide,
                    onCheckedChange = {
                        onSettingsChange(settings.copy(speechGuide = it))
                    }
                )
            }
        }

        Card(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Preview Tampilan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Teks ini mengikuti pengaturan ukuran font, mode warna, dan kontras yang dipilih pengguna.")

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        speaker.speak("Ini contoh bantuan suara pada aplikasi Bantu I T.")
                    },
                    enabled = settings.speechGuide,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tes Bantuan Suara")
                }
            }
        }

        FooterWatermark()
    }
}

@Composable
private fun AccessibilitySwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .semantics {
                contentDescription = "$title. $description"
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}