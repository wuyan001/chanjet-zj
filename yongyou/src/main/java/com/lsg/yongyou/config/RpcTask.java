package com.lsg.yongyou.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.OrderSaleBean;
import com.lsg.yongyou.bean.SystemSettingBean;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.OrderSaleService;
import com.lsg.yongyou.service.SystemSettingService;
import com.lsg.yongyou.service.UserService;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class RpcTask {
    @Autowired
    UserService userService;
    @Autowired
    RpcClient rpcClient;
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    SystemSettingService systemSettingService;

    /**
     * 下面两个方法---只需要在5001上开即可
     * 其他端口上不需要
     */

    /**
     * 单据同步任务
     * 1.每日凌晨3点执行一次
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void listSaledOrder() {
        //1.将所有机构的管理员列举出来
        List<User> list_admins = userService.listAllAdmin();
        //每家都要进行同步
        list_admins.forEach(userAdmin -> {
            Result result = rpcClient.listOrderSales(userAdmin.getAppkey());
            if (result.getCode() != 200) {
                System.out.println("同步失败:" + result.getMsg());
            }
        });

    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void listPurchaseOrder() {
        //1.将所有机构的管理员列举出来
        List<User> list_admins = userService.listAllAdmin();
        //每家都要进行同步
        list_admins.forEach(userAdmin -> {
            Result result = rpcClient.listOrderPurchases(userAdmin.getAppkey());
            if (result.getCode() != 200) {
                System.out.println("同步失败:" + result.getMsg());
            }
        });

    }

    //每隔30分钟执行一次
    @Scheduled(cron = "0 */30 * * * ?")
    @Async("cachedExecutorService")
    public void pushOrderSaleToChanjet() {
        System.out.println("开始执行定时推送任务::" + DateUtils.get_hms());

        LocalDate local_today = LocalDate.now();
        LocalDate local_yestoday = local_today.plusDays(-1);
        LocalDate local_tomorrow = local_today.plusDays(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String startDate = local_yestoday.format(formatter);
        String endDate = local_tomorrow.format(formatter);


        //1.先将不需要自动同步的机构选择出来
        List<String> list_no_auto_appKey = systemSettingService.list(new LambdaQueryWrapper<SystemSettingBean>()
                .eq(SystemSettingBean::isAutoSyncOrder, false)).stream().map(SystemSettingBean::getAppKey).toList();


        //1.将所有上传失败的单据筛选出来---昨天到今天的
        List<OrderSaleBean> list = orderSaleService.list(new LambdaQueryWrapper<OrderSaleBean>()
                .apply("finishCount >= count")
                .ge(OrderSaleBean::getBizDate, startDate)
                .le(OrderSaleBean::getBizDate, endDate)
                .eq(OrderSaleBean::isSynced, false)
                .le(OrderSaleBean::getRetryCount, 3)); //重试2次(第一次上传也算)
        list.forEach(orderSaleBean -> {
            if (!list_no_auto_appKey.contains(orderSaleBean.getAppKey())) {  //如果不包含,才需要进行自动同步
                User user_admin = userService.getAdminByAppKey(orderSaleBean.getAppKey());
                rpcClient.pushOrder(user_admin, orderSaleBean.getId());
            }
        });
    }


}






























