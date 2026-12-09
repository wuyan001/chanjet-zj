package com.lsg.yongyou.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.Goods;
import com.lsg.yongyou.service.GoodsService;
import com.lsg.yongyou.mapper.GoodsMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author lsg
* @description 针对表【goods】的数据库操作Service实现
* @createDate 2026-09-02 17:04:28
*/
@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods>
    implements GoodsService{

    @Override
    public List<Goods> listByAppKey(String appKey) {
        List<Goods> list = lambdaQuery().eq(Goods::getAppKey, appKey).list();
        return list;
    }
}




