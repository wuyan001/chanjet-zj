package com.lsg.yongyou.dto.tplus;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 成品检验单 DTO
 */
@Data
public class TPlusCpJyOrderDto {

    /**
     * 外部单号
     * 必填：是
     */
    private String externalCode;

    /**
     * 单据编号
     * 必填：否（如果单据编码设置的是手工编码，这个是必录字段）
     */
    private String code;

    /**
     * 是否修改编号
     * 必填：否
     * 取值："true"/"false"
     * 说明：IsModifiedCode:"true"，则用参数中的Code作为凭证编号；手工编码时必录 (IsModifiedCode:"true")
     */
    private String isModifiedCode;

    /**
     * 单据日期
     * 必填：是
     */
    private String voucherDate;

    /**
     * 单据类型
     * 必填：是
     */
    private VoucherType voucherType = new VoucherType();

    /**
     * 供应商信息
     * 必填：否
     */
    private Partner partner = new Partner();

    /**
     * 业务类型
     * 必填：是
     */
    private BusinessType businessType = new BusinessType();

    /**
     * 检验部门
     * 必填：否
     */
    private InspectDepartment inspectDepartment;

    /**
     * 检验员
     * 必填：否
     */
    private InspectClerk inspectClerk;

    /**
     * 仓库
     * 必填：否
     */
    private Warehouse warehouse;

    /**
     * 部门
     * 必填：否
     */
    private Department department;

    /**
     * 预计到货日期
     * 必填：否
     */
    private String acceptDate;

    /**
     * 负责人/业务员
     * 必填：否
     */
    private Clerk clerk;

    /**
     * 备注
     * 必填：否
     */
    private String memo;

    /**
     * 明细行
     * 必填：是
     */
    private List<QualityInspectDetail> qualityInspectDetails = new ArrayList<>();


    // ================== 内部类定义 ==================

    @Data
    public static class VoucherType {
        /**
         * 单据类型编码，固定值：QM15
         * 必填：是
         */
        private String code;
    }

    @Data
    public static class Partner {
        /**
         * 供应商编码
         * 必填：是
         */
        private String code;
    }

    @Data
    public static class BusinessType {
        /**
         * 业务类型编码
         * 必填：是
         * 枚举值：
         * QMT07：来料入库检验
         * QMT08：生产入库检验
         * QMT09：委外入库检验
         */
        private String code;
    }

    @Data
    public static class InspectDepartment {
        /**
         * 检验部门编码
         * 必填：否
         */
        private String code;
    }

    @Data
    public static class InspectClerk {
        /**
         * 人员编码
         * 必填：否
         */
        private String code;
    }

    @Data
    public static class Warehouse {
        /**
         * 仓库编码
         * 必填：否
         */
        private String code;
    }

    @Data
    public static class Department {
        /**
         * 部门编码
         * 必填：否
         */
        private String code;
    }

    @Data
    public static class Clerk {
        /**
         * 人员编码
         * 必填：否
         */
        private String code;
    }

    @Data
    public static class QualityInspectDetail {
        /**
         * 行号，0001~9999
         * 必填：否
         */
        private String code;

        /**
         * 来源单据类型ID
         * 必填：是（需要关联其他单据时必录）
         * 枚举值：
         * 到货单：50065
         * 成品报检单：50066
         */
        private String idSourceVoucherType;

        /**
         * 来源单据ID
         * 必填：否
         */
        private Long sourceVoucherId;

        /**
         * 对应来源单据明细行ID
         * 必填：是（需要关联其他单据时必录）
         */
        private Long sourceVoucherDetailId;

        /**
         * 来源单据编码
         * 必填：否
         */
        private String sourceVoucherCode;

        /**
         * 项目信息
         * 必填：否
         */
        private Project project;

        /**
         * 仓库信息
         * 必填：否
         */
        private Warehouse warehouse;

        /**
         * 检验数量
         * 必填：是
         */
        private String quantity;

        /**
         * 合格品数量
         * 必填：否
         */
        private String qualifiedQuantity;

        /**
         * 不合格品数量
         * 必填：否
         */
        private String unQualifiedQuantity;

        /**
         * 验收退回数量
         * 必填：否
         */
        private String returnedQuantity;

        /**
         * 让步接收数量
         * 必填：否
         */
        private String concessionQuantity;

        /**
         * 报废数量
         * 必填：否
         */
        private String scrapQuantity;

        /**
         * 让步接收单价
         * 必填：否
         */
        private String concessionPrice;

        /**
         * 让步接收含税单价
         * 必填：否
         */
        private String concessionTaxPrice;

        /**
         * 检验方式
         * 必填：否
         */
        private InspectType inspectType = new InspectType();

        /**
         * 抽检比例
         * 必填：否
         */
        private String samplingRatio;

        /**
         * 批号
         * 必填：否
         */
        private String batch;

        /**
         * 生产日期
         * 必填：否
         */
        private String productionDate;

        /**
         * 失效日期
         * 必填：否
         */
        private String expiryDate;

        /**
         * 不合格处理
         * 必填：是
         */
        private List<QualityInspectUnqualifiedTreatDetail> qualityInspectUnqualifiedTreatDetails  = new ArrayList<>();
    }

    @Data
    public static class Project {
        /**
         * 项目编码
         * 必填：否
         */
        private String code;
    }

    @Data
    public static class InspectType {
        /**
         * 检验方式编码
         * 必填：否
         * 枚举值：
         * Exemption：免检
         * Sampling：抽检
         * Full：全检
         */
        private String code;
    }

    @Data
    public static class QualityInspectUnqualifiedTreatDetail {
        /**
         * 不合格数量
         * 必填：是
         */
        private String unQualifiedQuantity;

        /**
         * 不合格原因
         * 必填：是
         */
        private UnqualifiedReason unqualifiedReason = new UnqualifiedReason();

        /**
         * 不合格原因（多个原因）
         * 必填：否
         * 用法："外观破损;规格不符"
         * 说明：如果 UnqualifiedReason 和 MultiUnqualifiedReasonSelect 都传了，以 MultiUnqualifiedReasonSelect 为主。
         * （该字段在18.000.000.0086以上版本支持）
         */
        private String multiUnqualifiedReasonSelect;

        /**
         * 处理方式
         * 必填：是
         */
        private UnqualifiedTreatType unqualifiedTreatType = new UnqualifiedTreatType();
    }

    @Data
    public static class UnqualifiedReason {
        /**
         * 不合格原因编码
         * 必填：是
         */
        private String code;
        /**
         * 不合格原因
         */
        private String name;
    }

    @Data
    public static class UnqualifiedTreatType {
        /**
         * 处理方式编码
         * 必填：是
         */
        private String code;
        private String name;
    }
}