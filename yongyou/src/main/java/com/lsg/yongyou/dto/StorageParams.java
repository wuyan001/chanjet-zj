package com.lsg.yongyou.dto;

import lombok.Data;

@Data
public class StorageParams {
    private int pageSize = 6666;
    private int pageNo = 1;
    private boolean withZero = false;
    private String balanceQtyStatusEnum ="GT_ZERO";  //现存量>0的才要
    private String[] groupConditions = {"LOT","WAREHOUSE","SPEC"};//需要显示批次--仓库

}
