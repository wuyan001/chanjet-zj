package com.lans.sorting.base.updateversion;

import com.lans.sorting.config.VersionInfo;

import io.reactivex.Observable;
import okhttp3.ResponseBody;
import retrofit2.http.GET;
import retrofit2.http.Streaming;

/**
 * author: lsg
 * date: On 2019/12/19
 */
public interface UpdateService {

    @GET("download/lanssort_apk_pig_info.json")
    Observable<VersionInfo> checkVersionInfo();
    @Streaming
    @GET("download/lanssort_pig.apk")
    Observable<ResponseBody> downloadApk();
}
