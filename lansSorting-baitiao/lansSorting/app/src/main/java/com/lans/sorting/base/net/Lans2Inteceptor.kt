package com.lans.sorting.base.net

import android.text.TextUtils
import android.util.Log
import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONObject
import com.lans.sorting.MainApp
import com.lans.sorting.bean.UserBean
import com.lans.sorting.config.KEY_USERBEAN
import com.lans.sorting.utils.PrefUtils
import com.lans.sorting.utils.T
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okio.Buffer
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

class Lans2Inteceptor : Interceptor {

    companion object {
        private val UTF8: Charset = StandardCharsets.UTF_8
        private const val TAG = "http"
        private const val MAX_LOG_LEN = 3000   // Logcat 单条约 4KB，留点余量
    }

    // ==================== 请求头 ====================
    private fun addHeader(builder: Request.Builder): Request {
        builder.addHeader("Content-Type", "application/json;charset=UTF-8")

        val userJson = PrefUtils.getInstance().getString(KEY_USERBEAN, "")
        if (!TextUtils.isEmpty(userJson)) {
            try {
                val userBean = JSON.parseObject(userJson, UserBean::class.java)
                if (userBean != null && !TextUtils.isEmpty(userBean.accessToken)) {
                    builder.addHeader("Authorization", userBean.accessToken)
                }
            } catch (e: Exception) {
                BLog.i(TAG, "parse UserBean error: ${e.message}")
            }
        }
        return builder.build()
    }

    // ==================== 入口 ====================
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = addHeader(chain.request().newBuilder())

        // 1. 打印请求信息
        logRequest(request)

        // 2. 发送请求
        val response = try {
            chain.proceed(request)
        } catch (e: Exception) {
            BLog.i(TAG, "chain.proceed error: ${e.message}")
            throw e
        }

        // 3. 打印响应信息
        logResponse(response)

        return response
    }

    // ==================== 打印请求 ====================
    private fun logRequest(request: Request) {
        try {
            BLog.i(TAG, "-----请求头-----")
            val headers = request.headers
            for (i in 0 until headers.size) {
                BLog.i(TAG, headers.name(i) + ": " + headers.value(i))
            }

            BLog.i(TAG, "-----请求参数-----")
            BLog.i(TAG, "url: ${request.url}")
            BLog.i(TAG, "method: ${request.method}")

            val body = request.body
            if (body != null) {
                val contentType = body.contentType()
                if (contentType != null) {
                    BLog.i(TAG, "Content-Type: $contentType")
                    val buffer = Buffer()
                    body.writeTo(buffer)
                    val charset = contentType.charset(UTF8) ?: UTF8
                    logLong(TAG, "请求体: " + buffer.readString(charset))
                }
            }
        } catch (e: Exception) {
            BLog.i(TAG, "logRequest error: ${e.message}")
        }
    }

    // ==================== 打印响应 ====================
    private fun logResponse(response: Response) {
        BLog.i(TAG, "responseCode: ${response.code} - ${response.message}")

        val body = response.body
        if (body == null) {
            BLog.i(TAG, "Response body is null")
            return
        }

        try {
            // peekBody 不会消费原始 body，不影响 Retrofit 后续解析
            val responseStr = response.peekBody(Long.MAX_VALUE).string()
            if (TextUtils.isEmpty(responseStr)) {
                BLog.i(TAG, "Response body is empty")
                return
            }

            if (response.code >= 400) {
                logErrorBody(responseStr)
                MainApp.mainHandler!!.post { //要是外部也使用了toast,那么这里会被顶替掉
                    T.showShortCenter_long(responseStr)
                }
            } else {
                logLong(TAG, "Response Body: $responseStr")
//                BLog.i(TAG, "Response Body: $responseStr")
            }
        } catch (e: Exception) {
            BLog.i(TAG, "read response body error: ${e.message}")
            e.printStackTrace()
        }
    }

    // ==================== 解析错误响应 ====================
    private fun logErrorBody(responseStr: String) {
        BLog.i(TAG, "========== 请求失败 ==========")
        try {
            val json = JSON.parseObject(responseStr)
            if (json != null) {
                val status = json.getInteger("status")
                val error = json.getString("error")
                val exception = json.getString("exception")
                val message = json.getString("message")
                val trace = json.getString("trace")
                val path = json.getString("path")

                BLog.i(TAG, "path      : $path")
                BLog.i(TAG, "status    : $status")
                BLog.i(TAG, "error     : $error")
                BLog.i(TAG, "exception : $exception")
                BLog.i(TAG, "message   : $message")

                if (!TextUtils.isEmpty(trace)) {
                    logLong(TAG, "trace     : $trace")
                }
            } else {
                logLong(TAG, "Response Body: $responseStr")
            }
        } catch (e: Exception) {
            // 不是 JSON，直接原样打印
            logLong(TAG, "Response Body: $responseStr")
        }
        BLog.i(TAG, "==============================")
    }

    // ==================== 分段打印长日志 ====================
    private fun logLong(tag: String, msg: String) {
        if (msg.length <= MAX_LOG_LEN) {
            BLog.i(tag, msg)
            return
        }
        var i = 0
        val len = msg.length
        var part = 1
        while (i < len) {
            val end = minOf(i + MAX_LOG_LEN, len)
            BLog.i(tag, "[part $part] " + msg.substring(i, end))
            i = end
            part++
        }
    }
}