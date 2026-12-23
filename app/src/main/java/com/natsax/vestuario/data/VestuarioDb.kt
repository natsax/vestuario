package com.natsax.vestuario.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Prenda::class, TipoPropio::class, ColorPropio::class, Observacion::class, Uso::class, Outfit::class, Compra::class, Agendado::class, Inspiracion::class],
    version = 5,
    exportSchema = true,
)
abstract class VestuarioDb : RoomDatabase() {
    abstract fun prendas(): PrendaDao
    abstract fun catalogo(): CatalogoDao
    abstract fun bitacora(): BitacoraDao
    abstract fun listas(): ListasDao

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

        /** Versión 4: lista de compras, agenda del calendario y posponer la alarma de olvidadas. */
        val DE_3_A_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE prendas ADD COLUMN posponerAlarmaHasta INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS compras (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "texto TEXT NOT NULL, nota TEXT NOT NULL, origen TEXT NOT NULL, " +
                        "comprada INTEGER NOT NULL, fecha INTEGER NOT NULL)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS agenda (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "dia INTEGER NOT NULL, nombre TEXT NOT NULL, prendas TEXT NOT NULL, " +
                        "outfitId INTEGER NOT NULL, usado INTEGER NOT NULL)",
                )
            }
        }

        /** Versión 5: fotos de inspiración con sus piezas. */
        val DE_4_A_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS inspiraciones (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "nombre TEXT NOT NULL, foto TEXT NOT NULL, piezas TEXT NOT NULL, fecha INTEGER NOT NULL)",
                )
            }
        }

        val migraciones = arrayOf(DE_1_A_2, DE_2_A_3, DE_3_A_4, DE_4_A_5)

        fun crear(context: Context): VestuarioDb =
            Room.databaseBuilder(context, VestuarioDb::class.java, "vestuario.db")
                .addMigrations(*migraciones)
                .build()
    }
}
