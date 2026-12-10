package com.lsg.yongyou.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 好业财新增销售订单请求 DTO
 * POST /accounting/openapi/cc/salesorder/add/{bookid}
 */
@Data
public class HycSaleOrderAddDto {
    private String manualFlag;
    /** 单据日期 (必填) */
    private String bizDate;
    /** 单据编号 (必填; 手工编码进code, 自动编码进external_code) */
    private String code;
    /** 业务类型 (100001:普通销售 100002:直运销售) */
    private Integer bizTypeId;
    /** 是否自动取推荐价格 */
    private Boolean isNeedRecommendPrice;
    /** 外部单据ID */
    private String externalVoucherId;
    /** 单据类型 (必填; BLUE:销货单, RED:销货退货单) */
    private String redBlueFlagEnum;
    /** 客户编码 (必填) */
    private String custVendorCode;
    /** 仓库编码 */
    private String warehouseCode;
    /** 预计交货日期 */
    private String expectedDeliveryDate;
    /** 票据类型 (NO_INVOICE / NORMORL_INVOICE / SPECIAL_INVOICE / RECEIPT) */
    private String noteTypeEnum;
    /** 备注 */
    private String comments;
    /** ISV来源名称 */
    private String dataSource;
    /** 商品明细列表 (必填) */
    private List<ItemDto> goodsItem;

    @Data
    public static class ItemDto {
        /** 商品编码 (必填) */
        private String productCode;
        /** 商品名称 */
        private String productName;
        /** 规格 */
        private String spec;
        /** 仓库编码 (必填) */
        private String warehouseCode;
        /** 外部系统行ID */
        private String externalCode;
        /** 外部单据明细ID */
        private String externalVoucherDetailId;
        /** 是否赠品 ("0" / "1") */
        private String isFreeGift;
        /** 税率 */
        private BigDecimal taxPct;
        /** 数量 (必填) */
        private BigDecimal quantity;
        /** 计量单位名称 (必填) */
        private String unit;
        /** 单价 (必填) */
        private String price;
        /** 金额 (必填) */
        private BigDecimal amount;
        /** 数量2 (浮动换算双单位使用) */
        private String trans2Qty;
        /** 计量单位2名称 (浮动换算双单位使用) */
        private String trans2Uom;
        /** 明细备注 */
        private String comments;
    }
}
