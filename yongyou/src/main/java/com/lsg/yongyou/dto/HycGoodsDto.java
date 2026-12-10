package com.lsg.yongyou.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
@Data
public class HycGoodsDto {
    /** 产品ID（主键） */
    private Long id;

    /** 版本号（乐观锁） */
    private Integer versionNo;

    /** 产品编码/货号 */
    private String code;

    /** 产品名称 */
    private String name;

    /** 规格编号 */
    private String specNo;

    /** 是否启用多规格 */
    private Boolean isMultiSpecEnabled;

    /** 税率（0表示无税率） */
    private BigDecimal taxRate;

    /** 是否启用多单位 */
    private Boolean isMultiUomEnabled;

    /** 是否启用批次管理 */
    private Boolean lotCtrlEnabled;

    /** 是否启用保质期管理 */
    private Boolean lotExpCtrlEnabled;

    /** 创建人姓名 */
    private String createdUserName;

    /** 创建时间（时间戳-毫秒） */
    private Long createdStamp;

    /** 更新人姓名 */
    private String updatedUserName;

    /** 最后更新时间（时间戳-毫秒） */
    private Long lastUpdatedStamp;

    /** 辅助单位是否为浮动换算 */
    private Boolean auxUomIsFloating;

    /** 是否浮动换算（开放平台商品列表接口字段名） */
    private Boolean isFloating;

    /** 辅计量单位信息 */
    private UomId auxUomId;

    /** 辅计量1换算率 */
    private BigDecimal auxUomConversionRate;

    /** 基础单位是否为包装单位 */
    private Boolean baseUomIsPkg;

    /** 基础单位零售价 */
    private BigDecimal baseUomRetailPrice;

    /** 平均成本价 */
    private BigDecimal avgCostPrice;

    /** 最后销售价 */
    private BigDecimal lastSalePrice;

    /** 是否可销售 */
    private Boolean isSalable;

    /** 是否可采购 */
    private Boolean isPurchasable;

    /** 是否启用序列号管理 */
    private Boolean isSerialNumber;

    /** 是否自制（自产） */
    private Boolean isMadeBySelf;

    /** 是否生产消耗（生产领料） */
    private Boolean isConsumedByProd;

    /** 是否预生成多规格 */
    private Boolean isMultiSpecPregenerated;

    /** 产品特性组合字符串（规格属性拼接） */
    private String productFeatureTypeJoinStr;

    /** 显示描述/备注 */
    private String displayDescription;

    /** 附件列表 */
    private List<Object> attachmentList;

    /** 父级分类信息（所属分类） */
    private ParentId parentId;

    /** 产品类型（实物/劳务） */
    private ProductTypeId productTypeId;

    /** 计价方式（移动平均/先进先出等） */
    private ValuationMethodEnum valuationMethodEnum;

    /** 基础计量单位 */
    private BaseUomId baseUomId;

    /** 产品状态（启用/禁用） */
    private StatusEnum statusEnum;

    /** 产品单位组（兼容开放平台返回单对象或数组） */
    private Object productUomGroup;

    /** 采购单位 */
    private PurchaseUomId purchaseUomId;

    /** 销售单位 */
    private SalesUomId salesUomId;

    /** 库存单位 */
    private InventoryUomId inventoryUomId;

    /** 默认仓库 */
    private DefaultWarehouseId defaultWarehouseId;

    /** 价格基础构成（不同单位的售价信息） */
    private List<PriceBaseComp> priceBaseComp;

    /** 主图列表 */
    private List<Object> primaryImageList;

    /** 详情图列表 */
    private List<Object> detailImageList;

    /** 产品标签列表 */
    private List<Object> productLabelList;

    /** 最后更新人信息 */
    private LastUpdatedUserId lastUpdatedUserId;

    /** 创建人信息 */
    private CreatedUserId createdUserId;

    /** 产品特性类型应用列表 */
    private List<Object> productFeatureTypeAppl;

    /** 产品规格列表 */
    private List<Object> productSpecs;

    /** 税收优惠类型（免税/正常等） */
    private TaxFavorableTypeEnum taxFavorableTypeEnum;

    /** 零售销售单位 */
    private RetailSalesUomId retailSalesUomId;




    // ==================== 内部类 ====================


    /**
     * 父级分类信息（所属分类）
     */
    @Data

    public static class ParentId {
        /** 分类ID */
        private Long id;

        /** 分类编码 */
        private String code;

        /** 分类名称 */
        private String name;
    }

    /**
     * 产品类型信息
     */
    @Data

    public static class ProductTypeId {
        /** 类型ID（100001=实物） */
        private Integer id;

        /** 类型描述（实物/劳务） */
        private String description;
    }

    /**
     * 计价方式枚举
     */
    @Data

    public static class ValuationMethodEnum {
        /** 计价方式编码（MOVING_AVG=移动平均） */
        private String value;

        /** 计价方式名称（移动平均） */
        private String label;
    }

    /**
     * 基础计量单位信息
     */
    @Data

    public static class BaseUomId {
        /** 单位ID */
        private Long id;

        /** 单位编码（如：17） */
        private String uomCode;

        /** 单位名称（如：斤） */
        private String uomName;

        /** 单位类型ID */
        private PqTypeId pqTypeId;
    }

    /**
     * 单位类型ID
     */
    @Data

    public static class PqTypeId {
        /** 单位类型ID（10002） */
        private Integer id;
    }

    /**
     * 产品状态枚举
     */
    @Data

    public static class StatusEnum {
        /** 状态编码（A=启用） */
        private String value;

        /** 状态名称（启用） */
        private String label;
    }

    /**
     * 采购单位信息
     */
    @Data

    public static class PurchaseUomId {
        /** 单位名称（如：斤） */
        private String uomName;

        /** 单位ID */
        private Long id;

        /** 单位类型ID */
        private PqTypeId pqTypeId;
    }

    /**
     * 销售单位信息
     */
    @Data

    public static class SalesUomId {
        /** 单位名称（如：斤） */
        private String uomName;

        /** 单位ID */
        private Long id;

        /** 单位类型ID */
        private PqTypeId pqTypeId;
    }
    /**
     * 默认仓库信息
     */
    @Data

    public static class DefaultWarehouseId {
        private String code;
        private String name;
        private Long id;


    }
    /**
     * 库存单位信息
     */
    @Data

    public static class InventoryUomId {
        /** 单位名称（如：斤） */
        private String uomName;

        /** 单位ID */
        private Long id;

        /** 单位类型ID */
        private PqTypeId pqTypeId;
    }

    /**
     * 价格基础构成（不同单位的售价信息）
     */
    @Data

    public static class PriceBaseComp {
        /** 最后销售价 */
        private BigDecimal lastSalePrice;

        /** 最近进价 */
        private BigDecimal lastPurchasePrice;

        /** 零售价 */
        private BigDecimal retailPrice;

        /** 基准批发价 */
        private BigDecimal stdWholesalePrice;

        /** 基准进价 */
        private BigDecimal stdPurchasePrice;

        /** 计量单位信息 */
        private UomId uomId;
    }

    /**
     * 其他计量单位组（productUomGroup 元素结构）
     */
    @Data
    public static class ProductUomGroupItem {
        /** 其他计量单位 */
        private UomId fromUomId;
        /** 换算率 */
        private BigDecimal conversionRate;
        /** 是否包装单位 */
        private Boolean isPkgUom;
        /** 换算目标单位 */
        private UomId toUomId;
    }

    /**
     * 计量单位（用于价格构成）
     */
    @Data

    public static class UomId {
        /** 单位ID */
        private Long id;

        /** 单位名称 */
        private String uomName;
    }

    /**
     * 最后更新人信息
     */
    @Data

    public static class LastUpdatedUserId {
        /** 用户ID */
        private Long id;

        /** 用户姓名 */
        private String name;
    }

    /**
     * 创建人信息
     */
    @Data

    public static class CreatedUserId {
        /** 用户ID */
        private Long id;

        /** 用户姓名 */
        private String name;
    }

    /**
     * 税收优惠类型枚举
     */
    @Data

    public static class TaxFavorableTypeEnum {
        /** 优惠类型编码（1=免税） */
        private String value;

        /** 优惠类型名称（免税） */
        private String label;
    }

    /**
     * 零售销售单位信息
     */
    @Data
    public static class RetailSalesUomId {
        /** 单位ID */
        private Long id;

        /** 单位名称（如：斤） */
        private String uomName;
    }






}
