package com.cpo.ut7_censoejercitoreal

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AdminSQLiteOpenHelper(
    context: Context,
    name: String,
    factory: SQLiteDatabase.CursorFactory?,
    version: Int
) : SQLiteOpenHelper(context, name, factory, version) {

    // Se ejecuta cuando el archivo ejercito.db no existe todavía
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE batallones (" +
                    "nombre TEXT PRIMARY KEY, " +
                    "soldados INTEGER NOT NULL)"
        )
    }

    // Se ejecuta al incrementar la versión del esquema
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS batallones")
        onCreate(db)
    }
}
