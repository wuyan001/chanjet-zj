package com.lsg.yongyou.utils;

import cn.hutool.core.util.StrUtil;
import com.lsg.yongyou.bean.OrderItemSaleBean;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class WeightCheckUtils {

    public static  boolean isWeightUnit(String unit){
        if (StrUtil.isEmptyIfStr(unit)){
            return false;
        }
        String lowerCase = unit.toLowerCase();
        if (lowerCase.contains("g") || lowerCase.contains("克") || lowerCase.contains("斤")){
            return true;
        }else{
            return false;
        }

    }


    public static BigDecimal calTotalTaxMoneyByItems(List<OrderItemSaleBean> list){
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemSaleBean item : list) {
            total = total.add(new BigDecimal(item.getNetAmountWithTax()));
        }
        return  total.setScale(2, RoundingMode.HALF_UP);
    }
}
