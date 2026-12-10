package com.lans.sorting.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lans.sorting.MainApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "data")

object DataStoreUtils {

   suspend fun  <T>put(key:String,value:T){
        MainApp.context.dataStore.edit {
            when(value){
                is String -> it[stringPreferencesKey(key)] = value
                is Int -> it[intPreferencesKey(key)] = value
                is Float -> it[floatPreferencesKey(key)] = value
                else -> throw IllegalArgumentException("This type can be saved into DataStore")
            }
        }
    }

    suspend fun <T> get(key:String, defaultValue:T):T{
     return   when(defaultValue){
            is String -> {
                MainApp.context.dataStore.data.map {
                        it[stringPreferencesKey(key)] ?:defaultValue
                }.first() as T
            }
            is Int -> {
                MainApp.context.dataStore.data.map {
                    it[intPreferencesKey(key)] ?:defaultValue
                }.first() as T
            }
            is Float -> {
                MainApp.context.dataStore.data.map {
                    it[floatPreferencesKey(key)] ?:defaultValue
                }.first() as T
            }
            else -> {
                throw IllegalArgumentException("This type can be get into DataStore")
            }
        }
    }

}