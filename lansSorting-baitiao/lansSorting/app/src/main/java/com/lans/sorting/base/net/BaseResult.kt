package com.lans.sorting.base.net

 class BaseResult<T>{
     var data:T?=null
     var msg:String = ""
     var code:Int = -1
     override fun toString(): String {
         return "BaseResult(data=$data, msg='$msg', code=$code)"
     }
 }