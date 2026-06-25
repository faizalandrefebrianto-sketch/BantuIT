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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.faizalandre.bantuit.model.AccessibilitySettings
import com.faizalandre.bantuit.model.AppUser
import com.faizalandre.bantuit.model.DemoUsers
import com.faizalandre.bantuit.ui.components.AppLogo
import com.faizalandre.bantuit.ui.components.FooterWatermark
import com.faizalandre.bantuit.util.TtsSpeaker

@Composable
fun LoginScreen(
    settings: AccessibilitySettings,
    speaker: TtsSpeaker,
    onLoginSuccess: (AppUser) -> Unit
) {
    var email by remember { mutableStateOf("user@demo.com") }
    var password by remember { mutableStateOf("user123") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Spacer(modifier = Modifier.height(26.dp))

        AppLogo()

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Masuk untuk membuat tiket, melihat ACK support, mengecek solusi, dan meminta onsite jika masalah belum selesai.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Masuk Aplikasi",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "Kolom email"
                        }
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "Kolom password"
                        }
                )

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
                        val user = DemoUsers.login(email, password)

                        if (user != null) {
                            if (settings.speechGuide) {
                                speaker.speak("Login berhasil. Selamat datang di Bantu I T.")
                            }
                            onLoginSuccess(user)
                        } else {
                            errorMessage = "Email atau password salah."
                            if (settings.speechGuide) {
                                speaker.speak("Email atau password salah.")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .semantics {
                            contentDescription = "Tombol masuk aplikasi"
                        }
                ) {
                    Text("Masuk")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Akun Demo",
                    fontWeight = FontWeight.Bold
                )
                Text("User: user@demo.com / user123")
                Text("Admin: admin@demo.com / admin123")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        FooterWatermark()
    }
}