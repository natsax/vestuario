package com.natsax.vestuario

import android.app.Application
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.QuitarFondo
import com.natsax.vestuario.data.Respaldo
import com.natsax.vestuario.data.Preferencias
import com.natsax.vestuario.avisos.Avisos
import com.natsax.vestuario.data.VestuarioDb

class VestuarioApp : Application() {
    lateinit var closet: Closet
        private set
    lateinit var quitarFondo: QuitarFondo
        private set
    lateinit var respaldo: Respaldo
        private set
    lateinit var preferencias: Preferencias
        private set

    override fun onCreate() {
        super.onCreate()
        val db = VestuarioDb.crear(this)
        closet = Closet(db.prendas(), db.catalogo(), db.bitacora(), db.listas())
        quitarFondo = QuitarFondo(this)
        respaldo = Respaldo(this, db.prendas(), db.catalogo(), db.bitacora(), db.listas())
        preferencias = Preferencias(this)
        Avisos.crearCanales(this)
        Avisos.programar(this)
    }
}
