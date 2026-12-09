package com.lsg.yongyou.controller;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.CustomerOrg;
import com.lsg.yongyou.bean.OrderSaleBean;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.bean.Vehicle;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("vehicle")
public class VehiCleController {
    @Autowired
    VehicleService vehicleService;
    @Autowired
    UserService userService;
    @Autowired
    PathService pathService;
    @Autowired
    CustomerOrgService customerOrgService;
    @Autowired
    OrderSaleService orderSaleService;


    @GetMapping("list")
    public Result list(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<Vehicle> queryWrapper = new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getAppKey, appkey);
        Page<Vehicle> page = vehicleService.page(new Page<>(currentPage, pageSize), queryWrapper);
        page.getRecords().forEach(item -> {
            if (!StrUtil.isEmptyIfStr(item.getPathId())) {
                item.setPathName(pathService.getById(item.getPathId()).getName());
            }
            //查找属于此车辆的司机---从往来单位找
            List<CustomerOrg> list_cusomters = customerOrgService.list(new LambdaQueryWrapper<CustomerOrg>()
                    .eq(CustomerOrg::getVehicleId, item.getId()));
            if (!list_cusomters.isEmpty()) {

                //2.获取客户信息
                String customerIds = list_cusomters.stream().map(customer -> customer.getId() + "").collect(Collectors.joining(","));
                String customerNames = customerOrgService.list(new LambdaQueryWrapper<CustomerOrg>().inSql(CustomerOrg::getId, customerIds))
                        .stream().map(CustomerOrg::getName).collect(Collectors.joining(";"));
                item.setCustomerIds(customerIds);
                item.setCustomerNames(customerNames);

            }
            //1.获取司机信息
            if (item.getDriverId() != null && item.getDriverId() > 0) {
                User driver = userService.getById(item.getDriverId());
                if (driver != null) {
                    item.setDriverName(driver.getNickname());
                }
            }

//            if (item.getDriverId() != null){
//                 item.setDriverName(userService.getById(item.getDriverId()).getNickname());
//             }
//             if (!StrUtil.isEmptyIfStr(item.getCustomerIds())){
//                 String customerNames = customerOrgService.list(new LambdaQueryWrapper<CustomerOrg>().inSql(CustomerOrg::getId, item.getCustomerIds()))
//                         .stream().map(CustomerOrg::getName).collect(Collectors.joining(";"));
//                 item.setCustomerNames(customerNames);
//             }
        });
        return Result.success(page);
    }

    @GetMapping("list2")
    public Result list2() {
        String orgId = LansTools.getUser().getAppkey();
        List<Vehicle> list = vehicleService.list(new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getAppKey, orgId));
        return Result.success(list);
    }


    @PostMapping("saveOrUpdate")
    @Transactional(rollbackFor = Exception.class)
    public Result saveOrUpdate(@RequestBody Vehicle bean) {
        String appkey = LansTools.getUser().getAppkey();
        //车牌号不能重复
        List<Vehicle> list = vehicleService.list(new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getAppKey, appkey).eq(Vehicle::getNumberPlate, bean.getNumberPlate()));
        if (!list.isEmpty()) {
            if (!Objects.equals(list.get(0).getId(), bean.getId())) {
                return Result.error("当前车牌号已存在,请重新输入");
            }
        }
        List<CustomerOrg> list_customers_new = new ArrayList<>();
        List<String> list_customerCodes_new = new ArrayList<>();
        if (!StrUtil.isEmptyIfStr(bean.getCustomerIds())) {
            list_customers_new = customerOrgService.list(new LambdaQueryWrapper<CustomerOrg>().inSql(CustomerOrg::getId, bean.getCustomerIds()));
            list_customerCodes_new = list_customers_new.stream().map(CustomerOrg::getCode).toList();
        }

        //1.如果是更新---那么进行判断--是否有去掉的可可
        if (bean.getId() != null && bean.getId() > 0) {
            Vehicle vehicle_local = vehicleService.getById(bean.getId());
            //1.判断路客户群体是否改变了
            List<CustomerOrg> list_customers_local = customerOrgService.list(new LambdaQueryWrapper<CustomerOrg>().eq(CustomerOrg::getVehicleId, vehicle_local.getId()));
            List<String> list_customerCodes_local = list_customers_local.stream().map(CustomerOrg::getCode).toList();

            //1.将去掉的取出来
            List<String> finalList_customerCodes_new = list_customerCodes_new;
            List<String> list_customerCodes_remove = list_customerCodes_local.stream().filter(customerId -> !finalList_customerCodes_new.contains(customerId)).toList();
            //3.将去掉的客户涉及到的订单置空---未完成开始的订单
            if (!list_customerCodes_remove.isEmpty()) {
                boolean update = orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>()
                        .set(OrderSaleBean::getDriverId, null)
                        .set(OrderSaleBean::getDriverName, null)
                        .set(OrderSaleBean::getVehicleId, null)
                        .set(OrderSaleBean::getNumberPlate, null)
                        .eq(OrderSaleBean::getFinishCount, 0)
                        .eq(OrderSaleBean::getAppKey, appkey)
                        .in(OrderSaleBean::getSoldToCustCode, list_customerCodes_remove));

                boolean update1 = customerOrgService.update(new LambdaUpdateWrapper<CustomerOrg>()
                        .set(CustomerOrg::getVehicleId, null)
                        .eq(CustomerOrg::getAppkey, appkey)
                        .in(CustomerOrg::getCode, list_customerCodes_remove));
            }
        }
        //2.保存更改车辆信息
        bean.setAppKey(appkey);
        vehicleService.saveOrUpdate(bean);

        if (!StrUtil.isEmptyIfStr(bean.getCustomerIds())) {
            String driverName = null;
            if (bean.getDriverId() != null && bean.getDriverId() > 0) {
                User user = userService.getById(bean.getDriverId());
                if (user != null) {
                    driverName = user.getNickname();
                }
            }
            //3.新订单进行处理
            boolean update = orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>()
                    .set(OrderSaleBean::getDriverId, bean.getDriverId())
                    .set(OrderSaleBean::getDriverName, driverName)
                    .set(OrderSaleBean::getVehicleId, bean.getId())
                    .set(OrderSaleBean::getNumberPlate, bean.getNumberPlate())
                    .eq(OrderSaleBean::getAppKey, appkey)
                    .eq(OrderSaleBean::getFinishCount, 0)
                    .in(OrderSaleBean::getSoldToCustCode, list_customerCodes_new));


            //4.将车辆信息绑定到往来单位上
            boolean update1 = customerOrgService.update(new LambdaUpdateWrapper<CustomerOrg>()
                    .set(CustomerOrg::getVehicleId, bean.getId())
                    .inSql(CustomerOrg::getId, bean.getCustomerIds()));
        }





        return Result.success();
    }
}
