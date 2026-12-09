package com.lsg.yongyou.dto.tplus;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.util.List;

@Data
public class OrderSaleChukuUpdateDto {
    @JSONField(name = "Code")
    private  String Code;
    @JSONField(name = "Ts")
    private  String Ts;
    @JSONField(name = "RDRecordDetails")
    private List<Item> RDRecordDetails;


    @Data
    public class Item{
        @JSONField(name = "ID")
        private  String ID;
        @JSONField(name = "Ts")
        private  String Ts;
        /**
         * 单据明细修改状态
         * 0 未变化NOCHANGE
         * 1 新增ADD
         * 2 修改UPDATE
         * 3 删除DELETE
         */
        @JSONField(name = "Status")
        private  String Status = "2";
        //数量
        @JSONField(name = "Quantity")
        private  String Quantity;
    }
}
