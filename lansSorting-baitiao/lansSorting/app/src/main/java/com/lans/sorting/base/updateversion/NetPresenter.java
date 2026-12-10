package com.lans.sorting.base.updateversion;


import static com.lans.sorting.config.CommonKt.KEY_USERBEAN;

import android.annotation.SuppressLint;
import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.lans.sorting.MainApp;
import com.lans.sorting.bean.UserBean;
import com.lans.sorting.config.VersionInfo;
import com.lans.sorting.utils.PrefUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * author: lsg
 * date: On 2019/12/19
 */
public class NetPresenter {
    private final UpdateInteractor interactor;
    private final UpdateCallBack callback;
    /**
     * 版本更新的地址
     */
//    String baseUrl = "http://101.42.34.110:80/";
    String baseUrl = "http://www.lansdata.site:80/";
//    String baseUrl = "http://192.168.0.108:8080/";
    private Retrofit mRetrofit;
    private UpdateService mService;
    private Disposable disposable;

    public NetPresenter(UpdateInteractor updateInteractor, UpdateCallBack callBack) {
        this.interactor = updateInteractor;
        this.callback = callBack;
    }

    public void init() {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .readTimeout(30, TimeUnit.MINUTES)
                .writeTimeout(8,TimeUnit.MINUTES)
                .connectTimeout(30,TimeUnit.MINUTES)
//                .addInterceptor(new UpdateInterceptor(true)) //要看更新内容,可打开此处
                .build();


        mRetrofit = new Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .client(okHttpClient)

                .baseUrl(baseUrl)
                .build();
        mService = mRetrofit.create(UpdateService.class);
    }

    public void checkVersion(){
        mService.checkVersionInfo()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<VersionInfo>() {
                    @Override
                    public void onSubscribe(Disposable d) {
                    }

                    @Override
                    public void onNext(VersionInfo versionInfo) {
                        int versionCode = interactor.getVersionCode();
                        var json_user = PrefUtils.getInstance().getString(KEY_USERBEAN, "{}");
                        var userBean = JSON.parseObject(json_user, UserBean.class);
                        //要升级是统一升级--不区分哪一家
                        String appKey = userBean.getAppKey();
                       if (appKey != null && !appKey.isEmpty() && versionInfo.getAppKeys().contains(appKey)){
                           if (versionCode != versionInfo.getVersion()){ //版本不一致,可选更新
                               if (versionInfo.isForce()){//强制更新
                                   callback.needUpdate(versionInfo);
                               }else{
                                   callback.selectupdate(versionInfo);
                               }
                           }else{//版本一致或者需要更新的列表中没有当前企业----不需要更新
                               callback.noUpdate();
                           }
                       }
                    }

                    @Override
                    public void onError(Throwable e) {

                        Log.i("abc","error:::"+e.toString());
//                        for(StackTraceElement  stackTraceElement :  e.getStackTrace()){
//                            Log.i("abc",stackTraceElement.getClassName());
//                            Log.i("abc",stackTraceElement.getMethodName());
//                            Log.i("abc",stackTraceElement.getLineNumber()+"");
//                        }
                        callback.onErr(e.toString());
                    }

                    @Override
                    public void onComplete() {
                    }
                });


    }


    public void downloadApk() {
        String path = MainApp.context.getExternalCacheDir()+"/";
        final File file  = new File(path,"lans_plug.apk");
        if (file.exists()){
            file.delete();
        }
//        mService.downloadApk()
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(new Observer<ResponseBody>() {
//                    @Override
//                    public void onSubscribe(Disposable d) {
//                    }
//
//                    @Override
//                    public void onNext(ResponseBody responseBody) {
//                        try {
//
//                            Log.i("lsg", "name::;"+Thread.currentThread().getName());
//                            long total = responseBody.contentLength();
//                            InputStream inputStream = responseBody.byteStream();
//                            FileOutputStream outputStream = new FileOutputStream(file);
//                            Log.i("lsg", "total:::"+total);
//                            int len = 0;
//                            byte[] bytes = new byte[4096];
//                            while ((len=inputStream.read(bytes)) != -1){
//                                Log.i("lsg", "len:::"+len);
//                                outputStream.write(bytes,0,len);
//                                long curr_length = file.length();
//                                int progress = (int) (curr_length * 100 /total);
////                                if (progress != 0){
////                                    callback.startDownload();
////                                }
//                                Log.i("lsg", "progress:::"+progress);
//                                callback.onprogress(progress);
//                            }
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            Log.i("lsg", "errrrr::"+e.toString());
//                            callback.onErr(e.toString());
//                        }
//                    }
//
//                    @Override
//                    public void onError(Throwable e) {
//                        callback.onErr(e.toString());
//                    }
//
//                    @Override
//                    public void onComplete() {
//                        callback.onComplete_down(file.getAbsolutePath());
//                    }
//                });


        mService.downloadApk()
                .subscribeOn(Schedulers.io())
                .observeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {
                    }

                    @SuppressLint("CheckResult")
                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            long total = responseBody.contentLength();
                            InputStream inputStream = responseBody.byteStream();
                            FileOutputStream outputStream = new FileOutputStream(file);
                            int len = 0;
                            byte[] bytes = new byte[4096];
                            while ((len=inputStream.read(bytes)) != -1){
                                outputStream.write(bytes,0,len);
                                long curr_length = file.length();
                                int progress = (int) (curr_length * 100 /total);
                                if (progress != 0){
                                    // 将onprogress方法切换到主线程中执行
//                                    Disposable disposable =
                                    Observable.just(progress)
                                            .observeOn(AndroidSchedulers.mainThread())
                                            .subscribe(progress1 -> {
                                                callback.startDownload();
                                                callback.onprogress(progress1);
                                            });
                                }
                            }
                            callback.onComplete_down(file.getAbsolutePath());
                        } catch (Exception e) {
                            callback.onErr(e.toString());
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        callback.onErr(e.toString());
                    }

                    @Override
                    public void onComplete() {
                    }
                });

    }
}

