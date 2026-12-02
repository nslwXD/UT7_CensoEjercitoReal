package com.cpo.ut7_censoejercitoreal

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etSoldados: EditText
    private lateinit var btnAlta: Button
    private lateinit var btnBaja: Button
    private lateinit var btnConsultar: Button
    private lateinit var tvListado: TextView
    private lateinit var helper: AdminSQLiteOpenHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etNombre = findViewById(R.id.etNombreBatallon)
        etSoldados = findViewById(R.id.etSoldados)
        btnAlta = findViewById(R.id.btnAltaBatallon)
        btnBaja = findViewById(R.id.btnBajaBatallon)
        btnConsultar = findViewById(R.id.btnConsultarBatallones)
        tvListado = findViewById(R.id.tvListadoBatallones)

        // Crea (si no existe) databases/ejercito.db con versión 1
        helper = AdminSQLiteOpenHelper(this, "ejercito.db", null, 1)

        // 1. ALTA / ACTUALIZACIÓN
        btnAlta.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val soldados = etSoldados.text.toString().trim().toIntOrNull()

            // Validación defensiva
            if (nombre.isEmpty()) { etNombre.error = "Nombre del batallón obligatorio"; return@setOnClickListener }
            if (soldados == null || soldados < 0) { etSoldados.error = "Efectivos numéricos (0 o más)"; return@setOnClickListener }

            var db: SQLiteDatabase? = null
            try {
                db = helper.writableDatabase
                val registro = ContentValues().apply {
                    put("nombre", nombre)
                    put("soldados", soldados)
                }

                // Si la PK ya existe, se reemplaza la fila (actualiza efectivos)
                val resultado = db.insertWithOnConflict(
                    "batallones",
                    null,
                    registro,
                    SQLiteDatabase.CONFLICT_REPLACE
                )

                if (resultado != -1L) {
                    Toast.makeText(this, "Batallón censado: $nombre", Toast.LENGTH_SHORT).show()
                    limpiarCampos()
                } else {
                    Toast.makeText(this, "Error al registrar el batallón", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error de base de datos: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                db?.close()
            }
            consultarBatallones()
        }

        // 2. BAJA por clave primaria
        btnBaja.setOnClickListener {
            val nombre = etNombre.text.toString().trim()

            if (nombre.isEmpty()) { etNombre.error = "Indica el batallón a licenciar"; return@setOnClickListener }

            var db: SQLiteDatabase? = null
            try {
                db = helper.writableDatabase
                // Argumento parametrizado (?) para evitar inyección SQL
                val filasBorradas = db.delete("batallones", "nombre = ?", arrayOf(nombre))

                if (filasBorradas > 0) {
                    Toast.makeText(this, "Batallón licenciado: $nombre", Toast.LENGTH_SHORT).show()
                    limpiarCampos()
                } else {
                    etNombre.error = "No existe ese batallón en el censo"
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error de base de datos: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                db?.close()
            }
            consultarBatallones()
        }

        // 3. CONSULTA ordenada por efectivos
        btnConsultar.setOnClickListener {
            consultarBatallones()
        }
    }

    private fun consultarBatallones() {
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null
        try {
            db = helper.readableDatabase
            cursor = db.rawQuery("SELECT nombre, soldados FROM batallones ORDER BY soldados DESC", null)

            val sb = StringBuilder()
            sb.append("CENSO DEL EJÉRCITO REAL\n")
            sb.append("=======================\n\n")

            // Recorremos el cursor fila a fila
            if (cursor.moveToFirst()) {
                do {
                    val nombre = cursor.getString(0)
                    val soldados = cursor.getInt(1)
                    sb.append("• $nombre -> $soldados efectivos\n")
                } while (cursor.moveToNext())
            } else {
                sb.append("No hay batallones registrados.")
            }

            tvListado.text = sb.toString()
        } catch (e: Exception) {
            Toast.makeText(this, "Error al consultar: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            // Cerramos siempre cursor y conexión
            cursor?.close()
            db?.close()
        }
    }

    private fun limpiarCampos() {
        etNombre.text.clear()
        etSoldados.text.clear()
    }
}
