package com.lsg.yongyou.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.StorageBean;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.StorageService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("storage")
public class StorageController {
    @Autowired
    private StorageService storageService;
    @Autowired
    RpcClient rpcClient;

    @GetMapping("syncStorage")
    public Result syncStorage(){
        String appkey = LansTools.getUser().getAppkey();
        Result result_orders_rpc = rpcClient.listStorageGoods(appkey);
        return Result.success(result_orders_rpc, result_orders_rpc.getMsg());
    }

    @GetMapping("list")
    public Result list(int currentPage, int pageSize){
        Result result_rpc = syncStorage();
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<StorageBean> wrapper = new LambdaQueryWrapper<StorageBean>()
                .eq(StorageBean::getAppKey, appkey)
                .orderByAsc(StorageBean::getLotNo);
        Page<StorageBean> page = storageService.page(new Page<StorageBean>(currentPage, pageSize), wrapper);
        return Result.success(page,result_rpc.getMsg());
    }
}
