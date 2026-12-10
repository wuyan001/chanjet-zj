package com.lans.sorting.base.net

import android.text.TextUtils
import com.alibaba.fastjson.JSON
import com.lans.sorting.bean.UserBean
import com.lans.sorting.config.KEY_USERBEAN
import com.lans.sorting.utils.PrefUtils
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okio.Buffer
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

class LansInteceptor() : Interceptor {

    val UTF8: Charset = StandardCharsets.UTF_8
    val TAG = "http"
    private fun addHeader(builder: Request.Builder): Request {
         builder.addHeader("Content-Type", "application/json;charset=UTF-8");
        val user_json =   PrefUtils.getInstance().getString(KEY_USERBEAN,"")
            val userBean = JSON.parseObject(user_json, UserBean::class.java)
        if (!TextUtils.isEmpty(user_json)){
            if (!TextUtils.isEmpty(userBean.accessToken)){
                builder.addHeader("Authorization", userBean.accessToken)

            }
        }

        val request = builder.build()
        return request
    }
    override fun intercept(chain: Interceptor.Chain): Response {
        val request_origin = chain.request()
        val request = addHeader(request_origin.newBuilder())


        /**
         * 上海第一医院,并且是登录接口---返回自定义的response
         */
        val response = chain.proceed(request) //发送请求

        BLog.i(TAG, "-----请求头-----")
        val headers = request.headers
        val headerSize = headers.size
        for (i in 0 until headerSize) {
            BLog.i(TAG, headers.name(i) + ":" + headers.value(i))
        }
        BLog.i(TAG, "-----请求参数-----")
        BLog.i(TAG, "url: " + request.url)
        val requestbody = request.body
        BLog.i(TAG, "method: " + request.method)
        requestbody?.let {
            val contenttype = it.contentType()
            if (contenttype != null) {
                BLog.i(TAG, "Content-Type:: " + it.contentType())
                val buffer = Buffer()
                it.writeTo(buffer)
                val charset = contenttype.charset(UTF8)
                BLog.i(TAG, buffer.readString(charset!!))
            }

        }

        val body = response.body
        BLog.i(TAG, "responseCode: ${response.code} - ${response.message}")

//        body?.let {
//            val source = it.source()
//            source.request(Long.MAX_VALUE)
//            val buffer = source.buffer
//            val responseStr = buffer.clone().readString(UTF8)
//            BLog.i(TAG, "data\n$responseStr")
//
//        }

        try {
            if (body != null) {
                val source = body.source()
                source.request(Long.MAX_VALUE) // 解锁内容
                val buffer = source.buffer
                val charset = body.contentType()?.charset(UTF8) ?: UTF8
                val responseStr = buffer.clone().readString(charset)
                BLog.i(TAG, "Response Body: $responseStr")
            } else {
                BLog.i(TAG, "Response body is null")
            }
        } catch (e: Exception) {
            BLog.i(TAG, "exception::"+e.toString())

        }

        return response
    }
}