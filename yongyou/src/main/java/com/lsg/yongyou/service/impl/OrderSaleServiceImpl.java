package com.lsg.yongyou.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.mapper.OrderSaleMapper;
import com.lsg.yongyou.utils.WeightCheckUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author HP
 * @description 针对表【order_xiaoshou】的数据库操作Service实现
 * @createDate 2025-05-26 15:10:32
 */
@Service
public class OrderSaleServiceImpl extends ServiceImpl<OrderSaleMapper, OrderSaleBean>
        implements OrderSaleService {
    OrderSaleMapper orderSaleMapper;

    @Autowired
    CustomerOrgService customerOrgService;
    @Autowired
    private VehicleService vehicleService;
    @Autowired
    private UserService userService;
    @Autowired
    OrderItemSaleService orderItemSaleService;

    @Override
    public OrderSaleBean getOriOrderByOtherKey(long otherKey, String appKey) {
        OrderSaleBean orderSaleBean = getOneOpt(new LambdaQueryWrapper<OrderSaleBean>().eq(OrderSaleBean::getOtherKey, otherKey)
                .eq(OrderSaleBean::getAppKey, appKey)
                .isNull(OrderSaleBean::getPid)
//                .isNull(OrderSaleBean::getSplitOrderTime)
        )//查找原始的单据
                .orElse(null);

        return orderSaleBean;
    }



    @Override
    public void handlerWeightCountAndPath(OrderSaleBean newOrder, String appKey) {
//        List<OrderItemSaleBean> list_items = newOrder.getList_items();
        //计算称重的个数
//        long count_weight = list_items.stream().filter(item -> WeightCheckUtils.isWeightGoods(item.getTransUomName())).count();


//        long count_weight = list_items.stream().filter(OrderItemSaleBean::isWeigh).count();
//        newOrder.setCountWeight(count_weight + "");
//        //计算非称重的个数
//        long count_no_weight = list_items.size() - count_weight;
//        newOrder.setCountNoWeight(count_no_weight + "");

        CustomerOrg customerCustomerOrgPath = customerOrgService.queryPahtAttrByCode(appKey, newOrder.getSoldToCustCode());
        String pathName = "";
        if (customerCustomerOrgPath != null) {
            pathName = customerCustomerOrgPath.getPathName();
            newOrder.setPathName(pathName);
            if (customerCustomerOrgPath.getPathName() != null) {
                newOrder.setPathId(customerCustomerOrgPath.getPathId());
            }
            newOrder.setIndex2(customerCustomerOrgPath.getIndex2());
        } else {
            newOrder.setIndex2(0L);
        }
    }

    @Override
    public void handlerVehicleAndDriver(OrderSaleBean order, String appKey) {
        if (!StrUtil.isEmptyIfStr(order.getSoldToCustCode())) {
            //依据客户编码查询车辆和司机
            CustomerOrg customerOrg = customerOrgService.getOneOpt(new LambdaQueryWrapper<CustomerOrg>()
                    .eq(CustomerOrg::getAppkey, appKey)
                    .eq(CustomerOrg::getCode, order.getSoldToCustCode())).orElse(null);
            if (customerOrg != null) {
                if (customerOrg.getVehicleId() != null && customerOrg.getVehicleId() > 0) {
                    Vehicle vehicle = vehicleService.getById(customerOrg.getVehicleId());
                    order.setVehicleId(customerOrg.getVehicleId());
                    order.setNumberPlate(vehicle.getNumberPlate());

                    if (vehicle.getDriverId() != null && vehicle.getDriverId() > 0) {
                        User user = userService.getById(vehicle.getDriverId());
                        order.setDriverId(vehicle.getDriverId());
                        order.setDriverName(user.getNickname());
                    }
                }
            }
        }
    }

    @Override
    public void addOrderSalePushFailRetryCount(long orderId) {
        boolean update = update(new LambdaUpdateWrapper<OrderSaleBean>().eq(OrderSaleBean::getId, orderId)
                .set(OrderSaleBean::isSynced,0)
                .setSql("retryCount = retryCount+1"));
    }
}




