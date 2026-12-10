package com.lsg.yongyou.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.config.RoleTag;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
@RequestMapping("org")
public class OrgController {
    @Autowired
    CustomerOrgService customerOrgService;

    @Autowired
    RpcClient rpcClient;
    @Autowired
    PathService pathService;
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @Autowired
    UserService userService;
    /**
     * 修改往来单位---查看是否重新绑定了路线
     */
    @PostMapping("update")
    @Transactional(rollbackFor = Exception.class)
    public Result update(@RequestBody CustomerOrg customerOrg) {
        String appkey = LansTools.getUser().getAppkey();
        CustomerOrg customer_Customer_Org_local = customerOrgService.getById(customerOrg.getId());

        //1.账号不能重复
        List<User> list_account_user = userService.lambdaQuery().eq(User::getUsername, customerOrg.getAccount()).list();
        if (!list_account_user.isEmpty()){
            return  Result.error("当前账号已注册,请修改账号!");
        }


        //查看路线是否变化了--路线发生了变化
        if (!Objects.equals(customerOrg.getPathId(), customer_Customer_Org_local.getPathId())){
            //1.查询出订单
            List<OrderSaleBean> list_orders = orderSaleService.list(new LambdaQueryWrapper<OrderSaleBean>()
                    .eq(OrderSaleBean::getAppKey, appkey)
                    .eq(OrderSaleBean::getSoldToCustCode, customerOrg.getCode())
                    .apply("finishCount < count"));

            //转出orderid来
            List<Long> list_orderIds = list_orders.stream().map(OrderSaleBean::getId).toList();
            if (!list_orderIds.isEmpty()) {
                //路线更改后----车辆司机也更改
                boolean update = orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>()
                        .set(OrderSaleBean::getPathName, customerOrg.getPathName())
                        .set(OrderSaleBean::getPathId, customerOrg.getPathId())
                        .set(OrderSaleBean::getDriverId, null)
                        .set(OrderSaleBean::getVehicleId, null)
                        .set(OrderSaleBean::getDriverName, null)
                        .set(OrderSaleBean::getNumberPlate, null)
                        .eq(OrderSaleBean::getSoldToCustCode, customerOrg.getCode())
                        .in(OrderSaleBean::getId, list_orderIds));

                //2.更新orderitem
                boolean update1 = orderItemSaleService.update(new LambdaUpdateWrapper<OrderItemSaleBean>()
                                .in(OrderItemSaleBean::getOrderId, list_orderIds)
                                .set(OrderItemSaleBean::getPathName, customerOrg.getPathName())
//                        .set(OrderItemSaleBean::getIndex2,0)
                );
            }
        }
        customerOrgService.updateById(customerOrg);

        //--先判断账号是否是空---是空就过滤掉
        if (!StrUtil.isEmptyIfStr(customerOrg.getAccount())){
            //uid进行绑定
            if (customerOrg.getUid() != null){
                //查找到user
                User user = userService.getById(customerOrg.getUid());
                user.setUsername(customerOrg.getAccount());
                user.setUsername(customerOrg.getPassword());
                user.setNickname(customerOrg.getName());
                userService.updateById(user);
            }else{
                //查找管理员
                User user_admin = userService.getAdminByAppKey(appkey);
                //进行拷贝
                User user_customer = new User();
                BeanUtils.copyProperties(user_admin,user_customer,"id","roles");
                user_customer.setUsername(customerOrg.getAccount());
                user_customer.setPassword(customerOrg.getPassword());
                user_customer.setNickname(customerOrg.getName());
                user_customer.setRoles(RoleTag.ROLE_CUSTOMER);
                //进行保存
                userService.save(user_customer);

                //给org反写uid
                customerOrg.setUid(Long.valueOf(user_customer.getId()));
                customerOrgService.updateById(customerOrg);
            }
        }

        return Result.success(customerOrg);
    }
    @GetMapping("list")
    public Result list(int currentPage, int pageSize, String orgname, String orgpath) {
        String appkey = LansTools.getUser().getAppkey();
//        Result result_org_rpc = rpcClient.requestOrg(orgId,1,1);
        LambdaQueryWrapper<CustomerOrg> queryWrapper = new LambdaQueryWrapper<CustomerOrg>().eq(CustomerOrg::getAppkey, appkey);
        if (!StrUtil.isEmptyIfStr(orgname)) {
            queryWrapper.like(CustomerOrg::getName, orgname);
        }
        if (!StrUtil.isEmptyIfStr(orgpath)) {
            Path path = pathService.getOneOpt(new LambdaQueryWrapper<Path>().eq(Path::getName, orgpath)).orElse(null);
            if (path == null) {
                queryWrapper.eq(CustomerOrg::getPathId, -1);
            } else {
                queryWrapper.eq(CustomerOrg::getPathId, path.getId());
            }
        }
        Page<CustomerOrg> page = customerOrgService.page(new Page<>(currentPage, pageSize), queryWrapper);
        page.getRecords().forEach(item -> {
            Path path = pathService.getById(item.getPathId());
            if (path != null) {
                item.setPathName(path.getName());
            }
            //查找账号密码
            if (item.getUid() != null){
                User user = userService.getById(item.getUid());
                item.setAccount(user.getUsername());
                item.setPassword(user.getPassword());
            }

        });
        return Result.success(page);
    }

    @GetMapping("syncRemoteOrg")
    public Result syncRemoteOrg(){
        String orgId = LansTools.getUser().getAppkey();
        Result result_org_rpc = rpcClient.requestOrg(orgId,1,1);
        return result_org_rpc;
    }

    /**
     * 从路线上解绑客户
     */
    @GetMapping("unBindPath")
    @Transactional(rollbackFor = Exception.class)
    public Result unBindPath(long orgId) {
        String appkey = LansTools.getUser().getAppkey();
        //更新订单上数据---解绑了
        CustomerOrg customer_Customer_Org_local = customerOrgService.getById(orgId);
        //1.查询对应的订单------修改单据上线路名称,pathid和index2---只修改现有的框号即可--没有分拣的
        List<OrderSaleBean> list_orders = orderSaleService.list(new LambdaQueryWrapper<OrderSaleBean>()
                .eq(OrderSaleBean::getAppKey, appkey)
                .eq(OrderSaleBean::getSoldToCustCode, customer_Customer_Org_local.getCode())
                .apply("finishCount < count"));
        List<Long> list_order_ids = list_orders.stream().map(OrderSaleBean::getId).toList();

        //2.修改详单上的序号
        orderItemSaleService.update(new LambdaUpdateWrapper<OrderItemSaleBean>()
                .in(OrderItemSaleBean::getOrderId, list_order_ids)
                .set(OrderItemSaleBean::getPathName, null)
                .set(OrderItemSaleBean::getIndex2, 0));
        //3.修改订单
        orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>()
                .in(OrderSaleBean::getId, list_order_ids)
                .set(OrderSaleBean::getPathName, null)
                .set(OrderSaleBean::getIndex2, 0)
                .set(OrderSaleBean::getPathId, null));


        //4.更新单位上的关于路线的信息
        boolean update = customerOrgService.update(new LambdaUpdateWrapper<CustomerOrg>()
                .set(CustomerOrg::getPathId, null)
                .set(CustomerOrg::getIndex2, 0)
                .eq(CustomerOrg::getId, orgId));
        return Result.success();
    }

    @GetMapping("listByIds")
    public Result listByIds(String orgIds) {
        if (StrUtil.isEmptyIfStr(orgIds)) {
            return Result.error("发生错误:没有查到往来单位");
        }
        List<CustomerOrg> list = customerOrgService.list(new LambdaQueryWrapper<CustomerOrg>()
                .inSql(CustomerOrg::getId, orgIds)
                .orderByAsc(CustomerOrg::getIndex2));
        return Result.success(list);
    }

    /**
     * 更新客户序号
     */
    @PostMapping("updateOrgIndex")
    @Transactional(rollbackFor = Exception.class)
    public Result updateOrgIndex(@RequestBody List<CustomerOrg> list_customerCustomerOrg) {
        String appkey = LansTools.getUser().getAppkey();
        list_customerCustomerOrg.forEach(org -> {
            //查询旧的org
            CustomerOrg customer_Customer_Org_local = customerOrgService.getById(org.getId());
            //如果以前没有序号---那么现在绑定序号---有变化---每次都更新一下算了-不需要特别针对
//            if (org_local == null || !org_local.getPathId().equals(org.getPathId())) {
            //1.查询对应的订单------修改单据上线路名称,pathid和index2---只修改现有的框号即可--没有分拣的
            List<OrderSaleBean> list_orders = orderSaleService.list(new LambdaQueryWrapper<OrderSaleBean>()
                    .eq(OrderSaleBean::getAppKey, appkey)
                    .eq(OrderSaleBean::getSoldToCustCode, org.getCode())
                    .apply("finishCount < count"));
            List<Long> list_order_ids = list_orders.stream().map(OrderSaleBean::getId).toList();

            if (!list_order_ids.isEmpty()){
                //2.修改详单上的序号
                orderItemSaleService.update(new LambdaUpdateWrapper<OrderItemSaleBean>()
                        .in(OrderItemSaleBean::getOrderId, list_order_ids)
                        .set(OrderItemSaleBean::getIndex2, org.getIndex2()));
                //3.修改订单
                orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>()
                        .set(OrderSaleBean::getIndex2, org.getIndex2())
                        .in(OrderSaleBean::getId, list_order_ids));
            }

//            }

            //4.修改机构上数据
            customerOrgService.update(new LambdaUpdateWrapper<CustomerOrg>()
                    .set(CustomerOrg::getIndex2, org.getIndex2())
                    .eq(CustomerOrg::getId, org.getId()));
        });
        return Result.success();
    }


    @GetMapping("listByPathId")
    public Result listByPathId(long pathId){
        List<CustomerOrg> list = customerOrgService.list(new LambdaQueryWrapper<CustomerOrg>().eq(CustomerOrg::getPathId, pathId));
        return Result.success(list);
    }

    /**
     * 按关键字搜索客户（供 Web 端和 Android 端手工建单选客户使用）
     */
    @GetMapping("search")
    public Result search(@RequestParam(required = false) String keyword,
                         @RequestParam(defaultValue = "50") int limit) {
        String appkey = LansTools.getUser().getAppkey();
        int safeLimit = Math.min(Math.max(limit, 1), 200);
        LambdaQueryWrapper<CustomerOrg> queryWrapper = new LambdaQueryWrapper<CustomerOrg>()
                .eq(CustomerOrg::getAppkey, appkey)
                .and(w -> w.ne(CustomerOrg::getPartnerTypeName, "供应商")
                        .or().isNull(CustomerOrg::getPartnerTypeName))
                .orderByAsc(CustomerOrg::getCode);
        if (!StrUtil.isEmptyIfStr(keyword)) {
            String kw = keyword.trim();
            queryWrapper.and(w -> w.like(CustomerOrg::getName, kw)
                    .or().like(CustomerOrg::getCode, kw));
        }
        Page<CustomerOrg> page = customerOrgService.page(new Page<>(1, safeLimit), queryWrapper);
        return Result.success(page.getRecords());
    }
}
