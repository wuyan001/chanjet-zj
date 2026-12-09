package com.lsg.yongyou.dto.tplus;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 客户价格本
 */
@Data
public class CustomerPriceDto {
    /**
     * 主键 ID
     */
    private Long ID;

    /**
     * 库存条码
     */
    private String InvBarCode;

    /**
     * 加价率
     */
    private Double IncreasePriceRate;

    /**
     * 最低价
     */
    private Double LowestPrice;

    /**
     * 最低价公式
     */
    private String LowestPriceFormula;

    /**
     * 更新时间
     * 格式为 .NET 日期序列化字符串，如：/Date(1790758841160)/
     */
    private String Updated;

    /**
     * 协议价
     */
    private Double AgreementPrice;

    /**
     * 协议价公式
     */
    private String AgreementPriceFormula;

    /**
     * 协议折扣
     */
    private Double AgreementDiscount;

    /**
     * 成交价
     */
    private BigDecimal TransactionPrice;

    /**
     * 成交价公式
     */
    private BigDecimal TransactionPriceFormula;

    /**
     * 数据操作人
     */
    private String DataOperator;

    /**
     * 备注
     */
    private String Remarks;

    /**
     * 赠品字段 0
     */
    private String freeitem0;

    /**
     * 赠品字段 1
     */
    private String freeitem1;

    /**
     * 赠品字段 2
     */
    private String freeitem2;

    /**
     * 赠品字段 3
     */
    private String freeitem3;

    /**
     * 赠品字段 4
     */
    private String freeitem4;

    /**
     * 赠品字段 5
     */
    private String freeitem5;

    /**
     * 赠品字段 6
     */
    private String freeitem6;

    /**
     * 赠品字段 7
     */
    private String freeitem7;

    /**
     * 赠品字段 8
     */
    private String freeitem8;

    /**
     * 赠品字段 9
     */
    private String freeitem9;

    /**
     * 客户信息
     */
    private Customer Customer;

    /**
     * 存货（商品）信息
     */
    private Inventory Inventory;

    /**
     * 计量单位信息
     */
    private Unit Unit;

    /**
     * 客户信息内部类
     */
    @Data
    public static class Customer {

        /**
         * 客户分类（合作伙伴分类）
         */
        private PartnerClass PartnerClass;

        /**
         * 客户 ID
         */
        private Long ID;

        /**
         * 客户编码
         */
        private String Code;

        /**
         * 客户名称
         */
        private String Name;

        /**
         * 客户简称
         */
        private String PartnerAbbName;
    }

    /**
     * 合作伙伴分类内部类
     */
    @Data
    public static class PartnerClass {

        /**
         * 分类 ID
         */
        private Integer ID;

        /**
         * 分类编码
         */
        private String Code;

        /**
         * 分类名称
         */
        private String Name;
    }

    /**
     * 存货（商品）信息内部类
     */
    @Data
    public static class Inventory {

        /**
         * 存货分类
         */
        private InventoryClass InventoryClass;

        /**
         * 存货 ID
         */
        private Long ID;

        /**
         * 存货编码
         */
        private String Code;

        /**
         * 存货名称
         */
        private String Name;

        /**
         * 规格
         */
        private String Specification;

        /**
         * 自定义小数属性 1
         */
        private Object priuserdefdecm1;

        /**
         * 自定义小数属性 2
         */
        private Object priuserdefdecm2;

        /**
         * 自定义小数属性 3
         */
        private Object priuserdefdecm3;

        /**
         * 自定义小数属性 4
         */
        private Object priuserdefdecm4;

        /**
         * 自定义小数属性 5
         */
        private Object priuserdefdecm5;

        /**
         * 自定义文本属性 1
         */
        private Object priuserdefnvc1;

        /**
         * 自定义文本属性 2
         */
        private Object priuserdefnvc2;

        /**
         * 自定义文本属性 3
         */
        private Object priuserdefnvc3;

        /**
         * 自定义文本属性 4
         */
        private Object priuserdefnvc4;

        /**
         * 自定义文本属性 5
         */
        private Object priuserdefnvc5;
    }

    /**
     * 存货分类内部类
     */
    @Data
    public static class InventoryClass {

        /**
         * 分类 ID
         */
        private Integer ID;

        /**
         * 分类编码
         */
        private String Code;

        /**
         * 分类名称
         */
        private String Name;
    }

    /**
     * 计量单位内部类
     */
    @Data
    public static class Unit {

        /**
         * 单位 ID
         */
        private Integer ID;

        /**
         * 单位编码
         */
        private String Code;

        /**
         * 单位名称
         */
        private String Name;
    }
}
