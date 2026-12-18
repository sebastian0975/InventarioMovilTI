package com.example.inventariomovilti

data class ErroresUsuario(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val clave: String = "",
    val repetir: String = ""
) {
    val esValido: Boolean
        get() = nombre.isEmpty() &&
                correo.isEmpty() &&
                telefono.isEmpty() &&
                clave.isEmpty() &&
                repetir.isEmpty()
}

object ValidadorUsuario {

    private val formatoCorreo = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun validarNombre(nombre: String): String {
        return if (nombre.isBlank()) {
            "Ingresa el nombre"
        } else if (nombre.trim().length < 3) {
            "El nombre es muy corto"
        } else {
            ""
        }
    }

    fun validarCorreo(correo: String): String {
        return if (correo.isBlank()) {
            "Ingresa el correo"
        } else if (!formatoCorreo.matches(correo.trim())) {
            "El correo no es valido"
        } else {
            ""
        }
    }

    fun validarTelefono(telefono: String): String {
        if (telefono.isBlank()) return ""
        return if (telefono.trim().length < 8 || !telefono.trim().all { it.isDigit() }) {
            "El telefono debe tener al menos 8 numeros"
        } else {
            ""
        }
    }

    fun validarClave(clave: String, obligatoria: Boolean = true): String {
        if (clave.isEmpty() && !obligatoria) return ""
        return if (clave.length < 6) {
            "La clave debe tener al menos 6 caracteres"
        } else {
            ""
        }
    }

    fun validarRepetir(clave: String, repetir: String): String {
        return if (clave != repetir) "Las claves no coinciden" else ""
    }

    fun validar(
        nombre: String,
        correo: String,
        telefono: String,
        clave: String,
        repetir: String,
        claveObligatoria: Boolean = true
    ): ErroresUsuario {
        return ErroresUsuario(
            nombre = validarNombre(nombre),
            correo = validarCorreo(correo),
            telefono = validarTelefono(telefono),
            clave = validarClave(clave, claveObligatoria),
            repetir = validarRepetir(clave, repetir)
        )
    }

    fun validarLogin(correo: String, clave: String): ErroresUsuario {
        return ErroresUsuario(
            correo = validarCorreo(correo),
            clave = if (clave.isEmpty()) "Ingresa la clave" else ""
        )
    }

    fun validarRecuperacion(
        correo: String,
        clave: String,
        repetir: String
    ): ErroresUsuario {
        return ErroresUsuario(
            correo = validarCorreo(correo),
            clave = validarClave(clave),
            repetir = validarRepetir(clave, repetir)
        )
    }
}
