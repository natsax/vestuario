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
    fun deVersion1AVersion3ConservaLasPrendas() {
        ayudante.createDatabase(nombre, 1).apply {
            execSQL(
                "INSERT INTO prendas (clave, tipo, color, climas, etiquetas, fotoFrente, fotoEspalda, " +
                    "fechaRegistro, capa, estado) VALUES ('BLU-001', 'Blusa', 'Blanco', 'Calor,Templado', " +
                    "'oficina,básica', '/f.png', '/e.png', 1734550000000, 'Arriba', 'En uso')",
            )
            close()
        }
        ayudante.runMigrationsAndValidate(nombre, 3, true, VestuarioDb.DE_1_A_2, VestuarioDb.DE_2_A_3).close()

        val db = Room.databaseBuilder(ApplicationProvider.getApplicationContext(), VestuarioDb::class.java, nombre)
            .addMigrations(VestuarioDb.DE_1_A_2, VestuarioDb.DE_2_A_3)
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
        db.close()
    }

    @Test
    fun deVersion2AVersion3ConservaLasPrendas() {
        ayudante.createDatabase(nombre, 2).apply {
            execSQL(
                "INSERT INTO prendas (clave, tipo, color, climas, etiquetas, fotoFrente, fotoEspalda, " +
                    "fechaRegistro, capa, estado, ajuste, comodidad) VALUES ('PAN-003', 'Pantalón', 'Negro', " +
                    "'Frío', '', '/f.png', '/e.png', 1734550000000, 'Abajo', 'En uso', 4, 5)",
            )
            execSQL("INSERT INTO tipos_propios (nombre, prefijo, capa) VALUES ('Kimono', 'KIM', 'Encima')")
            close()
        }
        ayudante.runMigrationsAndValidate(nombre, 3, true, VestuarioDb.DE_2_A_3).close()
    }
}
