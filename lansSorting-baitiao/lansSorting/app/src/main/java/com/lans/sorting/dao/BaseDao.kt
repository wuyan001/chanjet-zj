package com.lans.sorting.dao

import androidx.room.*

@Dao
interface BaseDao<T> {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(bean:T):Long
    @Delete
    fun delete(t:T)
    @Update
    fun update(t:T)
    @Update
    fun updateList(list:List<T>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertList(list:List<T>)
    @Delete
    fun deleteList(list: List<T>)
    @Delete
    fun deleteSome(vararg elements:T)

}