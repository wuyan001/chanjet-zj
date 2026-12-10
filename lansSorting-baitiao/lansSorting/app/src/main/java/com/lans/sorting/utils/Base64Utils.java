package com.lans.sorting.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import java.io.ByteArrayOutputStream;

public class Base64Utils {
    /**
     * 可手动添加:    `data:image/png;base64,`
     */
    public static String bitmapToBase64(Bitmap bitmap) {
        if (null == bitmap) throw new NullPointerException();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream );
        return Base64.encodeToString(byteArrayOutputStream .toByteArray(), Base64.DEFAULT);
    }
    public static Bitmap base64ToBitmap(String base64) {
        byte[] decode = Base64.decode(base64.split(",")[1],Base64.DEFAULT);
        Bitmap mBitmap = BitmapFactory.decodeByteArray(decode,0,decode.length);
        return mBitmap;
    }


}
