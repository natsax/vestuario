package com.natsax.vestuario

import android.app.Application
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.QuitarFondo
import com.natsax.vestuario.data.VestuarioDb

class VestuarioApp : Application() {
    lateinit var closet: Closet
        private set
    lateinit var quitarFondo: QuitarFondo
        private set

    override fun onCreate() {
        super.onCreate()
        closet = Closet(VestuarioDb.crear(this).prendas())
        quitarFondo = QuitarFondo(this)
    }
}
