package com.lans.sorting.utils;

import android.util.Base64;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ZipBase64Utils {

    /**
     * 将传入的字符串进行压缩，然后将压缩后的字符串以base64进行编码，然后返回。
     * 之所以压缩后字符串要进行base64编码，因为压缩后得到的是byte数组数据，
     * 如果直接转成字符串，容量是会增加的，为了避免容量的增加所以使用base64编码后 再转成字符串，这样容量是不增加的。
     *
     * @return base64编码后zip压缩后的字符串
     */
    public static final String toBase64ZipString(String str) {
        if (str == null) return  null;
        String compressed;
        ByteArrayOutputStream out = null;
        ZipOutputStream zout = null;

        try {
            out = new ByteArrayOutputStream();
            zout = new ZipOutputStream(out);
            zout.putNextEntry(new ZipEntry("0"));
            zout.write(str.getBytes());
            zout.closeEntry();
            compressed =  Base64.encodeToString(out.toByteArray(), Base64.DEFAULT);
        } catch (Exception e) {
            compressed = null;
        } finally {
            if (zout != null) {
                try {
                    zout.close();
                } catch (IOException e) {
                }
            }
        }
        if (out != null) {
            try {
                out.close();
            } catch (IOException e) {
            }
        }
        return compressed;
    }

    /**
     * 得到以base64编码进行压缩的字符串，将其解压，然后返回。 注意，传入的字符串必须是以base64进行编码的压缩字符串。
     *
     * @param compressed base64编码后zip压缩的字符串
     * @return 原始字符串
     */
    public static final String getBase64UnzipString(String compressed) {
        if (compressed == null)
            return null;
        ByteArrayOutputStream out = null;
        ByteArrayInputStream in = null;
        ZipInputStream zin = null;
        String decompressed;
        try {
            out = new ByteArrayOutputStream();
            byte[] decode = Base64.decode(compressed,Base64.DEFAULT);
            in = new ByteArrayInputStream(decode);
            zin = new ZipInputStream(in);
            ZipEntry entry = zin.getNextEntry(); //不可省略--从zin中读取数据
            byte[] buffer = new byte[1024];
            int offset = -1;
            while ((offset = zin.read(buffer)) != -1) {
                out.write(buffer, 0, offset);
            }
            decompressed = out.toString();
        } catch (IOException e) {
            decompressed = null;
        } finally {
            if (zin != null) {
                try {
                    zin.close();
                } catch (IOException e) {
                }
            }
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                }
            }
        }

        return decompressed;
    }


}
