package com.lans.sorting.utils

import android.util.Base64
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

object ZipBase64Utils3 {

    fun compressBase64String(base64String: String): String {
        val bytes = Base64.decode(base64String, Base64.DEFAULT)
        val outputStream = ByteArrayOutputStream()
        val gzipOutputStream = GZIPOutputStream(outputStream)
        gzipOutputStream.write(bytes)
        gzipOutputStream.close()
        val compressedBytes = outputStream.toByteArray()
        outputStream.close()
        return Base64.encodeToString(compressedBytes, Base64.DEFAULT)
    }

    fun decompressBase64String(compressedBase64String: String): String {
        val compressedBytes = Base64.decode(compressedBase64String, Base64.DEFAULT)
        val inputStream = ByteArrayInputStream(compressedBytes)
        val gzipInputStream = GZIPInputStream(inputStream)
        val outputStream = ByteArrayOutputStream()
        var count: Int
        val buffer = ByteArray(8192)
        while (gzipInputStream.read(buffer).also { count = it } != -1) {
            outputStream.write(buffer, 0, count)
        }
        gzipInputStream.close()
        inputStream.close()
        outputStream.close()
        return Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
    }

}