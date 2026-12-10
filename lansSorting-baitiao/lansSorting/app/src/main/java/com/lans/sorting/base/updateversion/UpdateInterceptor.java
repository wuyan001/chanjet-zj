package com.lans.sorting.base.updateversion;



import com.lans.sorting.base.net.BLog;

import java.io.IOException;
import java.nio.charset.Charset;

import okhttp3.Headers;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSource;


public class UpdateInterceptor implements Interceptor {

  private static final Charset UTF8 = Charset.forName("UTF-8");
  private boolean enableDebug;
  private String TAG = "http";

  public UpdateInterceptor(boolean enableDebug) {
    this.enableDebug = enableDebug;
  }

  public Request addHeader(Request.Builder builder) {
      builder.addHeader("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
    Request request = builder.build();

    return  request;
  }

  @Override
  public Response intercept(Chain chain) throws IOException {
    Request request_old = chain.request();

    Request request = addHeader(request_old.newBuilder());



    // Response response = chain.proceed(request);
    Response response = chain.proceed(request);
    BLog.i("\n -------------------- scm http log start --------------------");

    if (enableDebug) {
      Headers headers = request.headers();
      int headerSize = headers.size();
      BLog.i(TAG,"-----请求头-----");
      for (int i = 0; i < headerSize; i++) {
        BLog.i(TAG,headers.name(i) + ":" + headers.value(i));
      }

      BLog.i(TAG, "-----请求参数-----");
      BLog.i(TAG, "url: \n" + request.url());

      Charset charset = UTF8;
//
//      RequestBody requestBody = request.body();
//
//      if (requestBody != null) {
//        MediaType contentType = requestBody.contentType();
//        BLog.i(TAG, "Content-Type: \n" + contentType);
//
//        if (requestBody instanceof FormBody) {
//          FormBody formBody = (FormBody) requestBody;
//          int size = formBody.size();
//          for (int i = 0; i < size; i++) {
//            BLog.i(TAG,
//                   "FormBody: " + formBody.encodedName(i) + "=" + formBody.encodedValue(i) + "\n");
//          }
//        }
//
//        //打印请求体中的参数
//        Buffer buffer = new Buffer();
//        requestBody.writeTo(buffer);
//        if (contentType != null) {
//          charset = contentType.charset(UTF8); //由UTF-8转换成GBK了
//        }
//        BLog.i(TAG, buffer.readString(charset));
//      }

      // 响应体部分============================================
      BLog.i(TAG, "-----响应参数-----");
      BLog.i(TAG, "responseCode: \n" + response.code() + " " + response.message());

      ResponseBody responseBody = response.body();
      BufferedSource source = responseBody.source();
      source.request(Long.MAX_VALUE);
      Buffer responseBuffer = source.buffer();

      BLog.i(TAG,
              responseBuffer.clone()
                      .readString(charset));
      BLog.i("-------------------- scm http log end --------------------");

    }

    return response;
  }


}
