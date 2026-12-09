package com.lsg.yongyou.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OrderAssemblyDTO {
    /** 单据日期 */
    private String bizDate;

    /** 单据编号：手工编码时填好业财的 code，自动编码时填 external_code */
    private String code;

    /** 业务类型：组装 100251，拆卸 100252 */
    private String bizTypeId;

    /** 项目编码 */
    private String projectCode;

    /** 合同编码 */
    private String contractNo;

    /** 红蓝标志：RED 或 BLUE */
    private String redBlueFlagEnum;

    /** 子件仓库编码 */
    private String warehouseCode;

    /** 父件仓库编码 */
    private String fahterWarehouseCode;

    /** 部门编码 */
    private String departmentCode;

    /** 业务员编码 */
    private String bizEmployeeCode;

    /** 备注 */
    private String comments;


    /** 父件列表 */
    private List<ParentProduct> parentProductList = new ArrayList<>();

    /** 子件列表 */
    private List<ChildProduct> childProductList = new ArrayList<>();




    /**
     * 父件
     */
    @Data
    public static class ParentProduct {

        /** 商品编码 */
        private String productCode;

        /** 调出仓库编码 */
        private String warehouseCode;

        /** 属性组合编码 */
        private String productSpecNo;

        /** 商品条码 */
        private String itemBarcode;

        /** 采购单位 */
        private String transUomName;

        /** 批号 */
        private String inventoryLotNo;

        /** 生产日期 */
        private Long inventoryLotCreationDate;

        /** 失效日期 */
        private String inventoryLotExpirationDate;

        /** 数量 */
        private String transQty;

        /** 单位2 */
        private String trans2UomName;

        /** 数量2 */
        private String trans2Qty;

        /** 包装数量 */
        private String hierarchyPkgQtysText;

        /** 调出成本 */
        private String costPrice;

        /** 调出金额 */
        private String costAmount;

        /** 父id，随机值，需与 childProductList 中的 fatherId 一致 */
        private String fatherId;

        /** 项目编码 */
        private String projectCode;

        /** 合同编码 */
        private String contractNo;

        /** 货位明细信息 */
        private List<WareLocationDetail> wareLocationDetailList;
    }
    /**
     * 子件
     */
    @Data
    public static class ChildProduct {

        /** 商品编码 */
        private String productCode;

        /** 仓库编码 */
        private String warehouseCode;

        /** 单位 */
        private String transUomName;

        /** 数量 */
        private String transQty;

        /** 单位2 */
        private String trans2UomName;

        /** 数量2 */
        private String trans2Qty;

        /** 包装数量 */
        private String hierarchyPkgQtysText;

        /** 成本 */
        private String costPrice;

        /** 金额 */
        private String costAmount;

        /** 父id，需与 parentProductList 中的 fatherId 一致 */
        private String fatherId;

        /** 项目编码 */
        private String projectCode;

        /** 合同编码 */
        private String contractNo;

        /** 货位明细信息 */
        private List<WareLocationDetail> wareLocationDetailList;
    }

    /**
     * 货位明细
     */
    @Data
    public class WareLocationDetail {

        /** 货位编码 */
        private String wareLocationCode;

        /** 数量1 */
        private String transQty;

        /** 数量2 */
        private String trans2Qty;
    }
}
