package com.magnata.oficina.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.magnata.oficina.data.dao.ClientDao
import com.magnata.oficina.data.dao.ServiceItemDao
import com.magnata.oficina.data.dao.ServiceOrderDao
import com.magnata.oficina.data.dao.VehicleDao
import com.magnata.oficina.data.entity.Client
import com.magnata.oficina.data.entity.ServiceItem
import com.magnata.oficina.data.entity.ServiceOrder
import com.magnata.oficina.data.entity.Vehicle

@Database(
    entities = [Client::class, Vehicle::class, ServiceOrder::class, ServiceItem::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun vehicleDao(): VehicleDao
    abstract fun orderDao(): ServiceOrderDao
    abstract fun itemDao(): ServiceItemDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "magnata.db"
            ).build().also { INSTANCE = it }
        }
    }
}

