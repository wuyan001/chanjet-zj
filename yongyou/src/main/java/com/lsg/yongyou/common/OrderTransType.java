package com.lsg.yongyou.common;

public class OrderTransType {
    /**销售单转销售出库单*/
    public final  static int   XSD_TO_XSCHKD = 1;
    /**销售单转销货单*/

    public final  static int   XSD_TO_XHD = 2;
//    /**到货单转校验单*/
//    public final  static int   DHD_TO_JYD = 3;

    /**分割品--转其他入库单*/
    public final  static int   DETAIL_TO_OTHER_IN = 4;

    /**分割品--转其他出库单*/
    public final  static int   DETAIL_TO_OTHER_OUT = 5;

    /**采购订单--到货单*/
    public final  static int   CGD_TO_DHD = 6;

}
