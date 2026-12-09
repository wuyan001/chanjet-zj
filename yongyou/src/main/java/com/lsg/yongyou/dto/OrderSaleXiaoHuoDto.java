package com.lsg.yongyou.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售出库单
 */
@Data
public class OrderSaleXiaoHuoDto {
    private String refBoName;//来源单据（SalesStockout:销售出库单，SalesOrder：销售订单）
    private String bizDate;//日期
    private String code;//编码
    private Long refVoucherId;//来源单据ID
    private int bizTypeId;//100266：普通销售  100933：直运销售
    private String redBlueFlagEnum;//单据类型(BLUE:销货单，RED:销货退货单)
    private String noteType;//票据类型(NO_INVOICE:不开票，NORMORL_INVOICE:增值税普通发票，SPECIAL_INVOICE:增值税专用发票，RECEIPT:其他票据)
    private String custVendorCode;//客户编码
    private String warehouseCode;//仓库编码
    private String comments;
//    private boolean isNeedRecommendPrice;//是否需要自动取推荐价格，该参数传true时，明细行不传price和amount可根据系统设置的售价策略自动取价

    private List<ItemDto> goodsItem;

    @Data
    public    class ItemDto{
        private String productCode;//商品编码
        private String warehouseCode;//仓库编码
        private String quantity;//主数量
        private String unit;//单位
//        private BigDecimal price = BigDecimal.ZERO;//单价
        private BigDecimal price;//单价
        private String trans2Qty;//辅数量
        private String trans2Uom;//辅单位
        private String inventoryLotNo;//批号

//        private String spec;
//        private String taxPct;
//        private String costPrice;
//        private String costAmount;











        private BigDecimal amount;//金额
        private String productName;//
        private String refBoName;//来源单据（SalesStockout:销售出库单，SalesOrder：销售订单）
        private String refDetailBoName;//来源单据明细（SalesStockoutDetail: 销售出库单明细 SalesOrderDetail：销售订单明细）
        private Long refVoucherId;//来源单据ID
        private Long refVoucherDetailId;//来源单据明细ID
//        private Double discount;//折扣率
//        private Double taxPct;//税率
//        private String transUomName;//计量单位
//        private Double listPrice; //报价
        private boolean isFreeGift;////是否是赠品
        private String issuedQty;//应发数量
    }
}
