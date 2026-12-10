package com.lans.sorting.base.net

import com.lans.sorting.bean.GoodsSaleCollectBean
import com.lans.sorting.bean.ItemBomBean
import com.lans.sorting.bean.ItemSaleDetail
import com.lans.sorting.bean.OrderItemSaleBean
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.bean.StorageBean
import com.lans.sorting.bean.UserBean
import com.lans.sorting.dto.LayoutInfo
import com.lans.sorting.dto.PathBean
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface NetService {

    @POST("/login")
    suspend fun login(@Body requestBody: RequestBody): BaseResult<UserBean?>

    @POST("/mordersale/customer/listCustomer")
    suspend fun list_order_customer(@Query("refreshRemote") refreshRemote:Boolean,@Body requestBody: RequestBody): BaseResult<List<OrderSaleBean>>
    @GET("/mordersale/customer/getById")
    suspend fun list_order_byId(@Query("orderId") orderId:Long): BaseResult<OrderSaleBean?>
    @GET("/mordersale/customer/getById2")
    suspend fun list_order_byId2(@Query("orderId") orderId:Long): BaseResult<OrderSaleBean?>

    @POST("/mordersale/customer/saveGoods")
    suspend fun saveGoods(@Body requestBody: RequestBody): BaseResult<OrderItemSaleBean?>


    @POST("/mordersale/customer/updateGoodsActualWeight")
    suspend fun updateGoodsActualWeight(@Body requestBody: RequestBody): BaseResult<String?>

    @POST("/mordersale/customer/quickSort")
    suspend fun quickSort(@Body requestBody: RequestBody): BaseResult<String?>



    @POST("/mordersale/goods/quickSort")
//    suspend fun quickSort2(@Body requestBody: RequestBody): BaseResult<List<StorageBean>?>
    suspend fun quickSort2(@Body requestBody: RequestBody): BaseResult<String?>

    @POST("/mordersale/customer/resetSort")
    suspend fun resetSort(@Body requestBody: RequestBody): BaseResult<List<StorageBean>?>
    @POST("/mordersale/goods/resetSort")
    suspend fun resetSort2(@Body requestBody: RequestBody): BaseResult<List<StorageBean>?>

    @POST("/mordersale/goods/list")
    suspend fun list_goods_collect(@Query("refreshRemote") refreshRemote:Boolean,@Body requestBody: RequestBody): BaseResult<List<GoodsSaleCollectBean>>


    @GET("/mordersale/goods/list_goods_detail")
//        suspend fun list_goods_detail(@Query("bizDate") bizDate:String,@Query("productCode") productCode:String): BaseResult<List<OrderItemSaleBean>?>
   suspend fun list_goods_detail(@Query("list_item_ids") list_item_ids:String): BaseResult<List<OrderItemSaleBean>?>


    @GET("/mstorage/list")
    suspend fun list_storage(@Query("productCode")productCode:String?="",@Query("cutProduct")cutProduct:Boolean=false): BaseResult<List<StorageBean>?>

    @GET("/path/list")
    suspend fun list_path(): BaseResult<List<PathBean>?>

    @POST("/printlabel/saveOrUpdate")
    suspend fun pushPrintLable(@Body requestBody: RequestBody): BaseResult<String?>

    @GET("/printlabel/getLableByOrgId")
    suspend fun getLableByOrgId(): BaseResult<List<LayoutInfo>?>

    @GET("/mbom/listParentBomByName")
    suspend fun listParentBomByName(@Query("goodsName") goodsName:String): BaseResult<List<ItemBomBean>?>


    @POST("/mbom/saveAssemblyOrder")
    suspend fun saveAssemblyOrder(@Body requestBody: RequestBody): BaseResult<Any?>


    @GET("/mordersale/customer/getItemByIdWithDetails")
    suspend fun getItemByIdWithDetails(@Query("itemId") itemId:Long): BaseResult<List<ItemSaleDetail>?>
}