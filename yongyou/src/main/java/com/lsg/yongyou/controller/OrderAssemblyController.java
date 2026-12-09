package com.lsg.yongyou.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.ItemBomService;
import com.lsg.yongyou.service.OrderAssemblyService;
import com.lsg.yongyou.service.OrderItemAssemblyService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/assembly")
public class OrderAssemblyController {
    @Autowired
    OrderAssemblyService orderAssemblyService;
    @Autowired
    OrderItemAssemblyService orderItemAssemblyService;
    @Autowired
    RpcClient rpcClient;


    @GetMapping("/list")
    public Result list(int currentPage, int pageSize, String startDate, String endDate) {
        User user = LansTools.getUser();
        String appkey = user.getAppkey();
        LambdaQueryWrapper<OrderItemAssembly> queryWrapper = new LambdaQueryWrapper<OrderItemAssembly>()
                .eq(OrderItemAssembly::getAppKey, appkey)
                .isNull(OrderItemAssembly::getPid)//获取父件
                .orderByDesc(OrderItemAssembly::getId);//倒序

        String startdate1 = startDate+" 00:00:00";
        String enddate1 = endDate+" 00:00:00";
         queryWrapper.between(OrderItemAssembly::getCreateTime,startdate1,enddate1);

         Page<OrderItemAssembly> page = orderItemAssemblyService.page(new Page<>(currentPage, pageSize), queryWrapper);
         return Result.success(page);
    }

    @GetMapping("/syncOrder")
    public  Result syncOrder(Long orderId){
        User user = LansTools.getUser();
        Result result = rpcClient.generateAssemblyOrder(user.getAppkey(), orderId);
        return result;
    }
}



























