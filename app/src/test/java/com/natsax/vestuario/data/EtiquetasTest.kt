package com.natsax.vestuario.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EtiquetasTest {
    @Test
    fun juntaVariantesDeLaMismaEtiqueta() {
        val orden = Etiquetas.enOrden(listOf("clásico,oficina", "clasic", "clásica,fiesta", "Oficina"))
        assertEquals(listOf("clásico", "oficina", "clasic", "clásica", "fiesta"), orden)
        val grupos = Etiquetas.grupos(orden)
        assertEquals(listOf("clásico", "clasic", "clásica"), grupos.first())
        assertEquals(3, grupos.size)
    }

    @Test
    fun sugiereLaPrimeraGuardada() {
        val orden = listOf("clásico", "clasic", "clásica", "casual")
        assertEquals("clásico", Etiquetas.sugerir("clasi", orden, emptyList()).first())
        assertEquals(listOf("clásico"), Etiquetas.sugerir("clasica", orden, emptyList()))
    }

    @Test
    fun noJuntaPalabrasDistintas() {
        assertFalse(Etiquetas.parecidas("casual", "clásico"))
        assertFalse(Etiquetas.parecidas("rosa", "rojo"))
        assertTrue(Etiquetas.parecidas("Elegante", "elegantes"))
    }

    @Test
    fun prediceLaPalabraQueSeEscribe() {
        val vocab = listOf("Negro", "Blusa", "Cuello de tortuga", "clásico")
        assertEquals(listOf("Negro"), Etiquetas.predecir("neg", vocab))
        assertEquals(listOf("blusa Negro"), Etiquetas.predecir("blusa ne", vocab))
        assertEquals(listOf("Cuello de tortuga"), Etiquetas.predecir("cuello de t", vocab))
        assertEquals(listOf("clásico"), Etiquetas.predecir("clasi", vocab))
        assertTrue(Etiquetas.predecir("negro ", vocab).isEmpty())
    }

    @Test
    fun mayusculaInicial() {
        assertEquals("Clásico", "clásico".conMayuscula())
        assertEquals("Blazer beige", "blazer beige".conMayuscula())
        assertEquals("Clásico,Oficina", etiquetasConMayuscula("clásico, oficina,Clásico"))
    }
}
