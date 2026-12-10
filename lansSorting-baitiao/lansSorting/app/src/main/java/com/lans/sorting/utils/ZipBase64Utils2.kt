package com.lans.sorting.utils

import android.util.Base64
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.DeflaterOutputStream
import java.util.zip.InflaterInputStream

object ZipBase64Utils2 {
    // 压缩Base64字符串
    fun compressBase64String(base64String: String): String {
        // 解码Base64字符串为字节数组
        val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)

        // 创建一个字节数组输出流，用于存储压缩后的数据
        val outputStream = ByteArrayOutputStream()
        // 创建一个压缩输出流，并将其连接到字节数组输出流上
        val deflaterOutputStream = DeflaterOutputStream(outputStream)
        // 将解码后的字节数组写入压缩输出流中
        deflaterOutputStream.write(decodedBytes)
        // 关闭压缩输出流
        deflaterOutputStream.close()

        // 将压缩后的字节数组编码为Base64字符串并返回
        return Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
    }

    // 解压缩Base64字符串
    fun decompressBase64String(compressedBase64String: String): String {
        // 解码压缩后的Base64字符串为字节数组
        val compressedBytes = Base64.decode(compressedBase64String, Base64.DEFAULT)

        // 创建一个字节数组输入流，用于读取压缩后的数据
        val inputStream = ByteArrayInputStream(compressedBytes)
        // 创建一个解压缩输入流，并将其连接到字节数组输入流上
        val inflaterInputStream = InflaterInputStream(inputStream)
        // 创建一个字节数组输出流，用于存储解压缩后的数据
        val outputStream = ByteArrayOutputStream()

        // 从解压缩输入流中读取数据并写入字节数组输出流中
        val buffer = ByteArray(1024)
        var length = inflaterInputStream.read(buffer)
        while (length > 0) {
            outputStream.write(buffer, 0, length)
            length = inflaterInputStream.read(buffer)
        }

        // 关闭解压缩输入流和字节数组输出流
        inflaterInputStream.close()
        outputStream.close()

        // 将解压缩后的字节数组编码为Base64字符串并返回
        return Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
    }

}