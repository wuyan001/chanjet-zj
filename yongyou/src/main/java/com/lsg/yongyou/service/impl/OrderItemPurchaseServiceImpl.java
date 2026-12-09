package com.lsg.yongyou.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.OrderItemPurchase;
import com.lsg.yongyou.service.OrderItemPurchaseService;
import com.lsg.yongyou.mapper.OrderItemPurchaseMapper;
import com.lsg.yongyou.utils.WeightCheckUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
* @author lsg
* @description 针对表【order_item_purchase】的数据库操作Service实现
* @createDate 2026-11-10 15:51:16
*/
@Service
public class OrderItemPurchaseServiceImpl extends ServiceImpl<OrderItemPurchaseMapper, OrderItemPurchase>
    implements OrderItemPurchaseService{

    @Override
    public void handlerWeightPrice(OrderItemPurchase item, boolean openDoubleUnit) {
        BigDecimal price = item.getNetPriceWithTax();
        //设置价格org
        item.setPrice(price);

        if (openDoubleUnit){ //开启了双单位
            //判断是否是称重的----两个单位一起判断
            if (WeightCheckUtils.isWeightUnit(item.getTransUomName())) {
                item.setWeigh(true);
                //主单位是称重--辅单位不为空---并且是不称重---那么就是双单位
                if (!StrUtil.isEmptyIfStr(item.getTrans2UomName()) && !WeightCheckUtils.isWeightUnit(item.getTrans2UomName())){
                    item.setHasDoubleUnit(true);
                    //需要计算比例
                    if (item.getTrans2Qty() != null){
                        BigDecimal ratio =   item.getTrans2Qty().divide(item.getTransQty(), RoundingMode.HALF_UP);
                        //ratio不可为0---后续计算价格--会用到ratio--作为除数
                        if(ratio.compareTo(BigDecimal.ZERO) == 0){
                            ratio = BigDecimal.ONE;
                        }
                        item.setRatio(ratio);
                    }else{
                        item.setTrans2Qty(BigDecimal.ZERO);
                    }
                    //判断是浮动换算还是固定换算
//                    if (StrUtil.isEmptyIfStr(item.getHierarchyPkgQtysText()) || item.getHierarchyPkgQtysText().contains("/")){
//                        item.setFloatRate(true);
//                    }else{
//                        item.setFloatRate(false);
//                    }
                }
            } else {
                if (!StrUtil.isEmptyIfStr(item.getTrans2UomName())){
                    boolean isWeight =   WeightCheckUtils.isWeightUnit(item.getTrans2UomName());
                    if (isWeight){
                        item.setWeigh(true);
                        item.setHasDoubleUnit(true); //双单位----主单位不
                        if (item.getTrans2Qty() != null){
                            BigDecimal ratio =   item.getTrans2Qty().divide(item.getTransQty(), RoundingMode.HALF_UP);
                            if(ratio.compareTo(BigDecimal.ZERO) == 0){
                                ratio = BigDecimal.ONE;
                            }
                            item.setRatio(ratio);
                        }else{
                            item.setTrans2Qty(BigDecimal.ZERO);
                        }
                        //判断是浮动换算还是固定换算
//                        if (StrUtil.isEmptyIfStr(item.getHierarchyPkgQtysText()) || item.getHierarchyPkgQtysText().contains("/")){
//                            item.setFloatRate(true);
//                        }else{
//                            item.setFloatRate(false);
//                        }
                    }else{
                        item.setWeigh(false);
                    }
                }else{
                    item.setWeigh(false);

                }
            }
        }else{ //不开启双单位--即使有双单位--也不使用--只校验销售单位即可
            item.setWeigh(WeightCheckUtils.isWeightUnit(item.getTransUomName()));

        }
    }
}




