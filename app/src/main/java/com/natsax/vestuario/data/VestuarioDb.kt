package com.natsax.vestuario.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Prenda::class, TipoPropio::class, ColorPropio::class],
    version = 2,
    exportSchema = false,
)
abstract class VestuarioDb : RoomDatabase() {
    abstract fun prendas(): PrendaDao
    abstract fun catalogo(): CatalogoDao

    companion object {
        /** Versión 2: tipos y colores propios, estrellas de ajuste y comodidad. */
        private val DE_1_A_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE prendas ADD COLUMN ajuste INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE prendas ADD COLUMN comodidad INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS tipos_propios (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "nombre TEXT NOT NULL, prefijo TEXT NOT NULL, capa TEXT NOT NULL)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS colores_propios (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "nombre TEXT NOT NULL, argb INTEGER NOT NULL)",
                )
            }
        }

        fun crear(context: Context): VestuarioDb =
            Room.databaseBuilder(context, VestuarioDb::class.java, "vestuario.db")
                .addMigrations(DE_1_A_2)
                .build()
    }
}
