package com.lans.sorting.base.updateversion;


/**
 * author: lsg
 * date: On 2019/12/19
 */
public class UpdateNetUtils {
    private static  UpdateNetUtils instance;
    private final NetPresenter mPresenter;


    public static  UpdateNetUtils getInstance(UpdateCallBack callBack){
           if (instance == null){
               instance = new UpdateNetUtils(callBack);
           }
           return  instance;
      }

    private UpdateNetUtils(UpdateCallBack callBack) {
        mPresenter = new NetPresenter(new UpdateInteractor(),callBack);
        mPresenter.init();
    }

    public void checkVersion(){
        mPresenter.checkVersion();
    }

    public void downloadApk() {
        mPresenter.downloadApk();
    }
}
