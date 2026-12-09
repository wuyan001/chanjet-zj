package com.lsg.yongyou.dto.tplus;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrderArrivalDto {

    /** 外部单号（必录） */
    private String externalCode;

    /** 单据编号（手工编码时必录） */
    private String code;

    /** 是否修改编号，取值 "true"/"false"；为 true 时用 code 作为凭证编号，手工编码时必录 */
    private String isModifiedCode;

    /** 单据日期（必录） */
    private String voucherDate;

    /** 单据类型 */
    private VoucherType voucherType;

    /** 供应商信息（必录） */
    private Partner partner = new Partner();

    /** 业务类型（必录） */
    private BusinessType businessType = new BusinessType();

    /** 仓库 */
    private Warehouse warehouse;

    /** 部门 */
    private Department department;

    /** 预计到货日期 */
    private String acceptDate;

    /** 运输方式 */
    private DeliveryMode deliveryMode;

    /** 到货地址 */
    private String acceptAddress;

    /** 业务员 */
    private Clerk clerk;

    /** 联系人 */
    private String linkMan;

    /** 联系电话 */
    private String linkTelphone;

    /** 付款方式 */
    private PayType payType;

    /** 付款到期日 */
    private String payDate;

    /** 整单折扣率 */
    private BigDecimal discountRate;

    /** 备注 */
    private String memo;

    /** 明细行（必录） */
    private List<QualityArrivalDetail> qualityArrivalDetails = new ArrayList<>();


    // ========== 嵌套对象 ==========

    @Data
    public static class VoucherType {
        /** 单据类型编码，固定值 QM05 */
        private String code;
    }

    @Data
    public static class Partner {
        /** 供应商编码（必录） */
        private String code;
    }

    @Data
    public static class BusinessType {
        /** 业务类型编码（必录）：
         * QMT01 采购到货 / QMT02 采购到货退回 /
         * QMT03 生产报检 / QMT04 生产报检退回 /
         * QMT05 委外报检 / QMT06 委外报检退回
         */
        private String code;
    }

    @Data
    public static class Warehouse {
        /** 仓库编码 */
        private String code;
    }

    @Data
    public static class Department {
        /** 部门编码 */
        private String code;
    }

    @Data
    public static class DeliveryMode {
        /** 运输方式编码 */
        private String code;
    }

    @Data
    public static class Clerk {
        /** 人员编码 */
        private String code;
    }

    @Data
    public static class PayType {
        /** 付款方式编码：00 限期付款 / 01 全额订金 / 02 全额现结 / 03 月结 / 05 其它 */
        private String code;
    }

    @Data
    public static class Project {
        /** 项目编码 */
        private String code;
    }

    @Data
    public static class Inventory {
        /** 存货编码（必录，关联其他单据时可不传） */
        private String code;
    }

    @Data
    public static class Unit {
        /** 单位名称（必录，关联其他单据时可不传） */
        private String name;
    }

    @Data
    public static class InspectType {
        /** 检验方式编码：Exemption 免检 / Sampling 抽检 / Full 全检 */
        private String code;
    }


    // ========== 明细行 ==========

    @Data
    public static class QualityArrivalDetail {

        /** 行号，0001~9999 */
        private String code;

        /** 来源单据类型ID，需要关联其他单据时必录：采购订单 27 / 检验单 50067 */
        private String idSourceVoucherType;

        /** 来源单据id */
        private Long sourceVoucherId;

        /** 对应来源单据明细行ID，需要关联其他单据时必录 */
        private Long sourceVoucherDetailId;



        /**自定义项key**/
        private  List<String> DynamicPropertyKeys  = new ArrayList<>();

        /**自定义项value**/
        private  List<String> DynamicPropertyValues = new ArrayList<>();





        /** 不合格明细ID，需要关联质检单时必录 */
        private String sourceVoucherGrandSonDetailId;

        /** 项目信息 */
        private Project project;

        /** 供应商存货编码 */
        private String partnerInventoryCode;

        /** 供应商存货名称 */
        private String partnerInventoryName;

        /** 存货信息（必录，关联其他单据时可从关联信息取） */
        private Inventory inventory = new Inventory();

        /** 仓库信息 */
        private Warehouse warehouse = new Warehouse();

        /** 采购单位（必录，关联其他单据时可从关联信息取） */
        private Unit unit;

        /** 回传的数量1（必录） ----对应实收重量---*/
        private BigDecimal quantity;

        /**回传的数量2------无效的---需要通过回传unitExchangeRate--T+自动计算数量2--这里直接写quantity2是无效的--*/
//        private BigDecimal quantity2;   //无效

        /** 到货拒收数量 */
        private BigDecimal rejectQuantity;

        /** 换算率 */
        private BigDecimal unitExchangeRate;

        /** 零售价 */
        private BigDecimal retailPrice;

        /** 报价 */
        private BigDecimal origPrice;

        /** 折扣率 */
        private BigDecimal discountRate;

        /** 折扣额 */
        private BigDecimal origDiscount;

        /** 单价 */
        private BigDecimal origDiscountPrice;

        /** 税率 */
        private BigDecimal taxRate;

        /** 税额 */
        private BigDecimal origTax;

        /** 含税单价 */
        private BigDecimal origTaxPrice;

        /** 金额 */
        private BigDecimal origDiscountAmount;

        /** 含税金额 */
        private BigDecimal origTaxAmount;

        /** 预计到货日期 */
        private String acceptDate;

        /** 是否赠品 */
        private Boolean isPresent;

        /** 检验方式 */
        private InspectType inspectType = new InspectType();

        /** 抽检比例 */
        private BigDecimal samplingRatio;

        /** 批号 */
        private String batch;

        /** 生产日期 */
        private String productionDate;

        /** 失效日期 */
        private String expiryDate;
    }
}
