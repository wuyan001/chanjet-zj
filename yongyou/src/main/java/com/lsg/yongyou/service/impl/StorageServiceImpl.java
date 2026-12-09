package com.lsg.yongyou.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.ItemBomBean;
import com.lsg.yongyou.bean.StorageBean;
import com.lsg.yongyou.mapper.ItemBomMapper;
import com.lsg.yongyou.service.StorageService;
import com.lsg.yongyou.mapper.StorageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
* @author lsg
* @description 针对表【storage】的数据库操作Service实现
* @createDate 2026-08-10 18:10:39
*/
@Service
public class StorageServiceImpl extends ServiceImpl<StorageMapper, StorageBean>
    implements StorageService{

  @Autowired
    ItemBomMapper itemBomMapper;





    @Override
    public List<StorageBean> listAvailableStorageByProductCode(String appKey, String productCode,boolean cutProduct) {

        List<String> list_goods_code = new ArrayList<>();
        list_goods_code.add(productCode);

        if (cutProduct){ //是分割品
            //1.物料清单中---将有此的都列出来
            List<ItemBomBean> list_cut = itemBomMapper.listCutProduct(productCode);
            //2.获取拥有pid的项目
            List<Long> list_pids = list_cut.stream().map(ItemBomBean::getPid).filter(Objects::nonNull).distinct().toList();
            //3.查找pid对应的项目
            List<ItemBomBean> list_parent =   itemBomMapper.listByIds(list_pids);
            //4.查出pid来---转换成对应的code
            List<String> list_parent_goods_code = list_parent.stream().map(ItemBomBean::getGoodsCode).distinct().toList();

            //5.将可以用到的母件---添加进去
            list_goods_code.addAll(list_parent_goods_code);


        }
        //6.去重---得到所有可用的库存----自身----母件的-----
        List<String> list_goods_code_result = list_goods_code.stream().distinct().toList();


        //进行查询--需要剩余量大于0的
        //需要主计量/辅计量--都大于0的
        List<StorageBean> list = lambdaQuery()
//                .gt(StorageBean::getRemainAuxOnHandQty, 0.2) //数量大于0--数量大于0.2吧
                .gt(StorageBean::getRemainBaseOnHandQty, 10) //主计量 需要大于10kg的才算------
//                .eq(StorageBean::getProductCode,productCode)
                .in(StorageBean::getProductCode,list_goods_code_result)
                .eq(StorageBean::getAppKey, appKey)
                .orderByAsc(StorageBean::getLotNo)
                .list();
        return list;
    }

    @Override
    public List<StorageBean> listAvailableStorage(String appKey) {
        List<StorageBean> list = lambdaQuery()
//                .gt(StorageBean::getRemainAuxOnHandQty, 0.2) //数量大于0--数量大于0.2吧
                .gt(StorageBean::getRemainBaseOnHandQty, 10) //主计量 需要大于10kg的才算------
                .eq(StorageBean::getAppKey, appKey)
                .orderByAsc(StorageBean::getLotNo)
                .list();
        return list;
    }
}




