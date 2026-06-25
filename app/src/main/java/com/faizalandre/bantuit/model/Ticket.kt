package com.faizalandre.bantuit.model

enum class TicketStatus(val label: String) {
    WAITING("Menunggu"),
    ACKNOWLEDGED("ACK Support"),
    PROCESS("Diproses"),
    ONSITE_REQUESTED("Butuh Onsite"),
    DONE("Selesai"),
    REJECTED("Ditolak")
}

enum class TicketPriority(val label: String) {
    LOW("Rendah"),
    MEDIUM("Sedang"),
    HIGH("Tinggi")
}

enum class TicketCategory(val label: String) {
    INTERNET("Internet atau WiFi"),
    DEVICE("HP atau Laptop"),
    ACCOUNT("Akun dan Password"),
    SOFTWARE("Aplikasi atau Software"),
    PRINTER("Printer"),
    OTHER("Lainnya")
}

enum class UserFeedbackStatus(val label: String) {
    NONE("Belum ada feedback"),
    SOLVED("Solusi berhasil"),
    NOT_SOLVED("Solusi belum berhasil"),
    ONSITE_REQUESTED("Minta cek onsite")
}

data class Ticket(
    val id: String = "",
    val creatorEmail: String = "",
    val creatorName: String = "",
    val title: String = "",
    val category: TicketCategory = TicketCategory.OTHER,
    val priority: TicketPriority = TicketPriority.MEDIUM,
    val description: String = "",

    // Dipakai untuk versi lama/lokal, boleh kosong.
    val attachmentPhotoPath: String = "",

    // Dipakai untuk Firebase Firestore.
    val attachmentPhotoBase64: String = "",

    val attachmentNote: String = "",
    val status: TicketStatus = TicketStatus.WAITING,
    val adminNote: String = "",
    val userFeedback: UserFeedbackStatus = UserFeedbackStatus.NONE,
    val userFeedbackNote: String = "",
    val onsiteRequested: Boolean = false,
    val notificationMessage: String = "",
    val unreadForUser: Boolean = false,
    val unreadForAdmin: Boolean = false,
    val ackAt: Long = 0L,
    val solvedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)