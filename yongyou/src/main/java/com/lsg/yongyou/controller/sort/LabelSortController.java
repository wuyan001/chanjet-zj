package com.lsg.yongyou.controller.sort;

import com.lsg.yongyou.bean.OrderItemSaleBean;
import com.lsg.yongyou.hooks.SortHookService;
import com.lsg.yongyou.service.OrderItemSaleService;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


//面单分拣
@RestController
@RequestMapping("labelsort")
public class LabelSortController {
  @Autowired
    OrderItemSaleService orderItemSaleService;
  @Autowired
    SortHookService sortHookService;

    @GetMapping("submitLabelSortList")
    public Result  submitLabelSortList(String orderItemSaleIds){
        List<OrderItemSaleBean> list_items = orderItemSaleService.lambdaQuery().inSql(OrderItemSaleBean::getId, orderItemSaleIds).list();
        //给其设置分拣量

        //给其回填即可

        return  Result.success();
    }
}































