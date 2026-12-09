package com.lsg.yongyou.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * BOM 行数据实体类
 * 对应接口返回 data.rows 中的每个元素
 */
@Data
public class HycBomDto {

    /** 主键 ID */
    private Long id;

    /** 单据编码 */
    private String code;

    /** 红蓝单标识（value: BLUE/RED, label: 蓝单/红单） */
    private EnumVO redBlueFlagEnum;

    /** 来源端标识（value: DESKTOP 等） */
    private EnumVO srcWebsiteEnum;

    /** 单据状态（value: EFFECTIVE 等） */
    private EnumVO voucherStatusEnum;

    /** 状态（value: A 等） */
    private EnumVO statusEnum;

    /** 业务类型 */
    private BizTypeVO bizTypeId;

    /** 父件明细列表（detailBoName = ParentBomDetail） */
    private List<VoucherDetail> voucherDetailList;

    /** 子件明细列表（detailBoName = ChildBomDetail） */
    private List<VoucherDetail> voucherDetailList2;

    /** BOM 工序明细列表 */
    private List<Object> bomProcessDetailList;

    // ==================== 内部类 ====================

    /**
     * 通用枚举 VO
     */
    @Data
    public static class EnumVO {

        /** 枚举值 */
        private String value;

        /** 枚举显示名称（部分枚举可能没有该字段） */
        private String label;
    }

    /**
     * 业务类型 VO
     */
    @Data
    public static class BizTypeVO {

        /** 业务类型 ID */
        private Long id;

        /** 业务类型编码 */
        private String code;

        /** 业务类型名称 */
        private String name;
    }

    /**
     * 单据明细（父件/子件通用）
     */
    @Data
    public static class VoucherDetail {

        /** 明细业务对象名称：ParentBomDetail / ChildBomDetail */
        private String detailBoName;

        /** BOM 版本号（父件明细有） */
        private String bomVersionNo;

        /** 仓库信息（子件明细有） */
        private WarehouseVO warehouseId;

        /** 物料条码（子件明细有） */
        private String itemBarcode;

        /** 产品信息 */
        private ProductVO productId;

        /** 单位信息 */
        private UomVO uomId;

        /** 生产数量 */
        private BigDecimal productionQty;



        /** 需求数量（子件明细有） */
        private BigDecimal requiredQty;

        /** 成本单价 */
        private BigDecimal unitCost;

        /** 成本金额 */
        private BigDecimal amount;


    }

    /**
     * 仓库 VO
     */
    @Data
    public static class WarehouseVO {

        /** 仓库 ID */
        private Long id;

        /** 仓库编码 */
        private String code;

        /** 仓库名称 */
        private String name;
    }

    /**
     * 产品 VO
     */
    @Data
    public static class ProductVO {

        /** 产品 ID */
        private Long id;

        /** 产品编码 */
        private String code;

        /** 产品名称 */
        private String name;

        /** 基础单位 */
        private BaseUomVO baseUomId;
    }

    /**
     * 基础单位 VO
     */
    @Data
    public static class BaseUomVO {

        /** 单位 ID */
        private Long id;

        /** 单位名称 */
        private String uomName;
    }

    /**
     * 单位 VO
     */
    @Data
    public static class UomVO {

        /** 单位 ID */
        private Long id;

        /** 单位业务 ID */
        private Long uomId;

        /** 单位名称 */
        private String uomName;
    }
}