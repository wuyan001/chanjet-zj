package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.Goods;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author lsg
* @description 针对表【goods】的数据库操作Service
* @createDate 2026-09-02 17:04:28
*/
public interface GoodsService extends IService<Goods> {

    List<Goods> listByAppKey(String appKey);
}
