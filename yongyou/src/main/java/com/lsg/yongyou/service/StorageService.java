package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.StorageBean;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author lsg
* @description 针对表【storage】的数据库操作Service
* @createDate 2026-08-10 18:10:39
*/
public interface StorageService extends IService<StorageBean> {


    public List<StorageBean> listAvailableStorageByProductCode(String appKey, String productCode,boolean cutProduct);
    public List<StorageBean> listAvailableStorage(String appKey);
}
