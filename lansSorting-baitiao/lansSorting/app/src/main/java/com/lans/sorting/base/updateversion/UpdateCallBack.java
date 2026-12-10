package com.lans.sorting.base.updateversion;

import com.lans.sorting.config.VersionInfo;

/**
 * author: lsg
 * date: On 2019/12/19
 */
public interface UpdateCallBack {
      void needUpdate(VersionInfo info);
      void selectupdate(VersionInfo info);//可选更新
      void onErr(String err);
      void onComplete_down(String absolutePath);
      void onprogress(int progress);
      void noUpdate();
      void startDownload();
}
