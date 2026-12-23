package com.natsax.vestuario.data

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Comprueba que las prendas guardadas en versiones anteriores sobreviven a la actualización. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class MigracionTest {
    private val nombre = "prueba-migracion.db"

    @get:Rule
    val ayudante = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), VestuarioDb::class.java)

    @Test
    fun deVersion1AVersion4ConservaLasPrendas() {
        ayudante.createDatabase(nombre, 1).apply {
            execSQL(
                "INSERT INTO prendas (clave, tipo, color, climas, etiquetas, fotoFrente, fotoEspalda, " +
                    "fechaRegistro, capa, estado) VALUES ('BLU-001', 'Blusa', 'Blanco', 'Calor,Templado', " +
                    "'oficina,básica', '/f.png', '/e.png', 1734550000000, 'Arriba', 'En uso')",
            )
            close()
        }
        ayudante.runMigrationsAndValidate(nombre, 5, true, *VestuarioDb.migraciones).close()

        val db = Room.databaseBuilder(ApplicationProvider.getApplicationContext(), VestuarioDb::class.java, nombre)
            .addMigrations(*VestuarioDb.migraciones)
            .allowMainThreadQueries()
            .build()
        val prendas = runBlocking { db.prendas().todas().first() }
        assertEquals(1, prendas.size)
        val p = prendas.first()
        assertEquals("BLU-001", p.clave)
        assertEquals("oficina,básica", p.etiquetas)
        assertEquals(0, p.ajuste)
        assertEquals(1f, p.escala)
        assertEquals(false, p.necesitaReparacion)
        assertEquals(0L, p.posponerAlarmaHasta)
        assertEquals(true, p.activa)
        db.close()
    }

    @Test
    fun deVersion2AVersion4ConservaLasPrendas() {
        ayudante.createDatabase(nombre, 2).apply {
            execSQL(
                "INSERT INTO prendas (clave, tipo, color, climas, etiquetas, fotoFrente, fotoEspalda, " +
                    "fechaRegistro, capa, estado, ajuste, comodidad) VALUES ('PAN-003', 'Pantalón', 'Negro', " +
                    "'Frío', '', '/f.png', '/e.png', 1734550000000, 'Abajo', 'En uso', 4, 5)",
            )
            execSQL("INSERT INTO tipos_propios (nombre, prefijo, capa) VALUES ('Kimono', 'KIM', 'Encima')")
            close()
        }
        ayudante.runMigrationsAndValidate(nombre, 5, true, VestuarioDb.DE_2_A_3, VestuarioDb.DE_3_A_4, VestuarioDb.DE_4_A_5).close()
    }

    @Test
    fun deVersion3AVersion4ConservaOutfitsYBitacora() {
        ayudante.createDatabase(nombre, 3).apply {
            execSQL(
                "INSERT INTO prendas (clave, tipo, color, climas, etiquetas, fotoFrente, fotoEspalda, fechaRegistro, " +
                    "capa, estado, ajuste, comodidad, calificacion, necesitaReparacion, reparacionNota, vecesUsada, " +
                    "ultimoUso, posX, posY, escala) VALUES ('VES-001', 'Vestido', 'Negro', 'Templado', '', '/f.png', " +
                    "'/e.png', 1734550000000, 'Cuerpo completo', 'En uso', 3, 4, 5, 0, '', 2, 1734560000000, 0.1, 0, 1.2)",
            )
            execSQL("INSERT INTO outfits (nombre, estilo, estrellas, favorito, fecha, prendas) VALUES ('Cena', 'Elegante', 5, 1, 1734560000000, '1')")
            execSQL("INSERT INTO observaciones (prendaId, fecha, texto) VALUES (1, 1734560000000, 'se arruga')")
            close()
        }
        ayudante.runMigrationsAndValidate(nombre, 5, true, VestuarioDb.DE_3_A_4, VestuarioDb.DE_4_A_5).apply {
            query("SELECT COUNT(*) FROM outfits").use { it.moveToFirst(); assertEquals(1, it.getInt(0)) }
            query("SELECT escala FROM prendas").use { it.moveToFirst(); assertEquals(1.2, it.getDouble(0), 0.001) }
            close()
        }
    }

    @Test
    fun deVersion4AVersion5ConservaComprasYAgenda() {
        ayudante.createDatabase(nombre, 4).apply {
            execSQL("INSERT INTO compras (texto, nota, origen, comprada, fecha) VALUES ('Blazer beige', '', 'Agregado a mano', 0, 1734560000000)")
            close()
        }
        ayudante.runMigrationsAndValidate(nombre, 5, true, VestuarioDb.DE_4_A_5).apply {
            query("SELECT COUNT(*) FROM compras").use { it.moveToFirst(); assertEquals(1, it.getInt(0)) }
            execSQL("INSERT INTO inspiraciones (nombre, foto, piezas, fecha) VALUES ('Pinterest', '/i.jpg', 'Blazer|Beige', 1)")
            close()
        }
    }
}
