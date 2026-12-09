package com.lsg.yongyou.utils;

import com.lsg.yongyou.bean.OrderItemSaleBean;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class CalUtils {

    public static String getTotalCount(List<OrderItemSaleBean> list){
        BigDecimal bigDecimal_total = new BigDecimal("0");
        for (OrderItemSaleBean item : list) {
             bigDecimal_total = bigDecimal_total.add(item.getTransQty());
        }
        return bigDecimal_total.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }


}
