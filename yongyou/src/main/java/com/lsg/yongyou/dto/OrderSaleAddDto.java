package com.lsg.yongyou.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售订单新增(好业财)
 * 接口文档: /accounting/openapi/cc/salesorder/add/{bookid}
 */
@Data
public class OrderSaleAddDto {
    //按单价：PRICE_WITHOUT_TAX(无税) PRICE_WITH_TAX(含税)
    //按金额：AMOUNT_WITHOUT_TAX AMOUNT_WITH_TAX  按折扣率：DISCOUNT_PCT  按折扣额：DISCOUNT
    //按税额：TAX  按税率：TAX_PCT  按报价：LIST_PRICE
    private String manualFlag;
    private String bizDate;//单据日期
    private String code;//单据编号
    private Integer bizTypeId;//业务类型(100001:普通销售 100002:直运销售)
    private String redBlueFlagEnum;//单据类型(BLUE:蓝字 RED:红字)
    private String custVendorCode;//客户编码
    private String warehouseCode;//仓库编码
    private String expectedDeliveryDate;//预计交货日期
    private String noteTypeEnum;//票据类型(NO_INVOICE:不开票 NORMORL_INVOICE:增值税普通发票 SPECIAL_INVOICE:增值税专用发票 RECEIPT:其他票据)
    private String comments;//备注
    private String externalVoucherId;//外部单据ID
    private String dataSource;//ISV名称

    private List<ItemDto> goodsItem;//商品列表

    @Data
    public static class ItemDto {
        private String productCode;//商品编码
        private String productName;//商品名称
        private String spec;//规格
        private String warehouseCode;//仓库编码
        private BigDecimal quantity;//数量
        private String unit;//计量单位
        private BigDecimal price;//单价
        private BigDecimal amount;//金额
        private Double taxPct;//税率
        private Integer isFreeGift;//是否赠品
        private String trans2Qty;//数量2
        private String trans2Uom;//计量单位2名称
        private String inventoryLotNo;//批号
        private String comments;//备注
        private String externalVoucherId;//外部单据ID
        private String externalVoucherDetailId;//外部单据明细ID
    }
}
