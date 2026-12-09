package com.lsg.yongyou.controller.mobile;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.dto.GoodsCollectPojo;
import com.lsg.yongyou.dto.OptionsBean;
import com.lsg.yongyou.hooks.SortHookService;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequestMapping("mordersale/goods")
@RestController
public class MGoodsController {
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    RpcClient rpcClient;
    @Autowired
    CustomerOrgService customerOrgService;
    @Autowired
    PathService pathService;
    @Autowired
    SystemSettingService systemSettingService;


    @Autowired
    SortHookService sortHookService;
    @Autowired
    private StorageService storageService;
    @Autowired
    private OrderItemSaleDetailService orderItemSaleDetailService;


    @PostMapping("list")
    public Result list(@RequestParam(value = "refreshRemote", required = false, defaultValue = "true") boolean refreshRemote, @RequestBody OptionsBean optionsBean) {
        String appkey = LansTools.getUser().getAppkey();


        //远程同步好业财单据
        Result result_orders_rpc = Result.success();
        if (refreshRemote) {
            result_orders_rpc = rpcClient.listOrderSales(appkey);
        }

        String bizDate = optionsBean.getBizDate();
        LambdaQueryWrapper<OrderItemSaleBean> queryWrapper = new LambdaQueryWrapper<OrderItemSaleBean>()
                .eq(OrderItemSaleBean::getAppKey, appkey);
//                .eq(OrderItemSaleBean::getBizDate, optionsBean.getBizDate());


        if (!StrUtil.isEmptyIfStr(bizDate)) {
            queryWrapper.eq(OrderItemSaleBean::getBizDate, optionsBean.getBizDate());
        } else {
            //如果是"",那么获取的就是所有未完成的单据
            queryWrapper.isNull(OrderItemSaleBean::getFinishTime);
        }


        //路线
        if (!optionsBean.getPath().contains("全部")) {
            queryWrapper.eq(OrderItemSaleBean::getPathName, optionsBean.getPath());
        }


        int sortState_int = 0;//1:未开始   2:分拣中   3:已分拣
        //分拣状态
        if (!optionsBean.getSortState().contains("全部")) {
            String sortSate = optionsBean.getSortState();
            if (sortSate.equals("未开始")) {
                sortState_int = 1;
            } else if (sortSate.equals("分拣中")) {
                sortState_int = 2;
            } else if (sortSate.equals("已分拣")) {
                sortState_int = 3;
            }
        }


        //标品/非标品
        if (!optionsBean.getBp().contains("全部")) {
            queryWrapper.apply("isWeigh={0}", !"标品".equals(optionsBean.getBp()));//标品是不称重的
//           queryWrapper.eq(OrderItemSaleBean::isWeigh,!optionsBean.getBp().equals("标品")); //标品是不称重的
        }
        //往来单位名称
        if (!optionsBean.getCustomerName().contains("全部")) {
            queryWrapper.like(OrderItemSaleBean::getSoldToCustName, optionsBean.getCustomerName());
        }


//        List<OrderItemSaleBean> list_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>()
//                .eq(OrderItemSaleBean::getAppKey, appkey)
//                .eq(OrderItemSaleBean::getBizDate, optionsBean.getBizDate()));


        List<OrderItemSaleBean> list_items = orderItemSaleService.list(queryWrapper);

        //同一个货品进行合并
        Map<String, List<OrderItemSaleBean>> map_productCode_list = list_items.stream().collect(Collectors.groupingBy(OrderItemSaleBean::getProductCode));
        ArrayList<GoodsCollectPojo> list_result = new ArrayList<>();
        //使用for方式遍历
        for (List<OrderItemSaleBean> list_goods2 : map_productCode_list.values()) {

            //再以同一个单位的进行区分
            Map<String, List<OrderItemSaleBean>> map_goods_unit = list_goods2.stream().collect(Collectors.groupingBy(OrderItemSaleBean::getTransUomName));
            for (List<OrderItemSaleBean> list_goods3 : map_goods_unit.values()) {
                OrderItemSaleBean item_first = list_goods3.get(0);

                //依据分拣状态进行过滤
                if (sortState_int == 1) {//未开始
                    //判断是不是都未开始呢
                    long count_finished = list_goods3.stream().filter(item -> !StrUtil.isEmptyIfStr(item.getFinishTime())).count();
                    if (count_finished > 0) {
                        continue;
                    }
                } else if (sortState_int == 2) {//分拣中
                    //查询已完成的个数
                    long count_finished = list_goods3.stream().filter(item -> !StrUtil.isEmptyIfStr(item.getFinishTime())).count();
                    if (count_finished == 0 || count_finished == list_goods3.size()) {
                        continue;
                    }
                } else if (sortState_int == 3) {//已分拣
                    long count_finished = list_goods3.stream().filter(item -> !StrUtil.isEmptyIfStr(item.getFinishTime())).count();
                    if (count_finished != list_goods3.size()) {
                        continue;
                    }
                }

//                String unit = "";
//                if (item_first.isPigFlag()){ //如果是白条--就用2????
//                    unit = item_first.getTrans2UomName();
//                }else{
//                    unit = item_first.getTransUomName();
//                }


                String unit = item_first.getTransUomName();


                //计算总重量
                BigDecimal bg_totalQty = new BigDecimal("0"); //总订货量
                String title_orderCount_info = "";
                String title_orderSort_info = "";
                for (OrderItemSaleBean item : list_goods3) {
//                    if (item.isPigFlag()) {
//                        bg_totalQty = bg_totalQty.add(item.getTrans2Qty());
//                    } else {
//                        bg_totalQty = bg_totalQty.add(item.getTransQty());
//                    }

                    bg_totalQty = bg_totalQty.add(item.getTransQty());
                }
                //任务标题
                title_orderCount_info = bg_totalQty.toPlainString() + unit;

                GoodsCollectPojo pojo = new GoodsCollectPojo();
                pojo.setProductName(item_first.getProductName());//货品名称
                pojo.setProductCode(item_first.getProductCode());//货品编码
                pojo.setJp(item_first.getJp());//简拼
//                pojo.setPigFlag(item_first.isPigFlag());
                pojo.setLotCtrl(item_first.isLotCtrl());
                pojo.setCutProduct(item_first.isCutProduct());
                pojo.setOrderCountTitle(title_orderCount_info);
                pojo.setWarehouseName(item_first.getWarehouseName());
                pojo.setGoodsCategory(item_first.getGoodsCategory());
                pojo.setSortCountTitle(title_orderSort_info);
                pojo.setBizDate(item_first.getBizDate());//当前请求的日期
//            long total_customer = list_goods2.stream().map(item -> item.getSoldToCustCode()).count();//总的客户数
                long total_customer = list_goods3.size();//总的客户数
                long total_sort_customer = list_goods3.stream().filter(item -> !StrUtil.isEmptyIfStr(item.getFinishTime())).count();//已分拣的客户数
                pojo.setTotalCustomer(total_customer);//总的客户数
                pojo.setTotalSortCustomer(total_sort_customer);//已分拣的客户数
                pojo.setUnit(unit);//单位
                pojo.setList_items(list_goods3);//具体的详单数
                list_result.add(pojo);
            }


        }
        ;
        return Result.success(list_result, result_orders_rpc.getMsg());
    }

    @GetMapping("list_goods_detail")
//    public Result list_goods_detail(String bizDate,String productCode){
    public Result list_goods_detail(String list_item_ids) {
//        String appkey = LansTools.getUser().getAppkey();
//        List<OrderItemSaleBean> list = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>()
//                .eq(OrderItemSaleBean::getAppKey, appkey)
//                .eq(OrderItemSaleBean::getBizDate, bizDate)
//                .eq(OrderItemSaleBean::getProductCode, productCode));

        //这里都是同一个货品----如果是同一个客户---是可以合并的---但是不应当合并--和详单是一一对应的--所以不能合并
        if (StrUtil.isEmptyIfStr(list_item_ids)) {
            return Result.success();
        } else {
            List<OrderItemSaleBean> list = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>()
                    .inSql(OrderItemSaleBean::getId, list_item_ids));

            if (list.isEmpty()){
                return Result.error("找不到原始详单,请刷新重试!");
            }


            //移动端需要打印---所以这里需要使用订单
            List<Long> list_orderId = list.stream().map(OrderItemSaleBean::getOrderId).distinct().toList();


            List<OrderSaleBean> list_orders = orderSaleService.list(new LambdaQueryWrapper<OrderSaleBean>().in(OrderSaleBean::getId, list_orderId));
            Map<Long, OrderSaleBean> map_orderId_order = list_orders.stream().collect(Collectors.toMap(OrderSaleBean::getId, item -> item));

            list.forEach(item -> {
                OrderSaleBean order = map_orderId_order.get(item.getOrderId());
                item.setOrderSale(order);

            });

            return Result.success(list);
        }

    }

    /**
     * 一键分拣---一个货品一个单子
     */
    @PostMapping("/quickSort")
    @Transactional(rollbackFor = Exception.class)
    public Result quickSort(@RequestBody List<OrderItemSaleBean> list) {


        Result result = sortHookService.quickSort(list);
        return result;

//        //1.先保证提交的数据都是未分拣的
//        List<OrderItemSaleBean> list_finish = list.stream().filter(item -> !StrUtil.isEmptyIfStr(item.getFinishTime())).toList();
//        if (!list_finish.isEmpty()){
//            return  Result.error(list_finish.get(0).getProductName()+"已分拣,请刷新后重试");
//        }
//
//
//        //1.都是未分拣的
//        for (OrderItemSaleBean item : list) {
//            OrderItemSaleBean item_local = orderItemSaleService.getById(item.getId());
//                //如果是空,就是未提交可以一键分拣
//                if (item_local.isWeigh()) { //如果是称重的(包含了双单位)
//                   //称重的----如果是多单位---需要进行转换
//                    item.setActualWeight(item.getVAvailSalesBaseQty());
//                } else {
//                    item.setActualQuantity(item.getTransQty().toPlainString());
//                }
//                item_local = updateLocalItem(item_local, item);
//                orderItemSaleService.updateById(item_local);
//
//           //这个货品更新完了,就需要判断整单是否都完成了
//            OrderSaleBean order = orderSaleService.getById(item_local.getOrderId());
//
//            List<OrderItemSaleBean> list_order_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, item.getOrderId()));
//            long count_unfinish = list_order_items.stream().filter(item2 -> StrUtil.isEmptyIfStr(item2.getFinishTime())).count();
//            if (count_unfinish == 0) {//全部完成了
//                order.setFinishCount(order.getCount());
//            } else {
//                order.setFinishCount((int) (order.getCount() - count_unfinish));
//            }
//            //更新order完成数量
//            orderSaleService.updateById(order);
//            if (order.getFinishCount() >= order.getCount()) {
//                User user = LansTools.getUser();
//
//                //判断是否是自动同步到畅捷通
//                SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(user.getAppkey());
//
//                if (systemSettingBean.isAutoSyncOrder()) { //自动同步畅捷通
//                    //整单完成了---需同步到好业财---异步就可以
//                    executor.execute(() -> { //这里使用了异步--有可能是前面先更新为9--但是这里又更新为0
//                        rpcClient.pushSaleOrder(user, order.getId());
//                    });
//                }
//            }
//
//        }
//        return Result.success();
    }

    /**
     * 重置分拣
     */
    @PostMapping("/resetSort")
    @Transactional(rollbackFor = Exception.class)
    public Result resetSort(@RequestBody List<OrderItemSaleBean> list) {
        long count_unfinish = list.stream().filter(item -> StrUtil.isEmptyIfStr(item.getFinishTime())).count();
        if (count_unfinish > 0) {
            return Result.error("有货品未分拣,请刷新后重试");
        }

//        boolean pigFlag = false;
//         boolean lotCtrl = false;
        OrderItemSaleBean item_first = list.get(0);
        for (OrderItemSaleBean item : list) {
            //确保没有同步到好业财
            OrderSaleBean order = orderSaleService.getById(item.getOrderId());
            if (order.isSynced()) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return Result.error(order.getSoldToCustName() + ":此单据已同步好业财,不允许重置,请重新选择");
//                throw  new RuntimeException(order.getSoldToCustName()+"已同步好业财,不允许重置,请重新选择");
            }
            //重置货品属性
            boolean update = orderItemSaleService.update(new LambdaUpdateWrapper<OrderItemSaleBean>()
                    .set(OrderItemSaleBean::getFinishTime, null)
                    .set(OrderItemSaleBean::getActualWeight, null)
                    .set(OrderItemSaleBean::getActualQuantity, null)
                    .set(OrderItemSaleBean::isHasParentLot, false)
                    .set(OrderItemSaleBean::getWorkerId, null)
                    .set(OrderItemSaleBean::getWorkerName, null)
                    .eq(OrderItemSaleBean::getId, item.getId())
            );
            int finishcount = order.getFinishCount() - 1;
            if (finishcount < 0) {
                finishcount = 0;
            }
//            order.setFinishCount(finishcount);
//            orderSaleService.updateById(order);
            boolean update1 = orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>()
                    .set(OrderSaleBean::getFinishCount, finishcount)
                    .set(OrderSaleBean::getUploadTime, null)
                    .eq(OrderSaleBean::getId, order.getId()));


            //如果是白条的话,那么需要进行库存信息更新--并且删除批次信息
//            if (item.isPigFlag()){
            if (item.isLotCtrl()) {
//                pigFlag = true;
//                lotCtrl = true;
                List<OrderItemSaleDetail> list_details = orderItemSaleDetailService.lambdaQuery().eq(OrderItemSaleDetail::getOrderItemSaleId, item.getId()).list();
                for (OrderItemSaleDetail detail : list_details) {
                    //找到对应的storage
                    StorageBean storage = storageService.getById(detail.getStorageId());
                    if (storage == null) { //可能是本地已经删除掉了---服务端已经没有了
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        return Result.error(item.getProductName() + "库存信息异常,无法重置分拣!");
                    }
                    //进行复位
                    BigDecimal bg_aux = storage.getRemainAuxOnHandQty().add(detail.getActualCount());
                    BigDecimal bg_base = storage.getRemainBaseOnHandQty().add(detail.getActualWeight());
                    storage.setRemainAuxOnHandQty(bg_aux);
                    storage.setRemainBaseOnHandQty(bg_base);
                    storageService.updateById(storage);
                    //然后删除detail
                }
                boolean b = orderItemSaleDetailService.removeBatchByIds(list_details);
            }
        }
        //如果内部有白条的话,将批次信息进行返回
//        if (pigFlag){
//        if (lotCtrl){
        if (item_first.isLotCtrl()) {
//            List<StorageBean> list_storage = storageService.listAvailableStorage(LansTools.getUser().getAppkey());
            List<StorageBean> list_storage = storageService.listAvailableStorageByProductCode(LansTools.getUser().getAppkey(), item_first.getProductCode(), item_first.isCutProduct());
            return Result.success(list_storage);
        }
        return Result.success(List.of());
    }

    private OrderItemSaleBean updateLocalItem(OrderItemSaleBean item_local, OrderItemSaleBean item_new) {
        User user = LansTools.getUser();

        item_local.setActualQuantity(item_new.getActualQuantity());//数量
        item_local.setActualWeight(item_new.getActualWeight());//重量
        item_local.setWorkerId(Long.valueOf(user.getId()));//分拣人id
        item_local.setWorkerName(user.getNickname());//分拣人名称
        item_local.setFinishTime(DateUtils.get_hms2());//分拣日期
        return item_local;
    }


}




























