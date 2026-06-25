package com.faizalandre.bantuit

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.faizalandre.bantuit.data.PreferenceRepository
import com.faizalandre.bantuit.data.TicketRepository
import com.faizalandre.bantuit.model.AccessibilitySettings
import com.faizalandre.bantuit.model.AppUser
import com.faizalandre.bantuit.model.Ticket
import com.faizalandre.bantuit.model.UserRole
import com.faizalandre.bantuit.ui.BantuITTheme
import com.faizalandre.bantuit.ui.screens.AccessibilityScreen
import com.faizalandre.bantuit.ui.screens.AdminDashboardScreen
import com.faizalandre.bantuit.ui.screens.CreateTicketScreen
import com.faizalandre.bantuit.ui.screens.KnowledgeBaseScreen
import com.faizalandre.bantuit.ui.screens.LoginScreen
import com.faizalandre.bantuit.ui.screens.TicketDetailScreen
import com.faizalandre.bantuit.ui.screens.TicketListScreen
import com.faizalandre.bantuit.ui.screens.UserDashboardScreen
import com.faizalandre.bantuit.util.NotificationHelper
import com.faizalandre.bantuit.util.TtsSpeaker

class MainActivity : ComponentActivity() {

    private lateinit var notificationHelper: NotificationHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        notificationHelper = NotificationHelper(applicationContext)
        notificationHelper.createNotificationChannel()
        requestNotificationPermissionIfNeeded()

        setContent {
            val ticketRepository = remember {
                TicketRepository()
            }

            val preferenceRepository = remember {
                PreferenceRepository(applicationContext)
            }

            val speaker = remember {
                TtsSpeaker(applicationContext)
            }

            var settings by remember {
                mutableStateOf(preferenceRepository.getSettings())
            }

            DisposableEffect(Unit) {
                onDispose {
                    speaker.shutdown()
                }
            }

            BantuITTheme(settings = settings) {
                Surface {
                    BantuITApp(
                        ticketRepository = ticketRepository,
                        settings = settings,
                        onSettingsChange = { newSettings ->
                            settings = newSettings
                            preferenceRepository.saveSettings(newSettings)
                        },
                        speaker = speaker,
                        notificationHelper = notificationHelper
                    )
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted =
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                        PackageManager.PERMISSION_GRANTED

            if (!granted) {
                requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    2001
                )
            }
        }
    }
}

sealed class Screen {
    data object Login : Screen()
    data object UserDashboard : Screen()
    data object AdminDashboard : Screen()
    data object CreateTicket : Screen()
    data object UserTickets : Screen()
    data object AdminTickets : Screen()
    data object KnowledgeBase : Screen()
    data object Accessibility : Screen()
    data class TicketDetail(val id: String) : Screen()
}

@Composable
fun BantuITApp(
    ticketRepository: TicketRepository,
    settings: AccessibilitySettings,
    onSettingsChange: (AccessibilitySettings) -> Unit,
    speaker: TtsSpeaker,
    notificationHelper: NotificationHelper
) {
    var currentUser by remember {
        mutableStateOf<AppUser?>(null)
    }

    val currentUserState = rememberUpdatedState(currentUser)

    var screen by remember {
        mutableStateOf<Screen>(Screen.Login)
    }

    var tickets by remember {
        mutableStateOf<List<Ticket>>(emptyList())
    }

    var firebaseError by remember {
        mutableStateOf("")
    }

    val notifiedKeys = remember {
        mutableSetOf<String>()
    }

    DisposableEffect(Unit) {
        val registration = ticketRepository.listenTickets(
            onTicketsChanged = { incomingTickets ->
                tickets = incomingTickets

                val activeUser = currentUserState.value

                if (activeUser != null) {
                    incomingTickets.forEach { ticket ->
                        val notifyUser =
                            activeUser.role == UserRole.USER &&
                                    ticket.creatorEmail == activeUser.email &&
                                    ticket.unreadForUser &&
                                    ticket.notificationMessage.isNotBlank()

                        val notifyAdmin =
                            activeUser.role == UserRole.ADMIN &&
                                    ticket.unreadForAdmin &&
                                    ticket.notificationMessage.isNotBlank()

                        val key = "${activeUser.role.name}-${ticket.id}-${ticket.updatedAt}"

                        if ((notifyUser || notifyAdmin) && !notifiedKeys.contains(key)) {
                            notifiedKeys.add(key)

                            val title = if (notifyAdmin) {
                                "Tiket baru / update user"
                            } else {
                                "Update tiket dari support"
                            }

                            notificationHelper.showTicketNotification(
                                title = title,
                                message = ticket.notificationMessage,
                                ticketId = ticket.id
                            )
                        }
                    }
                }
            },
            onError = { message ->
                firebaseError = message
            }
        )

        onDispose {
            registration.remove()
        }
    }

    if (firebaseError.isNotBlank()) {
        AlertDialog(
            onDismissRequest = {
                firebaseError = ""
            },
            title = {
                Text("Firebase Error")
            },
            text = {
                Text(firebaseError)
            },
            confirmButton = {
                Button(
                    onClick = {
                        firebaseError = ""
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    fun goHome() {
        screen = if (currentUser?.role == UserRole.ADMIN) {
            Screen.AdminDashboard
        } else {
            Screen.UserDashboard
        }
    }

    fun shouldShowNotification(oldTicket: Ticket?, updatedTicket: Ticket): Boolean {
        if (oldTicket == null) return false

        val onlyReadFlagChanged = oldTicket.copy(
            unreadForUser = updatedTicket.unreadForUser,
            unreadForAdmin = updatedTicket.unreadForAdmin
        ) == updatedTicket.copy(
            updatedAt = oldTicket.updatedAt
        )

        if (onlyReadFlagChanged) return false

        val hasMeaningfulChange =
            oldTicket.status != updatedTicket.status ||
                    oldTicket.adminNote != updatedTicket.adminNote ||
                    oldTicket.userFeedback != updatedTicket.userFeedback ||
                    oldTicket.userFeedbackNote != updatedTicket.userFeedbackNote ||
                    oldTicket.notificationMessage != updatedTicket.notificationMessage ||
                    oldTicket.onsiteRequested != updatedTicket.onsiteRequested

        return hasMeaningfulChange && updatedTicket.notificationMessage.isNotBlank()
    }

    when (val activeScreen = screen) {
        Screen.Login -> {
            LoginScreen(
                settings = settings,
                speaker = speaker,
                onLoginSuccess = { user ->
                    currentUser = user

                    screen = if (user.role == UserRole.ADMIN) {
                        Screen.AdminDashboard
                    } else {
                        Screen.UserDashboard
                    }
                }
            )
        }

        Screen.UserDashboard -> {
            val userTickets = tickets.filter { ticket ->
                ticket.creatorEmail == currentUser?.email
            }

            UserDashboardScreen(
                user = currentUser,
                tickets = userTickets,
                settings = settings,
                speaker = speaker,
                onCreateTicket = {
                    screen = Screen.CreateTicket
                },
                onMyTickets = {
                    screen = Screen.UserTickets
                },
                onKnowledge = {
                    screen = Screen.KnowledgeBase
                },
                onAccessibility = {
                    screen = Screen.Accessibility
                },
                onLogout = {
                    currentUser = null
                    screen = Screen.Login
                }
            )
        }

        Screen.AdminDashboard -> {
            AdminDashboardScreen(
                tickets = tickets,
                settings = settings,
                speaker = speaker,
                onAllTickets = {
                    screen = Screen.AdminTickets
                },
                onKnowledge = {
                    screen = Screen.KnowledgeBase
                },
                onAccessibility = {
                    screen = Screen.Accessibility
                },
                onLogout = {
                    currentUser = null
                    screen = Screen.Login
                }
            )
        }

        Screen.CreateTicket -> {
            CreateTicketScreen(
                user = currentUser,
                settings = settings,
                speaker = speaker,
                onBack = {
                    goHome()
                },
                onSubmit = { ticket ->
                    ticketRepository.addTicket(
                        ticket = ticket,
                        onSuccess = { savedTicket ->
                            notificationHelper.showTicketNotification(
                                title = "Tiket berhasil dibuat",
                                message = "Laporan ${savedTicket.title} sudah disimpan ke Firebase dan masuk ke antrean admin.",
                                ticketId = savedTicket.id
                            )

                            screen = Screen.TicketDetail(savedTicket.id)
                        },
                        onError = { message ->
                            firebaseError = message
                        }
                    )
                }
            )
        }

        Screen.UserTickets -> {
            val userTickets = tickets.filter { ticket ->
                ticket.creatorEmail == currentUser?.email
            }

            TicketListScreen(
                title = "Tiket Saya",
                subtitle = "Pantau laporan yang sudah kamu kirim.",
                tickets = userTickets,
                settings = settings,
                speaker = speaker,
                onBack = {
                    goHome()
                },
                onTicketClick = { ticket ->
                    screen = Screen.TicketDetail(ticket.id)
                }
            )
        }

        Screen.AdminTickets -> {
            TicketListScreen(
                title = "Semua Tiket",
                subtitle = "Kelola laporan kendala IT dari pengguna.",
                tickets = tickets,
                settings = settings,
                speaker = speaker,
                onBack = {
                    goHome()
                },
                onTicketClick = { ticket ->
                    screen = Screen.TicketDetail(ticket.id)
                }
            )
        }

        is Screen.TicketDetail -> {
            val selectedTicket = tickets.firstOrNull { ticket ->
                ticket.id == activeScreen.id
            }

            TicketDetailScreen(
                ticket = selectedTicket,
                isAdmin = currentUser?.role == UserRole.ADMIN,
                settings = settings,
                speaker = speaker,
                onBack = {
                    goHome()
                },
                onSave = { updatedTicket ->
                    val oldTicket = tickets.firstOrNull { ticket ->
                        ticket.id == updatedTicket.id
                    }

                    ticketRepository.updateTicket(
                        ticket = updatedTicket,
                        onSuccess = { savedTicket ->
                            if (shouldShowNotification(oldTicket, savedTicket)) {
                                val actorIsAdmin = currentUser?.role == UserRole.ADMIN

                                val title = if (actorIsAdmin) {
                                    "Update dikirim ke pengguna"
                                } else {
                                    "Update dikirim ke admin"
                                }

                                notificationHelper.showTicketNotification(
                                    title = title,
                                    message = savedTicket.notificationMessage,
                                    ticketId = savedTicket.id
                                )
                            }

                            screen = Screen.TicketDetail(savedTicket.id)
                        },
                        onError = { message ->
                            firebaseError = message
                        }
                    )
                }
            )
        }

        Screen.KnowledgeBase -> {
            KnowledgeBaseScreen(
                settings = settings,
                speaker = speaker,
                onBack = {
                    goHome()
                }
            )
        }

        Screen.Accessibility -> {
            AccessibilityScreen(
                settings = settings,
                onSettingsChange = onSettingsChange,
                speaker = speaker,
                onBack = {
                    goHome()
                }
            )
        }
    }
}