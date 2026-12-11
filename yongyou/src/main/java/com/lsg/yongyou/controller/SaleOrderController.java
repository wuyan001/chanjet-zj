package com.lsg.yongyou.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.PinyinHelperUtils;
import com.lsg.yongyou.utils.Result;
import com.lsg.yongyou.utils.WeightCheckUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequestMapping("ordersale")
@RestController
public class SaleOrderController {

    @Autowired
    RpcClient rpcClient;
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @Autowired
    private UserService userService;
    @Autowired
    CustomerOrgService customerOrgService;
    @Autowired
    private VehicleService vehicleService;
    @Autowired
    SystemSettingService systemSettingService;
    @Autowired
    OrderItemSaleDetailService orderItemSaleDetailService;
    @Autowired
    ItemBomService itemBomService;


    @GetMapping("/listSaledOrder")
    @Transactional

    public Result listSaledOrder() {
        String appkey = LansTools.getUser().getAppkey();
        Result result_orders_rpc = rpcClient.listOrderSales(appkey);
        List<OrderSaleBean> list = orderSaleService.list(new LambdaQueryWrapper<OrderSaleBean>().eq(OrderSaleBean::getAppKey, appkey));
        return Result.success(list, result_orders_rpc.getMsg());
    }

    @GetMapping("/list")
    public Result list(int currentPage, int pageSize, String startDate, String endDate, String orderCode, String warehouseName,
                       String pathName, String soldToCustName, int synced, boolean syncChanjet,
                       @RequestParam(defaultValue = "-1") int cjtCreated) {
        //只有首页才同步并且是当天才进行同步
        Result result_rpc = Result.success();
        if (syncChanjet) {
            result_rpc = listSaledOrder();
        }
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<OrderSaleBean> queryWrapper = new LambdaQueryWrapper<OrderSaleBean>()
                .eq(OrderSaleBean::getAppKey, appkey)
                .orderByAsc(OrderSaleBean::getCode)//以编号进行升序
                .isNull(OrderSaleBean::getPid)//pid要求是空的
                .orderByDesc(OrderSaleBean::getId);//倒序
        if (!StrUtil.isEmptyIfStr(startDate)) {
            if (startDate.equals(endDate)) {
                queryWrapper.eq(OrderSaleBean::getBizDate, startDate);
            } else {
                queryWrapper.ge(OrderSaleBean::getBizDate, startDate)
                        .le(OrderSaleBean::getBizDate, endDate);
            }
        }
        if (!StrUtil.isEmptyIfStr(warehouseName)) {
            queryWrapper.like(OrderSaleBean::getWarehouseName, warehouseName);
        }
        if (!StrUtil.isEmptyIfStr(orderCode)) {
            queryWrapper.like(OrderSaleBean::getCode, orderCode);
        }
        if (!StrUtil.isEmptyIfStr(pathName)) {
            queryWrapper.like(OrderSaleBean::getPathName, pathName);
        }
        if (!StrUtil.isEmptyIfStr(soldToCustName)) {
            queryWrapper.like(OrderSaleBean::getSoldToCustName, soldToCustName);
        }
        if (synced != -1) {
            queryWrapper.eq(OrderSaleBean::isSynced, synced); //-1:全部   0:未同步  1:已同步
        }
        if (cjtCreated != -1) {
            //只查手工创建的单据: 是否已在畅捷通创建销售订单  -1:全部  0:未创建(未同步)  1:已创建(已同步)
            queryWrapper.eq(OrderSaleBean::getSourceType, 0);
            if (cjtCreated == 1) {
                queryWrapper.eq(OrderSaleBean::getCjtCreated, true);
            } else {
                //历史数据cjtCreated可能为null, 一并视为未创建
                queryWrapper.and(w -> w.eq(OrderSaleBean::getCjtCreated, false)
                        .or().isNull(OrderSaleBean::getCjtCreated));
            }
        }
        Page<OrderSaleBean> page = orderSaleService.page(new Page<>(currentPage, pageSize), queryWrapper);
        for (OrderSaleBean order : page.getRecords()) {
            //获取他的子级,然后设置给他
            setChildren(order);
        }
        //没有路线的排在前面
        return Result.success(page, result_rpc.getMsg()); //将远程信息返回

    }

    private void setChildren(OrderSaleBean order) {
        if (!StrUtil.isEmptyIfStr(order.getSplitOrderTime())) {
            //查找子集合
            List<OrderSaleBean> list_children = orderSaleService.lambdaQuery().eq(OrderSaleBean::getPid, order.getId()).list();
            order.setChildren(list_children);
            for (OrderSaleBean child : list_children) {
                setChildren(child);
            }
        }
    }


    @GetMapping("/getById")
    public Result getById(long orderId) {
        OrderSaleBean orderSaleBean = orderSaleService.getById(orderId);
        List<OrderItemSaleBean> list = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, orderId));
        orderSaleBean.setList_items(list);

        for (OrderItemSaleBean item : list) {
//            if (item.isPigFlag()){
            if (item.isLotCtrl()) {
                if (!StrUtil.isEmptyIfStr(item.getFinishTime())) {
                    //查找批号
                    List<OrderItemSaleDetail> list_details = orderItemSaleDetailService.lambdaQuery().eq(OrderItemSaleDetail::getOrderItemSaleId, item.getId()).list();
                    String list_lotno = list_details.stream().map(OrderItemSaleDetail::getLotNo).collect(Collectors.joining(","));
                    item.setLotNo(list_lotno);
                }
            }
        }


        return Result.success(orderSaleBean);
    }

    /**
     * 获取当天可用的手工单据编码: SO-yyyyMMdd + 3位流水号
     */
    @GetMapping("/nextCode")
    public Result nextCode() {
        return Result.success(getNextCode(LansTools.getUser().getAppkey()));
    }

    /**
     * 生成下一个销售订单编码: SO-yyyyMMdd + 3位流水号(取当天已有编码的最大值+1)
     */
    private String getNextCode(String appkey) {
        String prefix = "SO-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))+"-";
        List<OrderSaleBean> list = orderSaleService.lambdaQuery()
                .select(OrderSaleBean::getCode)
                .eq(OrderSaleBean::getAppKey, appkey)
                .likeRight(OrderSaleBean::getCode, prefix)
                .list();
        int max = 0;
        for (OrderSaleBean bean : list) {
            String code = bean.getCode();
            if (StrUtil.isEmptyIfStr(code) || code.length() <= prefix.length()) {
                continue;
            }
            try {
                max = Math.max(max, Integer.parseInt(code.substring(prefix.length())));
            } catch (NumberFormatException e) {
                //非标准编码直接忽略
            }
        }
        return prefix + String.format("%03d", max + 1);
    }

    /**
     * 编码在系统内是否已存在(修改时排除自身)
     */
    private boolean isCodeExists(String appkey, String code, Long exclude_id) {
        LambdaQueryWrapper<OrderSaleBean> wrapper_code = new LambdaQueryWrapper<OrderSaleBean>()
                .eq(OrderSaleBean::getAppKey, appkey)
                .eq(OrderSaleBean::getCode, code);
        if (exclude_id != null) {
            wrapper_code.ne(OrderSaleBean::getId, exclude_id);
        }
        return orderSaleService.count(wrapper_code) > 0;
    }

    /**
     * 新建时获取可用编码: 编码已存在(如两人同时提交)则自动顺延到下一个可用编码
     */
    private String getAvailableCode(String appkey, String code) {
        if (StrUtil.isEmptyIfStr(code) || !isCodeExists(appkey, code, null)) {
            return code;
        }
        for (int i = 0; i < 100; i++) {
            String code_next = getNextCode(appkey);
            if (!isCodeExists(appkey, code_next, null)) {
                return code_next;
            }
        }
        return code;
    }

    /**
     * 手工创建/编辑销售订单(有 id 时修改, 没有时新增)
     */
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result create(@RequestBody OrderSaleBean order) {
        if (order == null) {
            return Result.error("参数不能为空");
        }
        String appkey = LansTools.getUser().getAppkey();
        boolean is_update = order.getId() != null;
        OrderSaleBean old_order = null;
        if (is_update) {
            old_order = orderSaleService.getById(order.getId());
            if (old_order == null) {
                return Result.error("单据不存在:" + order.getId());
            }
            if (old_order.getSourceType() != null && old_order.getSourceType() != 0) {
                return Result.error("只有手工创建的单据才能修改");
            }
            if (old_order.isSynced()) {
                return Result.error("单据已同步到畅捷通, 不能修改");
            }
        }
        if (StrUtil.isEmptyIfStr(order.getCode())) {
            return Result.error("单据编码不能为空");
        }
        if (StrUtil.isEmptyIfStr(order.getSoldToCustCode())) {
            return Result.error("客户不能为空");
        }
        if (StrUtil.isEmptyIfStr(order.getWarehouseCode())) {
            return Result.error("仓库不能为空");
        }
        List<OrderItemSaleBean> list_items = order.getList_items();
        if (list_items == null || list_items.isEmpty()) {
            return Result.error("单据明细不能为空");
        }
        //单据编码不能重复(修改时排除自身); 新建时被占用则自动顺延, 防止多人同时提交撞号
        if (is_update) {
            if (isCodeExists(appkey, order.getCode(), order.getId())) {
                return Result.error("单据编码已存在:" + order.getCode());
            }
        } else {
            order.setCode(getAvailableCode(appkey, order.getCode()));
        }
        //1.校验明细, 并重新计算金额(以数量x单价为准)
        BigDecimal bg_total_amount = BigDecimal.ZERO;
        for (OrderItemSaleBean item : list_items) {
            if (StrUtil.isEmptyIfStr(item.getProductCode())) {
                return Result.error("货品不能为空");
            }
            if (item.getTransQty() == null || item.getTransQty().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("货品:" + item.getProductName() + " 数量不能为空");
            }
            if (item.getNetPriceWithTax() == null || item.getNetPriceWithTax().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("货品:" + item.getProductName() + " 单价不能为空");
            }
            BigDecimal bg_amount = item.getTransQty().multiply(item.getNetPriceWithTax()).setScale(2, RoundingMode.HALF_UP);
            item.setNetAmountWithTax(bg_amount.toPlainString());
            bg_total_amount = bg_total_amount.add(bg_amount);
        }

        //2.是否先在畅捷通创建销售订单(前端弹窗勾选)
        boolean sync_cjt = Boolean.TRUE.equals(order.getSyncCjt());
        Long other_key_cjt = null;
        if (sync_cjt) {
            if (is_update && Boolean.TRUE.equals(old_order.getCjtCreated())) {
                return Result.error("该单据已经与畅捷通同步创建,不能重复创建");
            }
            //先在畅捷通创建, 创建成功后才落库本地(单据携带明细)
            Result result_cjt = rpcClient.createSaleOrder(LansTools.getUser(), order);
            if (result_cjt.getCode() != 200) {
                return result_cjt;
            }
            other_key_cjt = result_cjt.getData() == null ? null : Long.valueOf(String.valueOf(result_cjt.getData()));
        }

        //3.保存单据
        if (is_update) {
            //保持原有来源与已称重数量
            order.setSourceType(old_order.getSourceType() == null ? 0 : old_order.getSourceType());
            order.setSynced(old_order.isSynced());
            order.setFinishCount(old_order.getFinishCount());
            //是否已与畅捷通同步创建: 勾选了同步则为已创建, 否则保持原值
            order.setCjtCreated(sync_cjt ? true : old_order.getCjtCreated());
        } else {
            order.setId(null);
            //0:手工创建  1:畅捷通请求(默认)
            order.setSourceType(0);
            order.setSynced(false);
            order.setFinishCount(0);
            //是否已与畅捷通同步创建
            order.setCjtCreated(sync_cjt);
        }
        if (other_key_cjt != null) {
            order.setOtherKey(other_key_cjt);
        }
        order.setAppKey(appkey);
        order.setCount(list_items.size());
        order.setNetAmountWithTax(bg_total_amount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        orderSaleService.handlerWeightCountAndPath(order, appkey);
        orderSaleService.handlerVehicleAndDriver(order, appkey);
        if (is_update) {
            orderSaleService.updateById(order);
            //明细整体重建
            orderItemSaleService.remove(new LambdaQueryWrapper<OrderItemSaleBean>()
                    .eq(OrderItemSaleBean::getOrderId, order.getId()));
        } else {
            orderSaleService.save(order);
        }
        //2.将是分割品的取出来
        List<String> list_cut_goods_code = itemBomService.lambdaQuery().eq(ItemBomBean::getAppKey, appkey).isNotNull(ItemBomBean::getPid).list().stream().map(ItemBomBean::getGoodsCode).toList();

        //3.保存明细
        SystemSettingBean systemSettingBean = systemSettingService
                .getOneOpt(new LambdaQueryWrapper<SystemSettingBean>().eq(SystemSettingBean::getAppKey, appkey))
                .orElse(new SystemSettingBean());
        for (OrderItemSaleBean item : list_items) {
            item.setId(null);
            item.setOrderId(order.getId());
            item.setAppKey(appkey);
            item.setBizDate(order.getBizDate());
            item.setSoldToCustCode(order.getSoldToCustCode());
            item.setSoldToCustName(order.getSoldToCustName());
            item.setPathName(order.getPathName());
            item.setIndex2(order.getIndex2());

            //3.是否是分割品
            item.setCutProduct(list_cut_goods_code.contains(item.getProductCode()));


            //行上没有仓库时, 取单据上的仓库
            if (StrUtil.isEmptyIfStr(item.getWarehouseCode())) {
                item.setWarehouseCode(order.getWarehouseCode());
                item.setWarehouseName(order.getWarehouseName());
            }
            if (StrUtil.isEmptyIfStr(item.getJp()) && !StrUtil.isEmptyIfStr(item.getProductName())) {
                item.setJp(PinyinHelperUtils.getPinYinHeadChar(item.getProductName()));
            }
            //处理单价与双单位标记
            orderItemSaleService.handlerWeightPrice(item, systemSettingBean.isOpenDoubleUnit());
            orderItemSaleService.save(item);
        }
        return Result.success(order);
    }


    @GetMapping("/listGoods")
    public Result listGoods(String startDate, String endDate, String productName, String warehouseName, String pathName, String soldToCustName) {
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<OrderItemSaleBean> queryWrapper = new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getAppKey, appkey);
        if (!StrUtil.isEmptyIfStr(startDate)) {
            if (startDate.equals(endDate)) {
                queryWrapper.eq(OrderItemSaleBean::getBizDate, startDate);
            } else {
                queryWrapper.ge(OrderItemSaleBean::getBizDate, startDate)
                        .le(OrderItemSaleBean::getBizDate, endDate);
            }
        }
        if (!StrUtil.isEmptyIfStr(productName)) {
            queryWrapper.like(OrderItemSaleBean::getProductName, productName);
        }
        if (!StrUtil.isEmptyIfStr(warehouseName)) {
            queryWrapper.like(OrderItemSaleBean::getWarehouseName, warehouseName);
        }
        if (!StrUtil.isEmptyIfStr(pathName)) {
            queryWrapper.like(OrderItemSaleBean::getPathName, pathName);
        }
        if (!StrUtil.isEmptyIfStr(soldToCustName)) {
            queryWrapper.like(OrderItemSaleBean::getSoldToCustName, soldToCustName);

        }
        List<OrderItemSaleBean> list = orderItemSaleService.list(queryWrapper);

        //需要合并
        Map<String, List<OrderItemSaleBean>> map_goodscode_list = list.stream().collect(Collectors.groupingBy(OrderItemSaleBean::getProductCode));
        ArrayList<OrderItemSaleBean> list_result = new ArrayList<>();
        map_goodscode_list.forEach((goodscode, list_goods2) -> {
            //这里还需要再次进行区分---只要订货单位不一样就不能合并,因为他们所对应的单价是不一样的---以订货单位进行区分
            Map<String, List<OrderItemSaleBean>> map_unit_list = list_goods2.stream().collect(Collectors.groupingBy(OrderItemSaleBean::getTransUomName));
            for (List<OrderItemSaleBean> list_goods : map_unit_list.values()) {

                OrderItemSaleBean item_first = list_goods.get(0);
                //1.先计算订单量
                BigDecimal bg_total_ordercount = new BigDecimal("0");
                BigDecimal bg_total_actualcount = new BigDecimal("0");
                BigDecimal bg_total_weightcount = new BigDecimal("0");
                ArrayList<String> list_item_ids = new ArrayList<>();
                int finishCount = 0;
                for (OrderItemSaleBean item : list_goods) {
                    bg_total_ordercount = bg_total_ordercount.add(item.getTransQty());
                    if (!StrUtil.isEmptyIfStr(item.getFinishTime())) { //如果已经分拣完
                        finishCount++;
//                        System.out.println(item.getProductName() + " " + item.getActualQuantity() + " " + item.getActualWeight());
                        //双单位
                        if (item.isHasDoubleUnit()) {
                            bg_total_actualcount = bg_total_actualcount.add(new BigDecimal(item.getActualQuantity()));
                            bg_total_weightcount = bg_total_weightcount.add(new BigDecimal(item.getActualWeight()));

                        } else if (item.isWeigh()) {
                            bg_total_weightcount = bg_total_weightcount.add(new BigDecimal(item.getActualWeight()));

                        } else {
                            bg_total_actualcount = bg_total_actualcount.add(new BigDecimal(item.getActualQuantity()));

                        }
                    }
                    list_item_ids.add(item.getId() + "");
                }
                item_first.setTransQty(bg_total_ordercount.setScale(2, RoundingMode.HALF_UP));
                //2.需要计算已经分拣的数量
                item_first.setActualWeight(bg_total_weightcount.setScale(2, RoundingMode.HALF_UP).toPlainString());
                item_first.setActualQuantity(bg_total_actualcount.setScale(2, RoundingMode.HALF_UP).toPlainString());
                item_first.setList_item_ids(String.join(",", list_item_ids));

                //3.进度
                item_first.setProgress(finishCount + "/" + list_goods.size());
                list_result.add(item_first);
            }


        });

        //  lans2.ss5.tunnelfrp.com
        return Result.success(list_result);

    }

    @GetMapping("/listGoodsDetail")
    public Result listGoodsDetail(String list_item_ids, String customerName) {
//        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<OrderItemSaleBean> queryWrapper = new LambdaQueryWrapper<OrderItemSaleBean>()
                .inSql(OrderItemSaleBean::getId, list_item_ids);


        if (!StrUtil.isEmptyIfStr(customerName)) {
            queryWrapper.like(OrderItemSaleBean::getSoldToCustName, customerName);
        }
        List<OrderItemSaleBean> list = orderItemSaleService.list(queryWrapper);
        return Result.success(list);
    }


    @GetMapping("/syncOrder")
    public Result syncOrder(long orderSaleId) {
        Result result = rpcClient.pushOrder(LansTools.getUser(), orderSaleId);
        return result;
    }

    /**
     * 手工创建的销售订单->在畅捷通创建销售订单(列表"畅捷通"列未创建时点击)
     * 携带单据与明细一起传入, 后端会在创建前重新查询校验是否已经创建过
     */
    @GetMapping("/createCjt")
    public Result createCjt(long orderSaleId) {
        OrderSaleBean order = orderSaleService.getById(orderSaleId);
        if (order == null) {
            return Result.error("单据不存在:" + orderSaleId);
        }
        order.setList_items(orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>()
                .eq(OrderItemSaleBean::getOrderId, orderSaleId)));
        return rpcClient.createSaleOrder(LansTools.getUser(), order);
    }

    /**
     * 删除销售订单(仅手工创建、且未与畅捷通同步创建销售订单的单据)
     */
    @GetMapping("/delete")
    @Transactional(rollbackFor = Exception.class)
    public Result delete(long orderSaleId) {
        OrderSaleBean order = orderSaleService.getById(orderSaleId);
        if (order == null) {
            return Result.error("单据不存在:" + orderSaleId);
        }
        if (order.getSourceType() == null || order.getSourceType() != 0) {
            return Result.error("只有手工创建的单据才能删除");
        }
        if (Boolean.TRUE.equals(order.getCjtCreated())) {
            return Result.error("单据已在畅捷通创建销售订单, 不能删除");
        }
        //1.删除称重明细
        orderItemSaleDetailService.remove(new LambdaQueryWrapper<OrderItemSaleDetail>()
                .eq(OrderItemSaleDetail::getOrderSaleId, orderSaleId));
        //2.删除单据明细
        orderItemSaleService.remove(new LambdaQueryWrapper<OrderItemSaleBean>()
                .eq(OrderItemSaleBean::getOrderId, orderSaleId));
        //3.删除单据
        orderSaleService.removeById(orderSaleId);
        return Result.success("删除成功");
    }


    @GetMapping("/bindDriver")
    @Transactional(rollbackFor = Exception.class)
    public Result bindDriver(String date, long vehicleId, int driverId) {
        //1.先找出车辆
        Vehicle vehicle = vehicleService.getById(vehicleId);
        //2.找出司机
        User user = userService.getById(driverId);
        //2.更新订单--今天的
        boolean update = orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>()
                .set(OrderSaleBean::getDriverId, vehicle.getDriverId())
                .set(OrderSaleBean::getDriverName, user.getNickname())
                .like(OrderSaleBean::getBizDate, date)
                .eq(OrderSaleBean::getVehicleId, vehicleId)
                .eq(OrderSaleBean::getAppKey, vehicle.getAppKey()));


        //同步将司机信息同步到车辆上---这一步必须执行---因为--获取客户单据列表时---是依据车辆的绑定关系进行显示司机信息的--
        //如果这里不更新---那么获取列表时候---单据上的司机信息会与车辆绑定的司机信息不一致--所以必须同步
        vehicleService.update(new LambdaUpdateWrapper<Vehicle>()
                .set(Vehicle::getDriverId, driverId)
                .eq(Vehicle::getId, vehicleId));

        return Result.success();
    }

    @GetMapping("/bindVehicle")
    @Transactional(rollbackFor = Exception.class)
    public Result bindVehicle(String date, long customerId, int vehicleId) {
        //1.找出车辆
        Vehicle vehicle = vehicleService.getById(vehicleId);
        //2.找出客户
        CustomerOrg customerOrg = customerOrgService.getById(customerId);
        //3.获取司机
        User user = userService.getById(vehicle.getDriverId());
        boolean update = orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>()
                .set(OrderSaleBean::getVehicleId, vehicleId)
                .set(OrderSaleBean::getNumberPlate, vehicle.getNumberPlate())
                .set(OrderSaleBean::getDriverId, vehicle.getDriverId())
                .set(OrderSaleBean::getDriverName, user.getNickname())
                .like(OrderSaleBean::getBizDate, date)
                .eq(OrderSaleBean::getSoldToCustCode, customerOrg.getCode())
                .eq(OrderSaleBean::getAppKey, customerOrg.getAppkey()));

        //如果车辆的线路改变了--那么涉及此车辆的客户需要复位
//        if (vehicle.getPathId() != null && customerOrg.getPathId() != null) {
//            if (!vehicle.getPathId().equals(customerOrg.getPathId())) {
//                //1.将车辆的路线改变了---那么此路线上的客户需要复位
//                boolean update1 = customerOrgService.update(new LambdaUpdateWrapper<CustomerOrg>()
//                        .set(CustomerOrg::getVehicleId, null)
//                        .eq(CustomerOrg::getVehicleId, vehicleId));
//
//                //2.将车辆的路线进行更改
//                vehicleService.update(new LambdaUpdateWrapper<Vehicle>()
//                        .set(Vehicle::getPathId, customerOrg.getPathId())
//                        .eq(Vehicle::getId, vehicleId));
//            }
//        }
//        //给客户绑定车辆
//        customerOrgService.update(new LambdaUpdateWrapper<CustomerOrg>()
//                .set(CustomerOrg::getVehicleId, vehicleId)
//                .eq(CustomerOrg::getId, customerId));
        return Result.success();
    }

    @PostMapping("/getOrderAndItemsByOrderIds")
    public Result getOrderAndItemsByOrderIds(@RequestBody List<Long> list_order_ids) {
        List<OrderSaleBean> list = orderSaleService.lambdaQuery()
                .in(OrderSaleBean::getId, list_order_ids)
                .orderByAsc(OrderSaleBean::getCode) //使用升序
                .list();
        for (OrderSaleBean order : list) {
            List<OrderItemSaleBean> list_items = orderItemSaleService.lambdaQuery().eq(OrderItemSaleBean::getOrderId, order.getId()).list();
            //需要获取批号
            for (OrderItemSaleBean item : list_items) {
//                if (item.isPigFlag()){
                if (item.isLotCtrl()) {
                    if (!StrUtil.isEmptyIfStr(item.getFinishTime())) {
                        //查找批号
                        List<OrderItemSaleDetail> list_details = orderItemSaleDetailService.lambdaQuery().eq(OrderItemSaleDetail::getOrderItemSaleId, item.getId()).list();
                        String list_lotno = list_details.stream().map(OrderItemSaleDetail::getLotNo).collect(Collectors.joining(","));
                        item.setLotNo(list_lotno);
                    }
                }
            }
            order.setList_items(list_items);
        }

        return Result.success(list);

    }

//    @PostMapping("/importFileTPlus")
//    public Result importFileTPlus(@RequestBody List<OrderItemSaleDto> list_items) {
//        User user = LansTools.getUser();
//        //1.以订单进行区分
//        Map<String, List<OrderItemSaleDto>> map_code_list = list_items.stream().collect(Collectors.groupingBy(OrderItemSaleDto::getCode));
//        for (Map.Entry<String, List<OrderItemSaleDto>> entry : map_code_list.entrySet()) {
//            String orderCode = entry.getKey();
//            List<OrderItemSaleDto> list_order_items = entry.getValue();
//
//            OrderItemSaleDto item_first = list_order_items.get(0);
//            //构建订单
//            OrderSaleBean order = new OrderSaleBean();
//
//            order.setCode(item_first.getCode());
//            order.setBizDate(item_first.getBizDate());
//            order.setSoldToCustName(item_first.getSoldToCustName());
//            order.setSoldToCustCode(item_first.getSoldToCustCode());
//            order.setExpectedDeliveryDate(item_first.getExpectedDeliveryDate());
//            order.setSettleCustomerCode(item_first.getSettleCustomerCode());
//            order.setWarehouseCode(item_first.getWarehouseCode());
//            order.setAppKey(user.getAppkey());
//            order.setCount(list_order_items.size());
//
//            //计算称重的个数
//            long count_weight = list_order_items.stream().filter(item -> WeightCheckUtils.isWeightUnit(item.getProductBaseUomName())).count();
//            order.setCountWeight(count_weight + "");
//            //计算非称重的个数
//            long count_no_weight = list_order_items.size() - count_weight;
//            order.setCountNoWeight(count_no_weight + "");
//
//
//            //金额
//            BigDecimal bg_order_money = list_order_items.stream().filter(item -> !StrUtil.isEmptyIfStr(item.getNetAmountWithTax()))
//                    .map(item -> new BigDecimal(item.getNetAmountWithTax()))
//                    .reduce(BigDecimal::add)
//                    .orElse(BigDecimal.ZERO);
//
////            BigDecimal bg_order_money = list_order_items.stream().map(OrderItemSaleDto::getNetAmountWithTax)
////                    .reduce(BigDecimal::add)
////                    .orElse(BigDecimal.ZERO);
//
//            order.setNetAmountWithTax(bg_order_money.toString());
//
//            orderSaleService.save(order);
//
//
//            for (OrderItemSaleDto item : list_order_items) {
//                OrderItemSaleBean itemSale = new OrderItemSaleBean();
//                itemSale.setProductName(item.getProductName());
//                itemSale.setProductCode(item.getProductCode());
//                itemSale.setProductSpecNo(item.getProductSpecNo());
//                itemSale.setPrice(item.getPrice());
//                itemSale.setTransQty(item.getTransQty());
//                itemSale.setTransUomName(item.getTransUomName());
//                itemSale.setProductBaseUomName(item.getProductBaseUomName());
//                itemSale.setTrans2UomName(item.getTrans2UomName());
//                itemSale.setTrans2Qty(item.getTrans2Qty());
//                itemSale.setNetPriceWithTax(item.getNetPriceWithTax());
//                itemSale.setNetAmountWithTax(item.getNetAmountWithTax());
//                itemSale.setPrice(item.getNetPriceWithTax());
//                itemSale.setBizDate(item.getBizDate());
////                itemSale.setDiscount(item.getDiscount());
//                itemSale.setComments(item.getComments());
//                itemSale.setSoldToCustCode(item.getSoldToCustCode());
//                itemSale.setSoldToCustName(item.getSoldToCustName());
//                itemSale.setWarehouseCode(item.getWarehouseCode());
////                itemSale.setVAvailSalesBaseQty(item.getVAvailSalesBaseQty());
//                itemSale.setVAvailSalesBaseQty(item.getTransQty().toPlainString());
//                itemSale.setWeigh(WeightCheckUtils.isWeightUnit(item.getProductBaseUomName()));

    /// /                if (!StrUtil.isEmptyIfStr(item.getDiscount())){
    /// /                    itemSale.setDiscount(Double.parseDouble(item.getDiscount())); //折扣率是字符串:80%
    /// /                }
    /// /                if (!StrUtil.isEmptyIfStr(item.getListPrice())){
    /// /                    itemSale.setListPrice(Double.parseDouble(item.getListPrice()));
    /// /                }
//                itemSale.setIsFreeGift(item.getIsFreeGift());
//                itemSale.setAppKey(user.getAppkey());
//                itemSale.setOrderId(order.getId());//上级订单
//                orderItemSaleService.save(itemSale);
//            }
//        }
//
//        return Result.success();
//
//    }
    @PostMapping("/updateDiscount")
    public Result updateDiscount(@RequestBody OrderItemSaleBean item) {
        //1.必须是已经分拣完的
        if (StrUtil.isEmptyIfStr(item.getFinishTime())) {
            return Result.error("分拣完成才能修改折扣");
        }
        if (item.getSettleCount() == null) {
            //空的也让更新掉
            item.setDiscount(null);
        } else {
            //2.计算折扣率是多少
            if (item.isWeigh()) {
                if (!StrUtil.isEmptyIfStr(item.getActualWeight()) && new BigDecimal(item.getActualWeight()).compareTo(BigDecimal.ZERO) > 0) {
                    //实际重量
                    BigDecimal discountRate = item.getSettleCount().divide(new BigDecimal(item.getActualWeight()), 3, RoundingMode.HALF_UP);
                    item.setDiscount(discountRate);
                } else {
                    return Result.error("折扣率无法计算");
                }
            } else {
                if (!StrUtil.isEmptyIfStr(item.getActualQuantity()) && new BigDecimal(item.getActualQuantity()).compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal discountRate = item.getSettleCount().divide(new BigDecimal(item.getActualQuantity()), 3, RoundingMode.HALF_UP);
                    item.setDiscount(discountRate);
                } else {
                    return Result.error("折扣率无法计算");
                }
            }
        }

        boolean update = orderItemSaleService.lambdaUpdate()
                .set(OrderItemSaleBean::getSettleCount, item.getSettleCount())
                .set(OrderItemSaleBean::getDiscount, item.getDiscount())
                .eq(OrderItemSaleBean::getId, item.getId())
                .update();
        return Result.success();

    }

    @PostMapping("/syncBatch")
//    @Transactional(rollbackFor = Exception.class)
    public Result syncBatch(@RequestBody List<Long> list_order_ids) {
        //需要进行校验---不可直接同步
        List<OrderSaleBean> list = orderSaleService.lambdaQuery().in(OrderSaleBean::getId, list_order_ids).list();
        //批量进行同步--需要的条件是:还没有同步--但是达到同步的条件了
        ArrayList<OrderSaleBean> list_result = new ArrayList<>();
        for (OrderSaleBean order : list) {
            if (!order.isSynced() && order.getFinishCount() >= order.getCount()) {
                list_result.add(order);
            }
        }
        if (list_result.isEmpty()) {
            return Result.error("没有需要同步的订单,请刷新单据列表,重新选择!");
        }

        //有满足的---然后进行同步
        User user = LansTools.getUser();
        int count_success = 0;
        for (OrderSaleBean orderSaleBean : list_result) {
            Result result = rpcClient.pushOrder(user, orderSaleBean.getId());
            if (result.getCode() == 200) {
                count_success++;
            }
        }

        return Result.success("实际一共上传" + list_result.size() + "条单据,成功:" + count_success + "条单据,失败:" + (list_result.size() - count_success) + "条单据");
    }


    @PostMapping("/instantSync")
    public Result instantSync(@RequestBody List<Long> list_order_ids) {
        //需要进行校验---不可直接同步
        List<OrderSaleBean> list = orderSaleService.lambdaQuery().in(OrderSaleBean::getId, list_order_ids).list();
        //批量进行同步--需要的条件是:还没有同步--但是达到同步的条件了
//        ArrayList<OrderSaleBean> list_result = new ArrayList<>();
//        for (OrderSaleBean order : list) {
//            //需要完成量大于0--才可以
//            if (!order.isSynced() && order.getFinishCount()> 0){ //再次进行校验----单据整体都分拣完了---也可以进行即使同步(只要不进行分单就可以了)
//                list_result.add(order);
//            }
//        }
//        if (list_result.isEmpty()){
//            return Result.error("没有可即时同步的订单,请刷新单据列表,重新选择!");
//        }

        //有满足的---然后进行同步
        User user = LansTools.getUser();
        ArrayList<OrderSaleBean> list_result = new ArrayList<>();

        for (OrderSaleBean order_local : list) {
            //1.已经同步了--还没有开始的---直接跳过就可以---这种是不能拆单的
            if (order_local.isSynced() || order_local.getFinishCount() == 0) {
                continue;
            }
            //这里需要一个一个进行校验--校验是否需要进行分单呢
            if (order_local.getFinishCount() >= order_local.getCount()) {
                //整体都完成了------不需要拆单---直接添加即可
                list_result.add(order_local);
            } else { //这里需要进行拆单了---------------
                //进行拆单--这里顶多就是------一个单子变成两个单子
                //拆单逻辑--->将已分拣完的摘出来
                List<OrderItemSaleBean> list_all_items = orderItemSaleService.lambdaQuery().eq(OrderItemSaleBean::getOrderId, order_local.getId()).list();
                Map<Boolean, List<OrderItemSaleBean>> map_list_items = list_all_items.stream().collect(Collectors.partitioningBy(item -> !StrUtil.isEmptyIfStr(item.getFinishTime())));

//                List<OrderItemSaleBean> list_finish_items = list_all_items.stream().filter(item -> !StrUtil.isEmptyIfStr(item.getFinishTime())).toList();
//                List<OrderItemSaleBean> list_unfinish_items = list_all_items.stream().filter(item -> StrUtil.isEmptyIfStr(item.getFinishTime())).toList();

                //这个单据中---已完成的是全部,那么在if中就处理了,如果已完成的是0--那么在最开始if中也处理了
                //所以这里
                List<OrderItemSaleBean> list_finish_items = map_list_items.get(true);
                List<OrderItemSaleBean> list_unfinish_items = map_list_items.get(false);

                //两个数值--必须都大于0
                if (list_finish_items.isEmpty() || list_unfinish_items.isEmpty()) {
                    //发生错误
                    throw new RuntimeException(order_local.getCode() + "-拆单发生错误:单据中拆单后已完成或未完成单据为空!");
                }
                //需要重新构建单据---涉及到称重/非称重数量---单据金额---3个字段

                //1.先修改原始单据-信息----详单是---未完成的单据
                order_local.setCount(list_unfinish_items.size());
//                long weight_count_local = list_unfinish_items.stream().filter(OrderItemSaleBean::isWeigh).count();
//                order_local.setCountWeight(weight_count_local + "");
//                order_local.setCountNoWeight((list_unfinish_items.size() - weight_count_local) + "");
                order_local.setFinishCount(0);
                order_local.setSplitOrderTime(DateUtils.get_hms2());//拆单时间
                //金额
                BigDecimal total_unfinshed_tax_money = WeightCheckUtils.calTotalTaxMoneyByItems(list_unfinish_items);
                order_local.setNetAmountWithTax(total_unfinshed_tax_money.toPlainString());
                orderSaleService.updateById(order_local);
                //2.创建拆分单
                OrderSaleBean orderSaleBean_children = new OrderSaleBean();
                //进行拷贝
                BeanUtils.copyProperties(order_local, orderSaleBean_children, "id", "pid", "splitOrderTime");
                orderSaleBean_children.setCount(list_finish_items.size());
//                long weight_count_children = list_finish_items.stream().filter(OrderItemSaleBean::isWeigh).count();
//                orderSaleBean_children.setCountWeight(weight_count_children + "");
//                orderSaleBean_children.setCountNoWeight((list_finish_items.size() - weight_count_children) + "");
                orderSaleBean_children.setFinishCount(list_finish_items.size());

                //金额
                BigDecimal total_finshed_tax_money = WeightCheckUtils.calTotalTaxMoneyByItems(list_finish_items);
                orderSaleBean_children.setNetAmountWithTax(total_finshed_tax_money.toPlainString());

                orderSaleBean_children.setPid(order_local.getId());
                orderSaleService.save(orderSaleBean_children);
                //制作关联关系---更改关联关系
                for (OrderItemSaleBean item : list_finish_items) {
                    item.setOrderId(orderSaleBean_children.getId());
                }
                //3.更新详单为拆分单的
                orderItemSaleService.updateBatchById(list_finish_items);

                //4.增加子单到集合中
                list_result.add(orderSaleBean_children);
            }
        }
        //判断是否是自动同步到畅捷通
        int count_success = 0;
        SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(user.getAppkey());
        if (systemSettingBean.isAutoSyncOrder()) { //需要直接同步
            for (OrderSaleBean orderSaleBean : list_result) {
                Result result = rpcClient.pushOrder(user, orderSaleBean.getId());
                if (result.getCode() == 200) {
                    count_success++;
                }
            }
            return Result.success("实际一共上传" + list_result.size() + "条单据,成功:" + count_success + "条单据,失败:" + (list_result.size() - count_success) + "条单据");
        } else {//拆单后就可以了--不需要直接同步
            return Result.success();
        }
    }
}
































