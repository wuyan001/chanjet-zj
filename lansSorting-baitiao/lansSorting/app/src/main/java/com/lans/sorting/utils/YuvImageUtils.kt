package com.lans.sorting.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicYuvToRGB
import android.renderscript.Type
import com.lans.sorting.MainApp
import java.io.ByteArrayOutputStream

class YuvImageUtils {
    private var renderScript: RenderScript? = null
    private var yuvToRgbIntrinsic: ScriptIntrinsicYuvToRGB? = null
    private var allocationIn: Allocation? = null
    private var allocationOut: Allocation? = null
     companion object{
         val instance = YuvImageUtils()
     }
    fun yuv2bitmap(data: ByteArray, width: Int, height: Int):Bitmap {
        if (renderScript == null) {
            renderScript = RenderScript.create(MainApp.context)
            yuvToRgbIntrinsic =
                ScriptIntrinsicYuvToRGB.create(renderScript, Element.U8_4(renderScript))
        }
        if (allocationIn == null) {
            val yuvType = Type.Builder(renderScript, Element.U8(renderScript)).setX(data.size)
            allocationIn =
                Allocation.createTyped(renderScript, yuvType.create(), Allocation.USAGE_SCRIPT)
            val rgbaType = Type.Builder(renderScript, Element.RGBA_8888(renderScript))
                .setX(width)
                .setY(height)
            allocationOut =
                Allocation.createTyped(renderScript, rgbaType.create(), Allocation.USAGE_SCRIPT)
        }

        val mCameraImage =
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        try {
            allocationIn!!.copyFrom(data)
            yuvToRgbIntrinsic!!.setInput(allocationIn)
            yuvToRgbIntrinsic!!.forEach(allocationOut)
            allocationOut!!.copyTo(mCameraImage)
        } catch (e: Exception) {
        }
        return  mCameraImage

    }

    fun yuv2Bitmap(yuv: ByteArray, width: Int, height: Int): Bitmap? {
        var bitmap: Bitmap? = null
        try {
            val bos = ByteArrayOutputStream(yuv.size)
            val yuvImage = YuvImage(yuv, ImageFormat.NV21, width, height, null)
            val success = yuvImage.compressToJpeg(Rect(0, 0, width, height), 100, bos)
            if (success) {
                val buffer = bos.toByteArray()
                bitmap = BitmapFactory.decodeByteArray(buffer, 0, buffer.size)
            }
            bos.flush()
            bos.close()
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
        return bitmap
    }
}