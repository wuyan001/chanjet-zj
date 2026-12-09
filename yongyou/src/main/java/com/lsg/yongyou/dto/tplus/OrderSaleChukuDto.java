package com.lsg.yongyou.dto.tplus;


import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OrderSaleChukuDto {
    @JSONField(name = "ExternalCode")
    private String ExternalCode;
    @JSONField(name = "Partner")
    private Partners Partner = new Partners();//客户编码
    @JSONField(name = "SettleCustomer")
    private SettleCustomers SettleCustomer = new SettleCustomers();//结算客户
    @JSONField(name = "VoucherDate")
    private String VoucherDate;//单据日期，格式：yyyy-MM-dd
    @JSONField(name = "Memo")
    private String Memo;//单据备注
    @JSONField(name = "BusiType")
    private BusiTypes BusiType = new BusiTypes();//业务类型
    @JSONField(name = "Warehouse")
    private Warehouses Warehouse = new Warehouses();//仓库编码
    @JSONField(name = "RDRecordDetails")
    private List<RDRecordDetail> RDRecordDetails = new ArrayList<>();//明细信息

    @Data
    public class Partners{
        @JSONField(name = "Code")
        private  String Code;
    }
    @Data
    public class SettleCustomers{
        @JSONField(name = "Code")
        private  String Code;
    }
    @Data
    public class BusiTypes{
        @JSONField(name = "Code")
        private  String Code;
    }
    @Data
    public class Warehouses{
        @JSONField(name = "Code")
        private  String Code;
    }
    @Data
   static public  class RDRecordDetail{
        @JSONField(name = "Inventory")
        private Inventorys Inventory = new Inventorys();
        @JSONField(name = "BaseQuantity")
        private String BaseQuantity;//主计量单位数量
        private int idsourcevouchertype = 43;//来源单据类型ID-----43:销售订单 19:销售出库单 104:销货单 75:配货单
        private String sourceVoucherCode;//来源单据编号
        private long sourceVoucherDetailId;//来源单据明细行ID
        @Data
        public  class Inventorys{
            @JSONField(name = "Code")
            private  String Code;
        }
    }
}
