package com.lsg.yongyou.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 货品可选计量单位与换算/价格信息（供 Web 与 Android 建单表单共用）
 */
@Data
public class GoodsUomOption {
    private Long uomId;
    private String uomName;
    /** 是否主计量单位 */
    private boolean base;
    /** 是否浮动换算 */
    private boolean floating;
    /** 相对主单位的换算比例（主单位为 1，辅单位为 1辅 = N主） */
    private BigDecimal conversionRate;
    /** 该单位对应的零售单价 */
    private BigDecimal retailPrice;
}
