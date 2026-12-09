package com.lsg.yongyou.dto.tplus;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
public class TPlusXiaoHuoOrderDto {
    /** 单据编码；如果设置了自动编号，可不传；如果设置的手动编码，必录 */
    private String Code;

    /** 是否修改编号，取值"true"/"false"；手工编码时必录 */
    private Boolean IsModifiedCode;

    /** 单据日期；默认系统日期 */
    private String VoucherDate;

    /** 外部系统单据编码，编码必须唯一，且此字段不为空 */
    private String ExternalCode;

    /** 业务类型，BusiTypeDTO对象 */
    private BusiTypeDTO BusinessType = new BusiTypeDTO();

    /** 票据类型，枚举类型；00–普通发票，01–专用发票，02–收据；为空时，默认专用发票 */
    private InvoiceTypeDTO InvoiceType;

    /** 客户，PartnerDTO对象；举例：Customer:{Code:"001"} */
    private PartnerDTO Customer = new PartnerDTO();

    /** 结算客户，为空时，带出【客户】对应的结算客户 */
    private PartnerDTO SettleCustomer;

    /** 仓库，WarehouseDTO对象。业务流程为合并流程时，必录；开启了负库存校验（不管是控制还是提示），必录 */
    private WarehouseDTO Warehouse = new WarehouseDTO();

    /** 营销机构 */
    private MarketingOrganDTO MarketingOrgan;

    /** 出库类别，RdStyleDTO对象，默认为"线上销售"类别 */
    private RdStyleDTO RdStyle;

    /** 是否自动销售出库单，使用这个属性时，需要设置仓库 */
    private Boolean IsAutoGenerateSaleOut;

    /** 部门，DepartmentDTO对象 */
    private DepartmentDTO Department;

    /** 特殊票种 */
    private InvoiceSpecialDTO InvoiceSpecial;

    /** 业务员，PersonDTO对象，人员档案信息 */
    private PersonDTO Clerk;

    /** 项目，ProjectDTO对象，项目档案信息 */
    private ProjectDTO Project;

    /** 收货仓库 */
    private WarehouseDTO ReceiveWarehouse;

    /** 币种，CurrencyDTO对象，币种档案信息 */
    private CurrencyDTO Currency;

    /** 汇率，为空时，取系统默认币种汇率 */
    private String ExchangeRate;

    /** 交货日期 */
    private String DeliveryDate;

    /** 运输方式，枚举类型 */
    private DeliveryModeDTO DeliveryMode;

    /** 收款方式，枚举类型；00–限期收款，01–全额订金，02–全额现结，03–月结，04–分期收款，05–其它 */
    private ReceiveTypeDTO ReciveType;

    /** 收款到期日 */
    private String RecivingMaturity;

    /** 整单折扣率 */
    private String DiscountRate;

    /** 现结金额，如果选择"全额现结"，该字段必录 */
    private String OrigSettleAmount;

    /** 抹零金额 */
    private String OrigAllowances;

    /** 是否进行价格跟踪 */
    private Boolean IsPriceTrace;

    /** 是否自动生成发票 */
    private Boolean IsAutoGenerateInvoice;

    /** 是否仓库拆单出库 */
    private Boolean IsSeparateByWareHouse;

    /** 会员，MemberDTO对象，会员档案信息 */
    private MemberDTO Member;

    /** 1、送货地址 2、作为T+系统会员档案的买家的送货地址 3、可空，为空时，会员档案通讯地址不为空时，取会员档案通讯地址 */
    private String Address;

    /** 送货日期 */
    private String SendDate;

    /** 送达日期 */
    private String ThroughDate;

    /** 车次 */
    private String TransNumber;

    /** 联系人，会员档案收货联系人不为空时，取会员收货联系人 */
    private String LinkMan;

    /** 联系电话 */
    private String ContactPhone;

    /** 发货单号 */
    private String DeliveryCode;

    /** 运单号 */
    private String TransDocNo;

    /** 备注 */
    private String Memo;

    /** 客户备注 */
    private String CustomerMemo;

    /** 送货人（员工档案） */
    private PersonDTO SendPerson;

    /** 物流网点信息 */
    private LogisticsNetworkDTO LogisticsNetwork;

    /** 发票介质；00 电票，01 纸票 */
    private SaleInvoiceMediaDTO SaleInvoiceMedia;

    /** 表头动态属性 */
    private List<String> DynamicPropertyKeys;

    /** 表头动态属性的值,与上面DynamicPropertyKeys相对应 */
    private List<String> DynamicPropertyValues;

    /** 现结明细，SaleDeliverySettlementDTO[]对象 */
    private List<SaleDeliverySettlementDTO> SaleDeliverySettlements;

    /** 销货单明细 */
    private List<SaleDeliveryDetailDTO> SaleDeliveryDetails = new ArrayList<>();

    // ==================== 以下为嵌套 DTO ====================

    @Data
    public static class BusiTypeDTO {
        /** 业务类型编码，15–普通销售；16–销售退货 */
        private String Code;
    }

    @Data
    public static class InvoiceTypeDTO {
        /** 00–普通发票，01–专用发票，02–收据；为空时，默认按收据处理 */
        private String Code;
    }

    @Data
    public static class PartnerDTO {
        /** 客户编码 */
        private String Code;
    }

    @Data
    public static class WarehouseDTO {
        /** 仓库编码 */
        private String Code;
    }

    @Data
    public static class MarketingOrganDTO {
        /** 营销机构编码 */
        private String Code;
    }

    @Data
    public static class RdStyleDTO {
        /** 出库类别编码 */
        private String Code;
    }

    @Data
    public static class DepartmentDTO {
        /** 部门编码 */
        private String Code;
    }

    @Data
    public static class InvoiceSpecialDTO {
        /** 特殊票种ID；成品油发票：57610 */
        private String id;
    }

    @Data
    public static class PersonDTO {
        /** 业务员编码 / 送货人编码 */
        private String Code;
    }

    @Data
    public static class ProjectDTO {
        /** 项目编码 */
        private String Code;
    }

    @Data
    public static class CurrencyDTO {
        /** 货币编码 */
        private String Code;
    }

    @Data
    public static class DeliveryModeDTO {
        /** 运输方式编码 */
        private String Code;
    }

    @Data
    public static class ReceiveTypeDTO {
        /** 收款方式编码；00–限期收款，01–全额订金，02–全额现结，03–月结，04–分期收款，05–其它 */
        private String Code;
    }

    @Data
    public static class MemberDTO {
        /** 会员编码 */
        private String Code;
    }

    @Data
    public static class LogisticsNetworkDTO {
        /** 网点编码 */
        private String Code;
    }

    @Data
    public static class SaleInvoiceMediaDTO {
        /** 发票介质编码；00 电票，01 纸票 */
        private String Code;
    }

    @Data
    public static class SaleDeliverySettlementDTO {
        /** 收款金额 */
        private String origAmount;

        /** 结算方式 */
        private SettleStyleDTO SettleStyle;

        /** 账号 */
        private BankAccountDTO BankAccount;
    }

    @Data
    public static class SettleStyleDTO {
        /** 结算方式编码 */
        private String Code;
    }

    @Data
    public static class BankAccountDTO {
        /** 账号名称 */
        private String Name;
    }

    @Data
    public static class SaleDeliveryDetailDTO {

        /** 仓库信息 */
        private WarehouseDTO Warehouse = new WarehouseDTO();

        /** 项目 */
        private ProjectDTO Project;

        /** 序列号 */
        private SNObjectDTO SNObject;

        /** 序列号明细 */
        private List<SnAccountDetailDTO> SnAccountDetails;

        /** 存货，InventoryDTO对象，存货档案信息；举例：Inventory:{Code:"001"} */
        private InventoryDTO Inventory = new InventoryDTO();

        /** 存货条形码；举例：InventoryBarCode:"A001" */
        private String InventoryBarCode;

        /** 存货计量单位，UnitDTO对象，计量单位信息；举例：Unit:{Name:"条"} */
        private UnitDTO Unit = new UnitDTO();

        /** 计量单位2 */
//        private UnitDTO Unit2 = new UnitDTO();

        /** 换算率 */
        private String UnitExchangeRate;

        /** 批号，批号为空时，系统选项"自动带出批号"勾选，按规则带出批号 */
        private String Batch;

        /** 失效日期 如果开启了有效期管理，该字段必录 示例： ExpiryDate:"2021-03-31" */
        private String ExpiryDate;

        /** 生产日期 */
        private String ProductionDate;

        /** 数量；普通销售是，设置正数；销售退货时，设置负数 */
        private String Quantity;

        /** 报价 */
        private String OrigPrice;

        /** 折扣率 */
        @JSONField(name = "DiscountRate")
        private String DiscountRate;

        /** 原币单价 */
        @JSONField(name = "OrigDiscountPrice")
        private String OrigDiscountPrice;

        /** 税率；销货单票据类型为"收据"时，税率默认为0 */
        private String TaxRate;

        /** 原币含税单价 */
        @JSONField(name = "OrigTaxPrice")
        private String OrigTaxPrice;

        /** 原币金额；退货时，传负数 */
        private String OrigDiscountAmount;

        /** 原币税额 */
        private String OrigTax;

        /** 原币含税金额 */
        private String OrigTaxAmount;

        /** 原币折扣额 */
        private String OrigDiscount;

        /** 入库单号（入库单据编码），只计价方式为个别计价法的存货才能手工或参照输入入库单号 */
        private String ReceiveVoucherCode;

        /** 退补标志；00：正常，01：退补 */
        private RefundDifferenceFlagDTO RefundDifferenceFlag;

        /** 是否赠品 */
        private Boolean IsPresent;

        /** 交货日期 */
        private String DeliveryDate;

        /** 是否手工确定成本 */
        private Boolean IsManualCost;

        /** 成本金额，只有合并流程时才可用 */
        private String CostAmount;

        /** 成本价，只有合并流程时才可用 */
        private String CostPrice;

        /** 货位，InventoryLocationDTO[]对象集合，项货位档案信息 */
        private List<InventoryLocationDTO> inventoryLocations;

        /** 明细行动态属性，用于存储表体自定义项及自由项键值 */
        private List<String> DynamicPropertyKeys;

        /** 与上面DynamicPropertyKeys相对应的值 */
        private List<String> DynamicPropertyValues;

        /** 来源单据类型ID；销售订单：43，销货单：104，销售出库单：19 */
        private Integer idsourcevouchertype;

        /** 来源单据编码 */
        private String sourceVoucherCode;

        /** 来源单据明细ID */
        private String sourceVoucherDetailId;

        /** 备注 */
        private String DetailMemo;
    }

    @Data
    public static class InventoryDTO {
        /** 存货编码 */
        private String Code;
    }

    @Data
    public static class UnitDTO {
        /** 计量单位名称 */
        private String Name;
    }

    @Data
    public static class SNObjectDTO {
        // 文档中未提供具体字段，可根据实际接口补充
    }

    @Data
    public static class SnAccountDetailDTO {
        /** 序列号编码 */
        private String SNCode;
    }

    @Data
    public static class RefundDifferenceFlagDTO {
        /** 退补标志编码；00：正常，01：退补 */
        private String Code;
    }

    @Data
    public static class InventoryLocationDTO {
        /** 数量 */
        private String Quantity;

        /** 货位信息 */
        private InvLocationDTO InvLocation;

        /** 编码 */
        private String Code;
    }

    @Data
    public static class InvLocationDTO {
        /** 货位编码 */
        private String Code;
    }
}
