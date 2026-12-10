package com.lans.sorting.config;

import java.util.ArrayList;
import java.util.List;

/**
 * author: lsg
 * date: On 2019/12/19
 */
public class VersionInfo {
    private int version;
    private String desc;
    private boolean force; //是否强制更新
    private String updatetime;
    private List<String> appKeys = new ArrayList<>();//需要升级的别名

    public List<String> getAppKeys() {
        return appKeys;
    }

    public void setAppKeys(List<String> appKeys) {
        this.appKeys = appKeys;
    }

    public boolean isForce() {
        return force;
    }

    public void setForce(boolean force) {
        this.force = force;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getUpdatetime() {
        return updatetime;
    }

    public void setUpdatetime(String updatetime) {
        this.updatetime = updatetime;
    }

    @Override
    public String toString() {
        return "VersionInfo{" +
                "version=" + version +
                ", desc='" + desc + '\'' +
                ", updatetime='" + updatetime + '\'' +
                '}';
    }
}
