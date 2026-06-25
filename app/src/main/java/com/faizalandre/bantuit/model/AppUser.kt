package com.faizalandre.bantuit.model

enum class UserRole(val label: String) {
    USER("Pengguna"),
    ADMIN("Admin IT")
}

data class AppUser(
    val email: String,
    val password: String,
    val name: String,
    val role: UserRole
)

object DemoUsers {

    val users = listOf(
        AppUser(
            email = "user@demo.com",
            password = "user123",
            name = "Pengguna Umum",
            role = UserRole.USER
        ),
        AppUser(
            email = "admin@demo.com",
            password = "admin123",
            name = "Admin Helpdesk",
            role = UserRole.ADMIN
        )
    )

    fun login(email: String, password: String): AppUser? {
        return users.firstOrNull { user ->
            user.email.equals(email.trim(), ignoreCase = true) &&
                    user.password == password.trim()
        }
    }
}