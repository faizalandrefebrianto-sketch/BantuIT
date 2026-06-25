package com.faizalandre.bantuit.data

import com.faizalandre.bantuit.model.Ticket
import com.faizalandre.bantuit.model.TicketCategory
import com.faizalandre.bantuit.model.TicketPriority
import com.faizalandre.bantuit.model.TicketStatus
import com.faizalandre.bantuit.model.UserFeedbackStatus
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class TicketRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val ticketCollection = db.collection("tickets")

    fun listenTickets(
        onTicketsChanged: (List<Ticket>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {
        return ticketCollection
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.localizedMessage ?: "Gagal mengambil data tiket dari Firebase.")
                    return@addSnapshotListener
                }

                val tickets = snapshot
                    ?.documents
                    ?.mapNotNull { document ->
                        documentToTicket(document)
                    }
                    ?: emptyList()

                onTicketsChanged(tickets)
            }
    }

    fun addTicket(
        ticket: Ticket,
        onSuccess: (Ticket) -> Unit,
        onError: (String) -> Unit
    ) {
        val now = System.currentTimeMillis()

        val newTicket = ticket.copy(
            status = TicketStatus.WAITING,
            unreadForAdmin = true,
            unreadForUser = false,
            notificationMessage = "Tiket baru masuk dari ${ticket.creatorName}.",
            createdAt = now,
            updatedAt = now
        )

        ticketCollection
            .document(newTicket.id)
            .set(ticketToMap(newTicket))
            .addOnSuccessListener {
                onSuccess(newTicket)
            }
            .addOnFailureListener { exception ->
                onError(exception.localizedMessage ?: "Tiket gagal disimpan ke Firebase.")
            }
    }

    fun updateTicket(
        ticket: Ticket,
        onSuccess: (Ticket) -> Unit,
        onError: (String) -> Unit
    ) {
        val updatedTicket = ticket.copy(
            updatedAt = System.currentTimeMillis()
        )

        ticketCollection
            .document(updatedTicket.id)
            .set(ticketToMap(updatedTicket))
            .addOnSuccessListener {
                onSuccess(updatedTicket)
            }
            .addOnFailureListener { exception ->
                onError(exception.localizedMessage ?: "Perubahan tiket gagal disimpan ke Firebase.")
            }
    }

    private fun ticketToMap(ticket: Ticket): Map<String, Any?> {
        return mapOf(
            "id" to ticket.id,
            "creatorEmail" to ticket.creatorEmail,
            "creatorName" to ticket.creatorName,
            "title" to ticket.title,
            "category" to ticket.category.name,
            "priority" to ticket.priority.name,
            "description" to ticket.description,
            "attachmentPhotoPath" to ticket.attachmentPhotoPath,
            "attachmentPhotoBase64" to ticket.attachmentPhotoBase64,
            "attachmentNote" to ticket.attachmentNote,
            "status" to ticket.status.name,
            "adminNote" to ticket.adminNote,
            "userFeedback" to ticket.userFeedback.name,
            "userFeedbackNote" to ticket.userFeedbackNote,
            "onsiteRequested" to ticket.onsiteRequested,
            "notificationMessage" to ticket.notificationMessage,
            "unreadForUser" to ticket.unreadForUser,
            "unreadForAdmin" to ticket.unreadForAdmin,
            "ackAt" to ticket.ackAt,
            "solvedAt" to ticket.solvedAt,
            "createdAt" to ticket.createdAt,
            "updatedAt" to ticket.updatedAt
        )
    }

    private fun documentToTicket(document: DocumentSnapshot): Ticket? {
        val id = document.getString("id") ?: document.id

        if (id.isBlank()) {
            return null
        }

        val categoryName = document.getString("category") ?: TicketCategory.OTHER.name
        val priorityName = document.getString("priority") ?: TicketPriority.MEDIUM.name
        val statusName = document.getString("status") ?: TicketStatus.WAITING.name
        val feedbackName = document.getString("userFeedback") ?: UserFeedbackStatus.NONE.name

        return Ticket(
            id = id,
            creatorEmail = document.getString("creatorEmail").orEmpty(),
            creatorName = document.getString("creatorName").orEmpty(),
            title = document.getString("title").orEmpty(),
            category = enumValueOrDefault(categoryName, TicketCategory.OTHER),
            priority = enumValueOrDefault(priorityName, TicketPriority.MEDIUM),
            description = document.getString("description").orEmpty(),
            attachmentPhotoPath = document.getString("attachmentPhotoPath").orEmpty(),
            attachmentPhotoBase64 = document.getString("attachmentPhotoBase64").orEmpty(),
            attachmentNote = document.getString("attachmentNote").orEmpty(),
            status = enumValueOrDefault(statusName, TicketStatus.WAITING),
            adminNote = document.getString("adminNote").orEmpty(),
            userFeedback = enumValueOrDefault(feedbackName, UserFeedbackStatus.NONE),
            userFeedbackNote = document.getString("userFeedbackNote").orEmpty(),
            onsiteRequested = document.getBoolean("onsiteRequested") ?: false,
            notificationMessage = document.getString("notificationMessage").orEmpty(),
            unreadForUser = document.getBoolean("unreadForUser") ?: false,
            unreadForAdmin = document.getBoolean("unreadForAdmin") ?: false,
            ackAt = document.getLong("ackAt") ?: 0L,
            solvedAt = document.getLong("solvedAt") ?: 0L,
            createdAt = document.getLong("createdAt") ?: System.currentTimeMillis(),
            updatedAt = document.getLong("updatedAt") ?: System.currentTimeMillis()
        )
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(
        name: String,
        defaultValue: T
    ): T {
        return try {
            enumValueOf<T>(name)
        } catch (exception: Exception) {
            defaultValue
        }
    }
}