package com.lsg.yongyou.bean;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemSaleDto {
    private  String code;
    private  String bizDate;
    private  String soldToCustName;
    private  String soldToCustCode;
    private  String expectedDeliveryDate;
    private  String settleCustomerCode;
    private  String warehouseCode;
    private  String productName;
    private  String productSpecNo;
    private  String productCode;
    private BigDecimal price;
    private  String productBaseUomName;
    private  BigDecimal transQty;
    private  String transUomName;
    private  BigDecimal trans2Qty;
    private  String trans2UomName;
    private  BigDecimal netPriceWithTax;
//    private  BigDecimal netAmountWithTax = BigDecimal.ZERO;
    private  String netAmountWithTax ;
    private  String vAvailSalesBaseQty;
    private  String comments;
    private  String discount;
    private  String listPrice;
    private  Integer isFreeGift;
}
