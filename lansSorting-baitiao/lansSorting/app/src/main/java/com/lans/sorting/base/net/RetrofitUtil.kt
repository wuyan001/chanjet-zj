package com.lans.sorting.base.net

import com.google.gson.Gson
import com.lans.sorting.config.current_base_url
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
object RetrofitUtil {
//    private  val baseUrl = "http://192.168.0.104:5001"
//    private  val baseUrl = "https://www.lansdata.site:5001"//企业应用
//    private  val baseUrl = "https://sort.lansdata.online:5001" //自建应用


    private val mOkClient = OkHttpClient.Builder()
        .callTimeout(60, TimeUnit.SECONDS)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .followRedirects(false)
//        .addInterceptor(initLogInterceptor())
//        .addInterceptor(LansInteceptor())
        .addInterceptor(Lans2Inteceptor())
        .build()

    fun getService(): NetService {
        return Retrofit.Builder()
//            .baseUrl(baseUrl)
            .baseUrl(current_base_url)
            .client(mOkClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NetService::class.java)

    }
    fun buildRequestBody(json: String): RequestBody {
        return json.toRequestBody("application/json;charset=UTF-8".toMediaTypeOrNull())
    }
    fun buildRequestBodyByObj(obj: Any): RequestBody {
        val gson = Gson()
        val data = gson.toJson(obj)
        return buildRequestBody(data)
    }
}

