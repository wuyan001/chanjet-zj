package com.lans.sorting.utils

import org.xmlpull.v1.XmlPullParserFactory
import org.xmlpull.v1.XmlSerializer
import java.io.StringWriter
import kotlin.reflect.full.memberProperties


object XMlUtils {

    fun <T : Any> objToXml(obj: T): String {
        val serializer: XmlSerializer = XmlPullParserFactory.newInstance().newSerializer()
        val writer = StringWriter()

        serializer.setOutput(writer)
        serializer.startDocument("UTF-8", true)

        // 生成XML根元素的标签，例如：<object>
        serializer.startTag(null, "object")

        // 使用 Kotlin 反射获取对象的所有属性
        obj::class.memberProperties.forEach { prop ->
            // 写入属性标签，例如：<fieldName>
            serializer.startTag(null, prop.name)

            // 写入属性值
            serializer.text(prop.call(obj).toString())

            // 结束属性标签，例如：</fieldName>
            serializer.endTag(null, prop.name)
        }

        // 结束XML根元素的标签，例如：</object>
        serializer.endTag(null, "object")

        serializer.endDocument()

        return writer.toString()
}
}