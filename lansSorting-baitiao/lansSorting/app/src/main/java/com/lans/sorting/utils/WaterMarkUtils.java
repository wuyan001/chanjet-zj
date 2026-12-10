package com.lans.sorting.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by HP on 2023-04-01.
 */

public class WaterMarkUtils {
    private static String waterMarker = "";
    private static String waterMarker2 = "";
    public static  String  waterMark(File srcFile){ //返回base64
        FileInputStream fis = null;
        String image_base64 = "";
        try {
            fis = new FileInputStream(srcFile);
            byte[] bytes1 = new byte[fis.available()];
            fis.read(bytes1);
            Bitmap mBitmap = AddTimeWatermark(BitmapFactory.decodeByteArray(bytes1, 0, bytes1.length, null));
            image_base64 = "data:image/png;base64,"+ Base64Utils.bitmapToBase64(mBitmap);

           //bitmap回收
           mBitmap.recycle();
           mBitmap = null;


//            Log.i("lsg", "原始base64长度::"+image_64.length());
            //2.将base64进行压缩
//            image_base64 = ZipBase64Utils.toBase64ZipString(image_64); //增加解压缩
//            image_base64 = ZipBase64Utils2.INSTANCE.compressBase64String(image_64); //增加解压缩
//            image_base64 = ZipBase64Utils3.INSTANCE.compressBase64String(image_64); //增加解压缩
//            Log.i("lsg", "压缩后base64长度::"+image_base64.length());
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
        } catch (RuntimeException re) {
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return image_base64;
    }
    public static  boolean waterMark(File srcFile, File tagFile){
        FileInputStream fis = null;
        FileOutputStream fos = null;
        boolean isout=false;
        try {
            fis = new FileInputStream(srcFile);
            fos = new FileOutputStream(tagFile);
            byte[] bytes1 = new byte[fis.available()];
            fis.read(bytes1);
            Bitmap mBitmap = AddTimeWatermark(BitmapFactory.decodeByteArray(bytes1, 0, bytes1.length, null));
            mBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.flush();
            isout =true;
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
        } catch (RuntimeException re) {
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return isout;
    }
    private static Bitmap AddTimeWatermark(Bitmap mBitmap) {
        //获取原始图片与水印图片的宽与高
        int mBitmapWidth = mBitmap.getWidth();
        int mBitmapHeight = mBitmap.getHeight();
        Bitmap mNewBitmap = Bitmap.createBitmap(mBitmapWidth, mBitmapHeight, Bitmap.Config.ARGB_4444);
        Canvas mCanvas = new Canvas(mNewBitmap);
        //向位图中开始画入MBitmap原始图片
        mCanvas.drawBitmap(mBitmap, 0, 0, null);
        //添加文字
        Paint mPaint = new Paint();
        //String mFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss EEEE").format(new Date());
        //String str ="太原市蓝石数据技术有限公司";
//        String mFormat = TingUtils.getTime()+"\n"+" 纬度:"+GpsService.latitude+"  经度:"+GpsService.longitude;
        mPaint.setColor(Color.WHITE);
        mPaint.setAntiAlias(true);
        mPaint.setTextSize(20);
        mPaint.setTypeface(Typeface.DEFAULT_BOLD);
        //水印的位置坐标
        mCanvas.drawText(waterMarker+" | "+waterMarker2, mBitmapWidth / 100, mBitmapHeight - (mPaint.getTextSize() + 5), mPaint);
        String mFormat = new SimpleDateFormat("yyyy年MM月dd日 HH:mm:ss").format(new Date());
        if (!mFormat.startsWith("1970")){//没有网络时,不需显示时间
            mCanvas.drawText(mFormat + " | 蓝石分拣" , mBitmapWidth / 100, mBitmapHeight - 2, mPaint);
        }else{
            mCanvas.drawText( "蓝石分拣", mBitmapWidth / 100, mBitmapHeight - 2, mPaint);
        }
        mCanvas.save();
        mCanvas.restore();
        return mNewBitmap;
    }

    public static  void setWaterMarker(String waterMarkers){
        waterMarker = waterMarkers;
    }
    public static  void setWaterMarker2(String waterMarkers){
        waterMarker2 = waterMarkers;
    }
}
