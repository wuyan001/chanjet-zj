package com.lsg.yongyou.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售出库单
 */
@Data
public class OrderSaleChukuDto {
    private String bizDate;//日期
    private String code;//编码
    private int bizTypeId;//100266：普通销售  100933：直运销售
    private String redBlueFlagEnum;//单据类型(BLUE:销货单，RED:销货退货单)
    private String refBoName;//来源单据（GoodsIssue:销货单，SalesOrder：销售订单）
    private String noteTypeEnum;//票据类型(NO_INVOICE:不开票，NORMORL_INVOICE:增值税普通发票，SPECIAL_INVOICE:增值税专用发票，RECEIPT:其他票据)
    private String soldToCustCode;//客户编码
    private String warehouseCode;//仓库编码
    private String comments;
    private List<ItemDto> detailList;



    @Data
//    public static   class ItemDto{
    public    class ItemDto{
        private String productCode;//商品编码
        private String warehouseCode;//仓库编码
        private String refBoName;//来源单据（GoodsIssue:销货单，SalesOrder：销售订单）
        private String refDetailBoName;//来源单据明细（GoodsIssueDetail: 销货单明细 SalesOrderDetail：销售订单明细）
        private Long refVoucherId;//来源单据ID
        private Long refVoucherDetailId;//来源单据明细ID
        private Double discount;//折扣率
        private Double taxPct;//税率
        private String transQty;//数量
        private String transUomName;//计量单位
        private Double listPrice; //报价
        private String quantity;//数量(不确定)
        private String unit;//单位(没用)
        private BigDecimal price;//单价
        private boolean isFreeGift;////是否是赠品
        private Double amount;//金额
        private String issuedQty;//应发数量
    }
}
