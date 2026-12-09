package com.lsg.yongyou.dto.tplus;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TPlusGoodsDto {

    /** 货品id */
    private Long ID;
    /** 货品编码 */
    private String Code;

    /** 货品名称 */
    private String Name;
    private boolean IsWeigh;

    /** 规格 */
    private String Specification;

    /** 存货分类 */
    private InventoryClassInfo InventoryClass;

    /** 单位 */
    private UnitInfo Unit;

    /** 仓库 */
    private WarehouseInfo Warehouse;

    /** 零售价 */
    private BigDecimal RetailPriceNew;

    /** 税率 */
    private TaxRateInfo taxrate;
    /**时间戳---分页请求时候使用*/
    private String ts;

    @Data
    public static class InventoryClassInfo {
        /** 分类名称 */
        private String Name;
    }

    @Data
    public static class UnitInfo {
        /** 单位编码 */
        private String Code;

        /** 单位名称 */
        private String Name;
    }

    @Data
    public static class WarehouseInfo {
        /** 仓库编码 */
        private String Code;

        /** 仓库名称 */
        private String Name;
    }

    @Data
    public static class TaxRateInfo {
        /** 税率名称 */
        private String name;
    }
}
