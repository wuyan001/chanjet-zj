package com.lsg.yongyou.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("path")
public class PathController {
    @Autowired
    PathService pathService;
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @Autowired
    CustomerOrgService customerOrgService;
    @Autowired
    VehicleService vehicleService;
    @Autowired
    private UserService userService;
    @Autowired
    RpcClient rpcClient;


    @PostMapping("saveOrUpdate")
    @Transactional
    public Result saveOrUpdate(@RequestBody Path path) {
        String appkey = LansTools.getUser().getAppkey();
        path.setAppkey(appkey);

        if (path.getId() != null) { //那么是修改-----给路线修改路线名称
            //修改的话,就需要更新未分拣订单中的路线名称
            Path path_local = pathService.getById(path.getId());
            //判断是不是修改了路线名称
            if (!path_local.getName().equals(path.getName())) { //修改名称了
                //1.更改未分拣订单的路线
                List<OrderSaleBean> list_orders = orderSaleService.list(new LambdaQueryWrapper<OrderSaleBean>()
                        .eq(OrderSaleBean::getAppKey, appkey)
                        .eq(OrderSaleBean::getPathName, path_local.getName())
                        .apply("count != finishCount"));
                list_orders.forEach(orderSaleBean -> {
                    orderSaleBean.setPathName(path.getName());//只是修改名称,没有修改路线id
                });
                orderSaleService.updateBatchById(list_orders);

                //转出orderid来
                List<Long> list_orderIds = list_orders.stream().map(OrderSaleBean::getId).toList();
                if (!list_orderIds.isEmpty()) {
                    //2.更新orderitem
                    boolean update1 = orderItemSaleService.update(new LambdaUpdateWrapper<OrderItemSaleBean>()
                            .in(OrderItemSaleBean::getOrderId, list_orderIds)
                            .set(OrderItemSaleBean::getPathName, path.getName()));
                }
            }


        }
        pathService.saveOrUpdate(path);


        return Result.success(path);
    }

    @GetMapping("listPaths")
    public Result listPaths(int currentPage, int pageSize, String date, String pathName) {
        String appkey = LansTools.getUser().getAppkey();

        //同步一次远程数据---销售单
        Result result = rpcClient.listOrderSales(appkey);


        LambdaQueryWrapper<Path> query = new LambdaQueryWrapper<Path>()
                .eq(Path::getAppkey, appkey);
        if (!StrUtil.isEmptyIfStr(pathName)) {
            query.like(Path::getName, pathName);
        }
        Page<Path> page = pathService.page(new Page<>(currentPage, pageSize), query);
        if (!StrUtil.isEmptyIfStr(date)) {
            page.getRecords().forEach(path -> {
                //依据日期和路线查询订单
                List<OrderSaleBean> list_orders = orderSaleService.list(new LambdaQueryWrapper<OrderSaleBean>()
                        .eq(OrderSaleBean::getBizDate, date)
                        .eq(OrderSaleBean::getPathName, path.getName())
                        .eq(OrderSaleBean::getAppKey, appkey));

                System.out.println(path.getName() + "订单数::" + list_orders.size());
                //订单金额
                BigDecimal order_money = list_orders.stream()
                        .filter(order -> !StrUtil.isEmptyIfStr(order.getNetAmountWithTax()))
                        .map(order -> new BigDecimal(order.getNetAmountWithTax())) // 将 String 转换为 BigDecimal
                        .reduce(BigDecimal.ZERO, BigDecimal::add); // 使用 reduce 方法求和
                //分拣金额
                BigDecimal sort_order_money = list_orders.stream()
                        .filter(order -> order.getFinishCount() > 0 && !StrUtil.isEmptyIfStr(order.getNetAmountWithTax()))
                        .map(order -> new BigDecimal(order.getNetAmountWithTax())) // 将 String 转换为 BigDecimal
                        .reduce(BigDecimal.ZERO, BigDecimal::add); // 使用 reduce 方法求和
                //下单客户数
                long count_cust = list_orders.stream().map(OrderSaleBean::getSoldToCustName).distinct().count();

                //金额
                path.setOrderMoney(order_money.setScale(2, RoundingMode.DOWN).toPlainString());
                path.setSortMoney(sort_order_money.setScale(2, RoundingMode.DOWN).toPlainString());
                path.setCountCust(count_cust);
                path.setCountOrders(list_orders.size());
            });
        }
        return Result.success(page);
    }

    @GetMapping("listPathOrders")
    public Result listPathOrders(int currentPage, int pageSize, String date, String pathName, String custName, boolean combinSolde) {
        String appkey = LansTools.getUser().getAppkey();
        if (combinSolde) {//按往来单位进行合并
            QueryWrapper<OrderSaleBean> queryWrapper = new QueryWrapper<OrderSaleBean>()
                    .eq("appkey", appkey)
                    .eq("bizDate", date);

            LambdaQueryWrapper<OrderSaleBean> order_query = new LambdaQueryWrapper<OrderSaleBean>()
                    .eq(OrderSaleBean::getAppKey, appkey)
                    .eq(OrderSaleBean::getBizDate, date);


            if (!StrUtil.isEmptyIfStr(pathName)) {
                queryWrapper.like("pathName", pathName);
                order_query.like(OrderSaleBean::getPathName, pathName);

            }
            if (!StrUtil.isEmptyIfStr(custName)) {
                queryWrapper.like("soldToCustName", custName);
                order_query.like(OrderSaleBean::getSoldToCustName, custName);

            }
            queryWrapper.select("DISTINCT soldToCustCode");
            Page<OrderSaleBean> page2 = orderSaleService.page(new Page<>(currentPage, pageSize), queryWrapper);

            List<String> list_soldcustcodes = page2.getRecords().stream().map(OrderSaleBean::getSoldToCustCode).toList();
            if (!list_soldcustcodes.isEmpty()) {
                order_query.in(OrderSaleBean::getSoldToCustCode, list_soldcustcodes);
            }

            List<OrderSaleBean> list_orders = orderSaleService.list(order_query);

            ArrayList<OrderSaleBean> list_result = new ArrayList<>();
            Map<String, List<OrderSaleBean>> map_custcode_list = list_orders.stream().collect(Collectors.groupingBy(OrderSaleBean::getSoldToCustCode));
            for (List<OrderSaleBean> list_custcode : map_custcode_list.values()) {
                OrderSaleBean order_first = list_custcode.get(0);

                BigDecimal bg_total_cout = new BigDecimal("0");//货品数
                BigDecimal bg_total_money = new BigDecimal("0");//订单金额
                BigDecimal bg_total_finish_cout = new BigDecimal("0");//已完成数量
                for (OrderSaleBean order : list_custcode) {
                    bg_total_cout = bg_total_cout.add(new BigDecimal(order.getCount()));
                    if (!StrUtil.isEmptyIfStr(order.getNetAmountWithTax())) {
                        bg_total_money = bg_total_money.add(new BigDecimal(order.getNetAmountWithTax()));
                    }
                    bg_total_finish_cout = bg_total_finish_cout.add(new BigDecimal(order.getFinishCount()));
                }

                order_first.setCode("-");
                order_first.setCount(bg_total_cout.setScale(1, RoundingMode.HALF_UP).intValue());
                order_first.setNetAmountWithTax(bg_total_money.setScale(1, RoundingMode.HALF_UP).toPlainString());
                order_first.setFinishCount(bg_total_finish_cout.setScale(1, RoundingMode.HALF_UP).intValue());
                list_result.add(order_first);
            }

            //进行分组合并--返回
            page2.getRecords().clear();
            page2.getRecords().addAll(list_result);

            return Result.success(page2);
        } else {
            LambdaQueryWrapper<OrderSaleBean> query = new LambdaQueryWrapper<OrderSaleBean>()
                    .eq(OrderSaleBean::getAppKey, appkey)
                    .eq(OrderSaleBean::getBizDate, date);

            if (!StrUtil.isEmptyIfStr(pathName)) {
                query.like(OrderSaleBean::getPathName, pathName);
            }
            if (!StrUtil.isEmptyIfStr(custName)) {
                query.like(OrderSaleBean::getSoldToCustName, custName);
            }

            Page<OrderSaleBean> page = orderSaleService.page(new Page<>(currentPage, pageSize), query);
            return Result.success(page);

        }

    }

    @GetMapping("list")
    public Result list() {
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<Path> query = new LambdaQueryWrapper<Path>()
                .eq(Path::getAppkey, appkey);
        List<Path> list = pathService.list(query);
        return Result.success(list);
    }

    @GetMapping("listCustOrders")
    public Result listCustOrders(int currentPage, int pageSize, String date, long pathId, long driverId, long vehicleId, int placeOrderState) {
        String appkey = LansTools.getUser().getAppkey();

        //将此路线下的所有客户都罗列出来
        LambdaQueryWrapper<CustomerOrg> org_query = new LambdaQueryWrapper<CustomerOrg>()
                .eq(CustomerOrg::getAppkey, appkey)
                .orderByAsc(CustomerOrg::getIndex2);
        if (pathId > 0) { //特定路线
            org_query.eq(CustomerOrg::getPathId, pathId);
            if (placeOrderState == 1) {//有订单
                org_query.exists(" (select 1 from order_sale where " +
                        "soldToCustCode = customer_org.`code` and pathId ={0}   and bizDate = {1})", pathId, date);
            } else if (placeOrderState == 0) {//无订单customerIds
                org_query.notExists(" (select 1 from order_sale where " +
                        "soldToCustCode = customer_org.`code` and pathId ={0}   and bizDate = {1})", pathId, date);
            }
        } else {//全部路线
            if (placeOrderState == 1) {//有订单
                System.out.println("进入到有订单了");
                org_query.exists(" (select 1 from order_sale where " +
                        "soldToCustCode = customer_org.`code`  and bizDate = {0})", date);
            } else if (placeOrderState == 0) {//无订单
                org_query.notExists(" (select 1 from order_sale where " +
                        "soldToCustCode = customer_org.`code`  and bizDate = {0})", date);
            }
        }

        if (vehicleId > 0) { //车辆
            org_query.eq(CustomerOrg::getVehicleId, vehicleId);
        }
        if (driverId > 0) { //司机
            org_query.exists("(select 1 from vehicle where customer_org.`vehicleId` =vehicle.`id` and vehicle.`driverId`={0} )", driverId);

        }
        Page<CustomerOrg> page = customerOrgService.page(new Page<>(currentPage, pageSize), org_query);
        page.getRecords().forEach(org -> {
            //获取司机名称
            if (org.getVehicleId() != null && org.getVehicleId() > 0) {
                //获取车辆
                Vehicle vehicle = vehicleService.getById(org.getVehicleId());
                org.setNumberPlate(vehicle.getNumberPlate());
                //获取司机
                User user = userService.getById(vehicle.getDriverId());
                if (user != null) {
                    org.setDriverName(user.getNickname());
                    org.setDriverId(user.getId());
                }
            }
            //设置路线名称
            Path path = pathService.getById(org.getPathId());
            if (path != null) {
                org.setPathName(path.getName());
                //依据路线获取当前路线上的车联与司机


            }


            //依据客户查询单据
            LambdaQueryWrapper<OrderSaleBean> query_order = new LambdaQueryWrapper<OrderSaleBean>()
                    .eq(OrderSaleBean::getAppKey, appkey)
                    .eq(OrderSaleBean::getBizDate, date)
                    .eq(OrderSaleBean::getSoldToCustCode, org.getCode());
            if (pathId > 0) {
                query_order.eq(OrderSaleBean::getPathId, pathId);
            }
            List<OrderSaleBean> list_orders = orderSaleService.list(query_order);

            //获取司机名称
            //org.setDriverName(null);
//            org.setVehicleId( null);
//            if (!list_orders.isEmpty()){
//                OrderSaleBean order_first = list_orders.get(0);
//                //车辆
//                Vehicle vehicle = vehicleService.getById(order_first.getVehicleId());
//                if (vehicle != null){
//                    org.setVehicleId(vehicle.getId());
//                    //司机
//                    User driver = userService.getById(vehicle.getDriverId());
//                    if (driver != null){
//                        org.setDriverName(driver.getNickname());
//
//                    }
//                }
//
//
//            }


            //订单金额
            BigDecimal order_money = list_orders.stream()
                    .filter(order -> !StrUtil.isEmptyIfStr(order.getNetAmountWithTax()))
                    .map(order -> new BigDecimal(order.getNetAmountWithTax())) // 将 String 转换为 BigDecimal
                    .reduce(BigDecimal.ZERO, BigDecimal::add); // 使用 reduce 方法求和
            //分拣金额
            BigDecimal sort_order_money = list_orders.stream()
                    .filter(order -> order.getFinishCount() > 0 && !StrUtil.isEmptyIfStr(order.getNetAmountWithTax()))
                    .map(order -> new BigDecimal(order.getNetAmountWithTax())) // 将 String 转换为 BigDecimal
                    .reduce(BigDecimal.ZERO, BigDecimal::add); // 使用 reduce 方法求和
            //下单数量--有多少个品种
            long count_goods = 0;
            List<Long> list_orderIds = list_orders.stream().map(OrderSaleBean::getId).toList();
            if (!list_orderIds.isEmpty()) {
                List<OrderItemSaleBean> list_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().in(OrderItemSaleBean::getOrderId, list_orderIds));
                if (!list_items.isEmpty()) {
                    count_goods = list_items.stream().map(OrderItemSaleBean::getProductCode).distinct().count();
                }
            }

            org.setOrderMoney(order_money.setScale(2, RoundingMode.DOWN).toPlainString());
            org.setSortMoney(sort_order_money.setScale(2, RoundingMode.DOWN).toPlainString());
            org.setCountOrders(list_orders.size());
            org.setCountGoods(count_goods);


        });

        return Result.success(page);


    }
}
