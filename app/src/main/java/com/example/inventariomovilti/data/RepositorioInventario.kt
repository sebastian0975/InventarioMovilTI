package com.example.inventariomovilti.data

import android.content.Context
import com.example.inventariomovilti.model.Movimiento
import com.example.inventariomovilti.model.Producto
import org.json.JSONArray
import org.json.JSONObject

object RepositorioInventario {

    private const val ARCHIVO = "inventario"
    private const val CLAVE = "productos"
    private const val CLAVE_MOVIMIENTOS = "movimientos"

    fun guardar(context: Context, productos: List<Producto>) {
        val preferencias = context.getSharedPreferences(
            ARCHIVO, Context.MODE_PRIVATE
        )

        val lista = JSONArray()

        productos.forEach {
            val objeto = JSONObject()
            objeto.put("nombre", it.nombre)
            objeto.put("stock", it.stock)
            objeto.put("minimo", it.minimo)
            objeto.put("foto", it.foto)
            lista.put(objeto)
        }

        preferencias.edit().putString(CLAVE, lista.toString()).apply()
    }

    fun cargar(context: Context): List<Producto> {
        val preferencias = context.getSharedPreferences(
            ARCHIVO, Context.MODE_PRIVATE
        )

        val datos = preferencias.getString(CLAVE, null)
            ?: return listOf(
                Producto("Notebook HP", 10, 3),
                Producto("Mouse Logitech", 25, 5),
                Producto("Teclado mecanico", 5, 5),
                Producto("Monitor Samsung", 3, 4)
            )

        return try {
            val lista = JSONArray(datos)
            val productos = mutableListOf<Producto>()

            for (i in 0 until lista.length()) {
                val objeto = lista.getJSONObject(i)

                productos.add(
                    Producto(
                        objeto.getString("nombre"),
                        objeto.getInt("stock"),
                        objeto.getInt("minimo"),
                        objeto.optString("foto", "")
                    )
                )
            }

            productos
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun guardarMovimientos(
        context: Context,
        movimientos: List<Movimiento>
    ) {
        val preferencias = context.getSharedPreferences(
            ARCHIVO, Context.MODE_PRIVATE
        )

        val lista = JSONArray()

        movimientos.forEach {
            val objeto = JSONObject()
            objeto.put("producto", it.producto)
            objeto.put("tipo", it.tipo)
            objeto.put("cantidad", it.cantidad)
            objeto.put("observacion", it.observacion)
            lista.put(objeto)
        }

        preferencias.edit()
            .putString(CLAVE_MOVIMIENTOS, lista.toString())
            .apply()
    }

    fun cargarMovimientos(context: Context): List<Movimiento> {
        val preferencias = context.getSharedPreferences(
            ARCHIVO, Context.MODE_PRIVATE
        )

        val datos = preferencias.getString(CLAVE_MOVIMIENTOS, null)
            ?: return emptyList()

        return try {
            val lista = JSONArray(datos)
            val movimientos = mutableListOf<Movimiento>()

            for (i in 0 until lista.length()) {
                val objeto = lista.getJSONObject(i)

                movimientos.add(
                    Movimiento(
                        objeto.getString("producto"),
                        objeto.getString("tipo"),
                        objeto.getInt("cantidad"),
                        objeto.getString("observacion")
                    )
                )
            }

            movimientos
        } catch (e: Exception) {
            emptyList()
        }
    }
}