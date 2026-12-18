package com.natsax.vestuario.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Prenda::class], version = 1, exportSchema = false)
abstract class VestuarioDb : RoomDatabase() {
    abstract fun prendas(): PrendaDao

    companion object {
        fun crear(context: Context): VestuarioDb =
            Room.databaseBuilder(context, VestuarioDb::class.java, "vestuario.db").build()
    }
}
