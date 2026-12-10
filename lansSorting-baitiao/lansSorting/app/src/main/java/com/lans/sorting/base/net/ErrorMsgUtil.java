package com.lans.sorting.base.net;


import com.lans.sorting.utils.LogsFileUtils;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.TimeoutException;

import retrofit2.HttpException;


public class ErrorMsgUtil {
  public static ErrorMsg getErrorMsg(Throwable e) {
    LogsFileUtils.appenText_ori("发生错误:"+e.toString());
    ErrorMsg errorMsg = new ErrorMsg(e.getMessage());
    if (e instanceof java.net.ConnectException ) {
      errorMsg.setMsg("网络连接失败");
    } else if (e instanceof UnknownHostException){
      errorMsg.setMsg("未知Host,请检查配置信息!");
    } else if (e instanceof TimeoutException || e instanceof SocketTimeoutException) {
      errorMsg.setMsg("网络连接超时");
      //服务端json为空字符串时,会触发这里---服务端返回不是json字符串时
    }else if ( e instanceof  javax.net.ssl.SSLPeerUnverifiedException){ //域名的证书没法验证通过;域名证书与ip不匹配
      errorMsg.setMsg("域名证书有问题,请联系开发人员");
    } else if (e instanceof IOException) {
      errorMsg.setMsg("网络连接不稳定:连接断开或者超时:"+e.toString());
    } else if (e instanceof HttpException){
      int code = ((HttpException) e).code();
      if (code == 401){

        errorMsg.setMsg("无权限,请联系管理员");
      }
    }

    return errorMsg;
  }
}
