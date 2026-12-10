package com.lsg.yongyou.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 规范手工创建销售订单请求契约（Web 端与 Android 端共用）
 */
@Data
public class CreateSaleOrderRequest {
    /** 客户端幂等请求ID（建议 UUID；同 appKey 下重复提交返回已有订单） */
    private String clientRequestId;
    /** 来源渠道：WEB / ANDROID（默认 WEB） */
    private String sourceChannel;
    /** 单据日期 yyyy-MM-dd（必填） */
    private String bizDate;
    /** 预计交货日期 yyyy-MM-dd（选填，默认同 bizDate） */
    private String expectedDeliveryDate;
    /** 客户编码（必填） */
    private String soldToCustCode;
    /** 客户名称（选填，后端以 customer_org 为准补齐） */
    private String soldToCustName;
    /** 表头默认仓库编码（选填；明细行未传仓库时回退使用） */
    private String warehouseCode;
    /** 表头默认仓库名称 */
    private String warehouseName;
    /** 票据类型：NO_INVOICE / NORMORL_INVOICE / SPECIAL_INVOICE / RECEIPT（默认 NO_INVOICE） */
    private String expenseNoteTypeEnum;
    /** 表头备注 */
    private String comments;
    /** 明细行（必填且至少 1 行） */
    private List<ItemRequest> items;

    @Data
    public static class ItemRequest {
        /** 货品编码（必填） */
        private String productCode;
        /** 仓库编码（选填，空则取表头仓库或货品默认仓库；最终不能为空） */
        private String warehouseCode;
        /** 仓库名称 */
        private String warehouseName;
        /** 销售计量单位名称（单计量默认主单位，多计量可为主/辅单位） */
        private String transUomName;
        /** 订货数量（必填，> 0） */
        private BigDecimal transQty;
        /** 辅计量单位名称（浮动换算可选） */
        private String trans2UomName;
        /** 辅订货数量（浮动换算可选） */
        private BigDecimal trans2Qty;
        /** 销售单价（选填；为空时由服务端依据换算比/价格配置计算；赠品强制为 0） */
        private BigDecimal price;
        /** 是否赠品：0 否 / 1 是 */
        private Integer isFreeGift;
        /** 行备注 */
        private String comments;
    }
}
