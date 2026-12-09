package com.lsg.yongyou.dto;

import lombok.Data;

@Data
public class YYInfoParams {
    private String startDate;
    private String endDate;
    private int pageSize = 6666;
    private int pageNo = 1;
    private int page = 1;//请求物料清单使用
    //查询货品需要用的---但是不可以在这里写--写了的话,请求销售单就会报错了
    private String statusEnum = "A";//启用：“A” 停用：“I”

}
