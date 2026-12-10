package com.lans.sorting.dao

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lans.sorting.MainApp
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.bean.OrderItemSaleBean

@Database(entities = [OrderSaleBean::class,OrderItemSaleBean::class],
    version =2,
    exportSchema=true,
//    autoMigrations = [
//        AutoMigration(from = 1, to = 2, spec = ),
//    ]
)
abstract  class AppDataBase:RoomDatabase() {
    abstract  val orderDao:OrderDao
    abstract  val orderItemDao:OrderItemDao


    companion object{
         val instance = Single.sin
    }
    private object Single{
        val sin:AppDataBase =
            Room.databaseBuilder(MainApp.context,AppDataBase::class.java,"lans-sorting.db")
                .fallbackToDestructiveMigration()//开发测试阶段使用
            .build()
    }
}