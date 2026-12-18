package com.example.inventariomovilti.model

// Cuatro roles, cada uno con permisos distintos
enum class Rol(
    val etiqueta: String,
    val gestionaUsuarios: Boolean,
    val gestionaProductos: Boolean,
    val registraEntradas: Boolean,
    val registraSalidas: Boolean,
    val editaMovimientos: Boolean
) {
    ADMIN("Administrador", true, true, true, true, true),
    BODEGUERO("Bodeguero", false, true, true, true, true),
    VENDEDOR("Vendedor", false, false, false, true, false),
    SUPERVISOR("Supervisor", false, false, false, false, false);

    companion object {
        // Si el texto no coincide se deja el rol con menos permisos
        fun desde(texto: String): Rol {
            return values().find { it.name.equals(texto, ignoreCase = true) } ?: SUPERVISOR
        }
    }
}
