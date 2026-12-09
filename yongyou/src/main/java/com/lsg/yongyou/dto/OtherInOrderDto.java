package com.lsg.yongyou.dto;


import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class OtherInOrderDto {

    /**
     * 单据日期
     */
    private String bizDate;

    /**
     * 单据编号
     */
    private String code;

    /**
     * 项目编码
     */
    private String projectCode;

    /**
     * 合同编码
     */
    private String contractNo;

    /**
     * 业务类型ID 100203
     */
    private String bizTypeId;

    /**
     * 红蓝标志，值为RED或者BLUE
     */
    private String redBlueFlagEnum;

    /**
     * 仓库编码
     */
    private String warehouseCode;

    /**
     * 部门编码
     */
    private String departmentCode;

    /**
     * 业务员编码
     */
    private String bizEmployeeCode;

    /**
     * 备注
     */
    private String comments;

    /**
     * 自定义项
     */
    private List<CustomizedField> customizedField;

    /**
     * 明细列表
     */
    private List<Detail> detailList = new ArrayList<>();

    @Data
    public static class CustomizedField {

        /**
         * 自定义项名称
         */
        private String name;

        /**
         * 自定义项值
         */
        private String value;
    }

    @Data
    public static class Detail {

        /**
         * 商品编码
         */
        private String productCode;

        /**
         * 仓库编码
         */
        private String warehouseCode;

        /**
         * 属性
         */
        private List<ProductSpec> productSpecId;

        /**
         * 属性组合编码
         */
        private String productSpecNo;

        /**
         * 商品条码
         */
        private String itemBarcode;

        /**
         * 采购单位
         */
        private String transUomName;

        /**
         * 批号
         */
        private String inventoryLotNo;

        /**
         * 生产日期
         */
        private Long inventoryLotCreationDate;

        /**
         * 失效日期
         */
        private String inventoryLotExpirationDate;

        /**
         * 数量
         */
        private BigDecimal transQty;

        /**
         * 单位2
         */
        private String trans2UomName;

        /**
         * 数量2
         */
        private String trans2Qty;

        /**
         * 包装数量
         */
        private String hierarchyPkgQtysText;

        /**
         * 单价
         */
        private BigDecimal costPrice;

        /**
         * 金额
         */
        private BigDecimal costAmount;

        /**
         * 项目编码
         */
        private String projectCode;

        /**
         * 合同编码
         */
        private String contractNo;

        /**
         * 备注
         */
        private String comments;

        /**
         * 货位明细信息
         */
        private List<WareLocationDetail> wareLocationDetailList;
    }

    @Data
    public static class ProductSpec {

        /**
         * 属性名称（属性档案中存在）
         */
        private String name;

        /**
         * 属性值（属性档案中存在）
         */
        private String value;
    }

    @Data
    public static class WareLocationDetail {

        /**
         * 货位编码
         */
        private String wareLocationCode;

        /**
         * 数量1
         */
        private String transQty;

        /**
         * 数量2
         */
        private String trans2Qty;
    }
}
