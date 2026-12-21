package com.lsg.yongyou.controller.mobile;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.dto.OptionsBean;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import com.lsg.yongyou.utils.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

@RequestMapping("mordersale/customer")
@RestController
public class MCustomerController {
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @Autowired
    SystemSettingService systemSettingService;
    @Autowired
    RpcClient rpcClient;
    @Autowired
    OrderItemSaleDetailService orderItemSaleDetailService;
    @Autowired
    @Qualifier("cachedExecutorService")
    ExecutorService executor;
    @Autowired
    StorageService storageService;

    @PostMapping("listCustomer")
    public Result listCustomer(@RequestParam("refreshRemote") boolean refreshRemote, @RequestBody OptionsBean optionsBean) {
        String appkey = LansTools.getUser().getAppkey();

        //远程同步好业财单据
        Result result_orders_rpc = Result.success();
        if (refreshRemote) {
            result_orders_rpc = rpcClient.listOrderSales(appkey);
        }


        String bizDate = optionsBean.getBizDate();
        LambdaQueryWrapper<OrderSaleBean> queryWrapper = new LambdaQueryWrapper<OrderSaleBean>()
                .eq(OrderSaleBean::getAppKey, appkey);
//                .eq(OrderSaleBean::getBizDate, optionsBean.getBizDate());
        if (!StrUtil.isEmptyIfStr(bizDate)) {
            queryWrapper.eq(OrderSaleBean::getBizDate, optionsBean.getBizDate());
        } else {
            //如果是"",那么获取的就是所有未完成的单据--表示获取所有???
            queryWrapper.eq(OrderSaleBean::isSynced, false);
        }

        //路线
        if (!optionsBean.getPath().contains("全部")) {
            queryWrapper.eq(OrderSaleBean::getPathName, optionsBean.getPath());
        }


        //分拣状态
        if (!optionsBean.getSortState().contains("全部")) {
            String sortSate = optionsBean.getSortState();
            if (sortSate.equals("未开始")) {
                queryWrapper.eq(OrderSaleBean::getFinishCount, 0);
            } else if (sortSate.equals("分拣中")) {
                queryWrapper.apply("finishCount > 0 and finishCount < count");
            } else if (sortSate.equals("已分拣")) {
                queryWrapper.apply("count = finishCount");
            }
        }

        //往来单位名称
        if (!optionsBean.getCustomerName().contains("全部")) {
            queryWrapper.like(OrderSaleBean::getSoldToCustName, optionsBean.getCustomerName());
        }
        List<OrderSaleBean> list = orderSaleService.list(queryWrapper);
        return Result.success(list, result_orders_rpc.getMsg());
    }

    @GetMapping("getById")
    public Result getById(long orderId) {
        OrderSaleBean order = orderSaleService.getById(orderId);
        //获取路线
//        String pathName = orgService.queryPahtByCode(order.getSoldToCustCode());
        List<OrderItemSaleBean> list_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, orderId));
        //批次的呢---如何获取
//        if (!StrUtil.isEmptyIfStr(pathName)) {
//            order.setPathName(pathName);
//            list_items.forEach(item -> {
//                item.setPathName(pathName);
//            });
//        }
        order.setList_items(list_items);
        return Result.success(order);
    }

    @GetMapping("getById2")
    public Result getById2(long orderId) {
        OrderSaleBean order = orderSaleService.getById(orderId);
        return Result.success(order);
    }


    @PostMapping("/saveGoods")
    @Transactional(rollbackFor = Exception.class)
    public Result saveGoods(@RequestBody OrderItemSaleBean item) {
        User user = LansTools.getUser();
        Long uid = Long.valueOf(user.getId());
        OrderItemSaleBean local_item = orderItemSaleService.getById(item.getId());
        if (local_item == null) {
            return Result.error("订单不存在,请刷新后重试!");
        }
        OrderSaleBean order = orderSaleService.getById(local_item.getOrderId());

        if (!StrUtil.isEmptyIfStr(local_item.getFinishTime()) && (!Objects.equals(local_item.getWorkerId(), uid))) {
            return Result.result(ResultCode.ERROR_SORTED, "此货品别人已分拣,禁止修改");
        }
        //1.判断此货品是否已被分拣
        if (order.isSynced()) {
            //同步畅捷通进行修改
            return Result.error("订单已同步畅捷通产品,禁止修改");
//            Result result = rpcClient.updateSaleOrder(user, item);
//            if (result.getCode() != 200) {
//                return result;
//            }
        }

        //同时保存他的明细--如果是白条猪的话
//        if (item.isPigFlag()) {
        boolean hasParentLot = false;
        if (item.isLotCtrl()) {
            List<OrderItemSaleDetail> listDetails = item.getList_details();
            //这是做缺货处理了
            if (listDetails.isEmpty() && new BigDecimal(item.getActualWeight()).compareTo(BigDecimal.ZERO) == 0) {
                //做了缺货处理了.....
            } else {
                if (listDetails.isEmpty()) {
                    return Result.error(item.getProductName() + "没有批次号,请检查!");
                }
                //1.进行库存量的更新与明细详单的保存
                for (OrderItemSaleDetail detail : listDetails) {

                    //1.需要判断用的是自身还是母件---母件是出库-----自身是入库
                    //1.获取storage
                    StorageBean storage = storageService.getById(detail.getStorageId());
                    //2.进行扣减更新
                    BigDecimal remain_count = storage.getRemainAuxOnHandQty().subtract(detail.getActualCount());
                    BigDecimal remain_weight = storage.getRemainBaseOnHandQty().subtract(detail.getActualWeight());
                    //不再进行库存校验
                    //3.头数不能小于0------不用管实际数量---允许负数---不再进行库存校验
                    if (remain_count.compareTo(BigDecimal.ZERO) < 0) {
                        //使用实收重量/比例---就是头数--好业财是按照100进行录入的---这里比例也换成100--可保持头数正确
                        remain_count = remain_count.abs();
//                        return Result.error(detail.getLotNo() + "库存数量不足,请检查!");
                    }
                    //进行更新
                    storage.setRemainBaseOnHandQty(remain_weight);
                    storage.setRemainAuxOnHandQty(remain_count);
                    storageService.updateById(storage);


                    //给自身赋值
                    detail.setOriginalProductCode(local_item.getProductCode());
                    boolean useParent = !local_item.getProductCode().equals(storage.getProductCode());
                    if (useParent) {
                        hasParentLot = true;
                    }
                    detail.setUseParent(useParent);
                    detail.setOrderItemSaleId(local_item.getId());
                    detail.setOrderSaleId(local_item.getOrderId());
                    detail.setBizDate(local_item.getBizDate());
//                    detail.setWarehouseCode(local_item.getWarehouseCode());
//                    detail.setWarehouseName(local_item.getWarehouseName());

                    detail.setAppKey(local_item.getAppKey());
                    detail.setSoldToCustName(local_item.getSoldToCustName());
                    detail.setOrderSaleCode(order.getCode());
                    detail.setOriginalProductName(local_item.getProductName());
                    detail.setBaseUomName(storage.getBaseUomName());
                    detail.setWarehouseCode(storage.getWarehouseCode());
                    detail.setWarehouseName(storage.getWarehouseName());

                }
                //5.保存明细
                orderItemSaleDetailService.saveBatch(listDetails);
            }
        }


        String prev_finishTime = local_item.getFinishTime();
        local_item = updateLocalItem(local_item, item);
        local_item.setHasParentLot(hasParentLot);
        orderItemSaleService.updateById(local_item);


        //更新order信息

        //查找一下详单最好了-----万一某个时刻,同时查询时候,那么查到的数量是一样的---

        if (StrUtil.isEmptyIfStr(prev_finishTime)) {
            //重复修改的数量不能加一的--只有没完成的才可以进行加一处理
            order.setFinishCount(order.getFinishCount() + 1);

        }

        if (order.getFinishCount() >= order.getCount()) {
            order.setFinishCount(order.getCount());
        }
        orderSaleService.updateById(order);

        //在比较时候,最好再查询一次
        if (order.getFinishCount() >= order.getCount()) {

            //判断是否是自动同步到畅捷通
            SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(user.getAppkey());

            System.out.println("整单完成----自动上传::" + systemSettingBean.isAutoSyncOrder());
            if (systemSettingBean.isAutoSyncOrder()) { //自动同步畅捷通
                //整单完成了---需同步到好业财---异步就可以
//            int orderTransType = LansTools.getUser().getOrderTransType();
                //整单完成了---需同步到好业财---异步就可以
                System.out.println(DateUtils.get_hms2() + "-:" + order.getSoldToCustName() + ":" + order.getCode() + "====可进行推送");
                executor.execute(() -> { //这里使用了异步--有可能是前面先更新为9--但是这里又更新为0
                    System.out.println(DateUtils.get_hms2() + "-:" + order.getSoldToCustName() + ":" + order.getCode() + "=====开始推送");
                    //内部使用同步锁---同步代码块---异步里执行同步
//                System.out.println("orderId::"+order.getId());
                    Result result = rpcClient.pushOrder(user, order.getId());
                    System.out.println(DateUtils.get_hms2() + "同步结果:" + result);
                });
            }
        } else { //需要手动同步

        }


        //需要返回去进行打印--否则报错
        local_item.setOrderSale(order);

//        if (local_item.isPigFlag()) {
        if (local_item.isLotCtrl()) {
            //用于返回最新的库存信息
            List<StorageBean> list_storage = storageService.listAvailableStorageByProductCode(local_item.getAppKey(), local_item.getProductCode(), local_item.isCutProduct());
            local_item.setList_storage(list_storage);
        }

        return Result.success(local_item);
    }

    @PostMapping("/updateGoodsActualWeight")
    @Transactional(rollbackFor = Exception.class)
    public Result updateGoodsActualWeight(@RequestBody OrderItemSaleBean item) {
        //1.先检查此单据是否已上传到畅捷通
        OrderSaleBean order = orderSaleService.getById(item.getOrderId());
        //2.查找本地的出来
        OrderItemSaleBean local_item = orderItemSaleService.getById(item.getId());
        if (order.isSynced()) {
            return Result.error("订单已同步畅捷通产品,禁止修改");
        }

//        if (item.isPigFlag()) { //白条
        if (item.isLotCtrl()) { //白条
            //1.白条--需要将本地库存进行回写--并删除本地的detail---save时---再新增即可
            if (!StrUtil.isEmptyIfStr(local_item.getFinishTime())) { // 修改
                //修改--需要将库存进行复位---然后再进行保存
                List<OrderItemSaleDetail> list_detail_local = orderItemSaleDetailService.lambdaQuery()
                        .eq(OrderItemSaleDetail::getOrderItemSaleId, item.getId())
                        .list();
                //给库存进行复位---然后将detail删除---再然后直接保存这个goods即可
                for (OrderItemSaleDetail detail_local : list_detail_local) {
                    //1.查找对应的storage
                    StorageBean storage_local = storageService.getById(detail_local.getStorageId());
                    if (storage_local == null) { //等于空---应当怎么处理呢??????
                        return Result.error(detail_local.getLotNo() + ": 库存不存在,请检查!");

                    } else {
                        //不为空---那么应当进行---增加,回填
                        storage_local.setRemainBaseOnHandQty(storage_local.getRemainBaseOnHandQty().add(detail_local.getActualWeight()));
                        storage_local.setRemainAuxOnHandQty(storage_local.getRemainAuxOnHandQty().add(detail_local.getActualCount()));
                        storageService.updateById(storage_local);

                        //然后将对应的detail进行删除掉
                        orderItemSaleDetailService.removeById(detail_local.getId());
                    }
                }

                saveGoods(item); //进行保存
            } else { //新增
                //1.设置实收数据---直接使用旧数据即可
                saveGoods(item);
            }
        } else {//白条之外的
            //1.查看这个是修改还是增加--先将本地的查找出来
            if (!StrUtil.isEmptyIfStr(local_item.getFinishTime())) { // 修改
                local_item.setActualWeight(item.getActualWeight());
                local_item.setActualQuantity(item.getActualQuantity());
                orderItemSaleService.updateById(local_item);
//                //2.更改详单实收重量
//                boolean update = orderItemSaleService.lambdaUpdate()
//                        .eq(OrderItemSaleBean::getId, item.getId())
//                        .set(OrderItemSaleBean::getActualWeight, item.getActualWeight())
//                        .set(OrderItemSaleBean::getActualQuantity, item.getActualQuantity())
//                        .update();
            } else {//新增
                //1.设置实收数据---直接使用旧数据即可
                saveGoods(item);
            }

        }
        return Result.success();

    }

    /**
     * 一键分拣
     */
    @PostMapping("/quickSort")
    @Transactional(rollbackFor = Exception.class)
    public Result quickSort(@RequestBody List<OrderItemSaleBean> list) {

        //1.先判断提交的数据是否都是未分拣的
        for (OrderItemSaleBean item : list) {
            OrderItemSaleBean item_local = orderItemSaleService.getById(item.getId());
            if (item_local == null) {
                return Result.error(item.getProductName() + ":数据不存在,请刷新后重试!");
            }
            if (StrUtil.isEmptyIfStr(item_local.getFinishTime())) {
                //如果是空,就是未提交可以一键分拣
                if (item_local.isWeigh()) { //如果是称重的(包含了双单位)
                    //todo  使用数量
                    item.setActualWeight(item.getVAvailSalesBaseQty());
                } else {
                    item.setActualQuantity(item.getTransQty().toPlainString());
                }
                item_local = updateLocalItem(item_local, item);
                orderItemSaleService.updateById(item_local);
            } else {
                throw new RuntimeException(item_local.getProductName() + "已分拣,请刷新后重新提交");
            }
        }
        //全部完成后判断整单单子是否都完成了
        OrderSaleBean order = orderSaleService.getById(list.get(0).getOrderId());
        int finishCount = order.getFinishCount();
        int total_finishCount = finishCount + list.size();
        //这个可能有缓存--导致查出的数据和前面的数据一致--导致数据上finishTime还是空
        List<OrderItemSaleBean> list_order_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, list.get(0).getOrderId()));
        long count_unfinish = list_order_items.stream().filter(item -> StrUtil.isEmptyIfStr(item.getFinishTime())).count();


        if (count_unfinish == 0) {//全部完成了
            order.setFinishCount(order.getCount());
        } else {
            order.setFinishCount((int) (order.getCount() - count_unfinish));
        }

        //更新order完成数量
        orderSaleService.updateById(order);

        User user = LansTools.getUser();
        if (order.getFinishCount() >= order.getCount()) {
            //判断是否是自动同步到畅捷通
            SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(user.getAppkey());

            if (systemSettingBean.isAutoSyncOrder()) { //自动同步畅捷通
//            int orderTransType = LansTools.getUser().getOrderTransType();
                //整单完成了---需同步到好业财---异步就可以
                executor.execute(() -> { //这里使用了异步--有可能是前面先更新为9--但是这里又更新为0
                    rpcClient.pushOrder(user, order.getId());
                });

            }

        }

        return Result.success();
    }

    /**
     * 重置分拣
     */
    @PostMapping("/resetSort")
    @Transactional(rollbackFor = Exception.class)
    public Result resetSort(@RequestBody List<OrderItemSaleBean> list) {
        //1.先判断这个单子是否已经同步到好业财---如果已经同步了,那么不允许重置
        OrderItemSaleBean item_first = list.get(0);
        OrderSaleBean order = orderSaleService.getById(item_first.getOrderId());
//        boolean pigFlag = item_first.isPigFlag();
        if (order.isSynced()) {
            return Result.error("此单已同步畅捷通,不允许重置");
        }
        //1.判断这些单据必须是都已分拣完的才可以
        long count_unfinish = list.stream().filter(item -> StrUtil.isEmptyIfStr(item.getFinishTime())).count();
        if (count_unfinish > 0) {
            return Result.error("有货品未分拣,请刷新后重试");
        } else {//全是分拣过的---将状态进行重置
            for (OrderItemSaleBean item : list) {
                boolean update = orderItemSaleService.update(new LambdaUpdateWrapper<OrderItemSaleBean>()
                        .set(OrderItemSaleBean::getFinishTime, null)
                        .set(OrderItemSaleBean::getActualWeight, null)
                        .set(OrderItemSaleBean::isHasParentLot, false)
                        .set(OrderItemSaleBean::getActualQuantity, null)
                        .set(OrderItemSaleBean::getWorkerId, null)
                        .set(OrderItemSaleBean::getWorkerName, null)
                        .eq(OrderItemSaleBean::getId, item.getId())
                );
                //如果是白条的话--需要进行重置
//                if (item.isPigFlag()) {
                if (item.isLotCtrl()) {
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
            ;
            //获取order并更新状态
            int finishcount = order.getFinishCount() - list.size();
            if (finishcount < 0) {
                finishcount = 0;
            }
            boolean update = orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>()
                    .set(OrderSaleBean::getFinishCount, finishcount)
                    .set(OrderSaleBean::getUploadTime, null)
                    .eq(OrderSaleBean::getId, order.getId()));

        }
        //如果内部有白条的话,将批次信息进行返回
//        if (pigFlag) {
        if (item_first.isLotCtrl()) {
            List<StorageBean> list_storage = storageService.listAvailableStorageByProductCode(LansTools.getUser().getAppkey(), item_first.getProductCode(), item_first.isCutProduct());
            return Result.success(list_storage);
        }
        return Result.success(List.of());
    }

    @GetMapping("/getItemByIdWithDetails")
    public Result getItemByIdWithDetails(Long itemId) {
        List<OrderItemSaleDetail> list = orderItemSaleDetailService.lambdaQuery().eq(OrderItemSaleDetail::getOrderItemSaleId, itemId).list();
        return Result.success(list);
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

































