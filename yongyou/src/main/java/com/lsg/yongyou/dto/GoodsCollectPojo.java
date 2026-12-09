package com.lsg.yongyou.dto;

import com.lsg.yongyou.bean.OrderItemSaleBean;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GoodsCollectPojo {
    private String productName;
    private String warehouseName;
    private String goodsCategory;
    private String productCode;
    private String jp;//简拼
    private long totalCustomer;//总的客户数
    private long totalSortCustomer;//已分拣的客户数
//    private double totalTransQty;//分拣的总数量
//    private double totalSortingQty;//已分拣的数量

    private  String bizDate;//日期
//    private  boolean pigFlag;
    private  boolean lotCtrl;
    private  boolean cutProduct;
    private String unit;//单位
    private String orderCountTitle;//订货量信息
    private String sortCountTitle;//分拣量信息

    private List<OrderItemSaleBean> list_items;//具体的分拣项

}
