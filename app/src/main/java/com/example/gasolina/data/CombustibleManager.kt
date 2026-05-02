package com.example.gasolina.data

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

data class RegistroCombustible(
    val tipo: String,
    val precio: Double,
    val fecha: String,
    val notas: String
)

object CombustibleManager {

    private const val ARCHIVO = "precios_combustible.txt"
    private const val SEP = "||"

    fun guardar(context: Context, registro: RegistroCombustible) {
        try {
            context.openFileOutput(ARCHIVO, Context.MODE_APPEND).use { stream ->
                OutputStreamWriter(stream).use { writer ->
                    writer.write(
                        "${registro.tipo}$SEP${registro.precio}$SEP${registro.fecha}$SEP${registro.notas}\n"
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun leerTodos(context: Context): List<RegistroCombustible> {
        val lista = mutableListOf<RegistroCombustible>()

        return try {
            val reader = BufferedReader(
                InputStreamReader(context.openFileInput(ARCHIVO))
            )

            var linea = reader.readLine()

            while (linea != null) {
                val p = linea.split(SEP)

                if (p.size >= 4) {
                    lista.add(
                        RegistroCombustible(
                            tipo = p[0],
                            precio = p[1].toDoubleOrNull() ?: 0.0,
                            fecha = p[2],
                            notas = p[3]
                        )
                    )
                }

                linea = reader.readLine()
            }

            reader.close()

            lista.reversed() // últimos primero
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }


    fun ultimoPrecio(context: Context, tipo: String): RegistroCombustible? =
        leerTodos(context).firstOrNull { it.tipo == tipo }
}