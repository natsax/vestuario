package com.natsax.vestuario.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Prenda::class, TipoPropio::class, ColorPropio::class, Observacion::class, Uso::class, Outfit::class],
    version = 3,
    exportSchema = true,
)
abstract class VestuarioDb : RoomDatabase() {
    abstract fun prendas(): PrendaDao
    abstract fun catalogo(): CatalogoDao
    abstract fun bitacora(): BitacoraDao

    companion object {
        /** Versión 2: tipos y colores propios, estrellas de ajuste y comodidad. */
        val DE_1_A_2 = object : Migration(1, 2) {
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

        /** Versión 3: bitácora, usos, outfits y ajuste de cada prenda en el maniquí. */
        val DE_2_A_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                listOf(
                    "calificacion INTEGER NOT NULL DEFAULT 0",
                    "necesitaReparacion INTEGER NOT NULL DEFAULT 0",
                    "reparacionNota TEXT NOT NULL DEFAULT ''",
                    "vecesUsada INTEGER NOT NULL DEFAULT 0",
                    "ultimoUso INTEGER NOT NULL DEFAULT 0",
                    "posX REAL NOT NULL DEFAULT 0",
                    "posY REAL NOT NULL DEFAULT 0",
                    "escala REAL NOT NULL DEFAULT 1",
                ).forEach { db.execSQL("ALTER TABLE prendas ADD COLUMN $it") }
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS observaciones (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "prendaId INTEGER NOT NULL, fecha INTEGER NOT NULL, texto TEXT NOT NULL)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS usos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "prendaId INTEGER NOT NULL, fecha INTEGER NOT NULL, outfitId INTEGER NOT NULL)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS outfits (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "nombre TEXT NOT NULL, estilo TEXT NOT NULL, estrellas INTEGER NOT NULL, " +
                        "favorito INTEGER NOT NULL, fecha INTEGER NOT NULL, prendas TEXT NOT NULL)",
                )
            }
        }

        fun crear(context: Context): VestuarioDb =
            Room.databaseBuilder(context, VestuarioDb::class.java, "vestuario.db")
                .addMigrations(DE_1_A_2, DE_2_A_3)
                .build()
    }
}
