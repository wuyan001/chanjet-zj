package com.lsg.yongyou.controller.info;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.CustomerOrg;
import com.lsg.yongyou.bean.Warehouse;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.GoodsService;
import com.lsg.yongyou.service.WarehouseService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/warehouse")
public class WarehouseController {
    @Autowired
    GoodsService goodsService;
    @Autowired
    RpcClient rpcClient;
    @Autowired
    private WarehouseService warehouseService;

    @GetMapping("/listSync")
    @Transactional(rollbackFor = Exception.class)
    public Result listSync(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();
        Result result_orders_rpc = rpcClient.listWarehouse(appkey);
        Result result_list = list(currentPage, pageSize);

        String msg1 = result_list.getMsg();
        String msg2 = result_orders_rpc.getMsg();
        StringBuilder sb = new StringBuilder();
        if (msg1 != null) sb.append(msg1);
        if (msg2 != null) sb.append(msg2);
        return Result.success(result_list.getData(),sb.toString());
    }
    @GetMapping("/list")
    public Result list(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<Warehouse> queryWrapper = new LambdaQueryWrapper<Warehouse>()
                .eq(Warehouse::getAppKey, appkey);
        Page<Warehouse> page = warehouseService.page(new Page<>(currentPage, pageSize), queryWrapper);
        return Result.success(page);
    }

    @GetMapping("list2")
    public Result list2(){
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<Warehouse>().eq(Warehouse::getAppKey, appkey);
        return Result.success(warehouseService.list(wrapper));
    }
}



























