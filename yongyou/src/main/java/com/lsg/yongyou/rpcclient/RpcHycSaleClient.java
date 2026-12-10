package com.lsg.yongyou.rpcclient;


import cn.hutool.core.exceptions.CheckedUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.common.DocumentOrigin;
import com.lsg.yongyou.common.OrderTransType;
import com.lsg.yongyou.config.Constant;
import com.lsg.yongyou.dto.*;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RpcHycSaleClient {
    @Autowired
    RestClient restClient;
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @Autowired
    TokenService tokenService;
    @Autowired
    StorageService storageService;
    @Autowired
    OrderItemSaleDetailService orderItemSaleDetailService;
    @Autowired
    GoodsService goodsService;
    @Autowired
    SystemSettingService systemSettingService;
    //    @Autowired
//    BomService bomService;
    @Autowired
    ItemBomService itemBomService;
    @Autowired
    GoodsCategoryService goodsCategoryService;
    @Autowired
    OrderItemAssemblyService orderItemAssemblyService;
    @Autowired
    OrderAssemblyService orderAssemblyService;
    @Autowired
    CustomerOrgService customerOrgService;

//    public RpcHycSaleClient(RestClient restClient, OrderSaleService orderSaleService, OrderItemSaleService orderItemSaleService, TokenService tokenService) {
//        this.restClient = restClient;
//        this.orderSaleService = orderSaleService;
//        this.orderItemSaleService = orderItemSaleService;
//        this.tokenService = tokenService;
//    }


    /**
     * 销售单->销售出库单
     * 1. 路线:将往来单位存到本地数据库,打印时候,依据单据上往来单位编码去往来单位数据库中查询---使用的是区域字段
     * 2.单价:两个订货量---计算比例---计算单价
     * 3.双单位,是否称重----会下来两个单位----既要称重,又要数量
     * 4.单据过滤-----电子秤只需要生鲜仓的单据
     */

    public Result listSaledOrder(String appKey) {
//        try {
        //1.获取token
//            Result result_token = tokenService.getToken(appkey);
        Result result_token = tokenService.getToken(appKey);
        if (result_token.getCode() == 200) {
            Token token = (Token) result_token.getData();
            //2.获取单据
            String uri = "accounting/openapi/cc/salesorder/list/" + token.getBookid();
            YYParams params = new YYParams();
//                params.setStartDate("2025-05-19");
//                params.setEndDate("2025-06-02");

            //前后3天---前一天,后一天
            LocalDate now = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date_yestoday = now.plusDays(-1);
            LocalDate date_tomorrom = now.plusDays(1);
            String start_date = date_yestoday.format(formatter);
            String end_date = date_tomorrom.format(formatter);
//                String today_date = now.format(formatter);

            params.setStartDate(start_date);
            params.setEndDate(end_date);


            ResponseEntity<String> response = null;
            response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(params)
//                        .exchange((req,res)->{
//                           if (!res.getStatusCode().is2xxSuccessful()){
//                               //只要不是200几就返回拦截
//                               return "abc";
//
//                           }else{
//                               return res;
//                           }
//
//                        })
                    .retrieve()
//                        .onStatus(statusCode -> !statusCode.is2xxSuccessful(), (req,res) -> {
//
//                        })
                    .toEntity(String.class);

//                System.out.println("body11::" + response.getBody());
            assert response.getBody() != null;
//                String body = response.getBody().replaceAll("id","otherKey");
            String body = response.getBody();

//                System.out.println("body::"+body);
            if (response.getStatusCode().is2xxSuccessful()) {


                JSONObject jsonObject = JSON.parseObject(body);
                //                return Result.success(jsonObject); //直接返回请求数据
                Boolean success = jsonObject.getBoolean("success");
                if (success) {
                    JSONObject object_data = jsonObject.getJSONObject("data");
                    JSONArray json_orders = object_data.getJSONArray("rows");
                    JSONArray json_result = new JSONArray();
                    json_orders.forEach(json_order -> {
                        JSONObject object_order = (JSONObject) json_order;
                        String warehouseName = object_order.getString("warehouseName");
                        String voucherStatusEnum = object_order.getString("voucherStatusEnum");//获取单据状态
//                            if (warehouseName != null && warehouseName.contains("生鲜仓") && voucherStatusEnum.equals("EFFECTIVE")) { //是生鲜仓并且是有效的
                        if (warehouseName != null && voucherStatusEnum.equals("EFFECTIVE")) { //是生鲜仓并且是有效的
                            String stockOutStatus = object_order.getString("stockOutStatus");//出库状态
                            if (stockOutStatus.equals("STOCKOUT_NOT_START")) {//没有开始出库才可以进来
                                json_result.add(object_order);
                            }

                        }
                    });

                    //已过滤出--是生鲜仓的,并且是有效的,并且没有开始出库---的单据---这些单据才会拉取下来
                    String data_json = json_result.toString().replaceAll("voucherDetailList", "list_items");
                    List<OrderSaleBean> list = JSON.parseArray(data_json, OrderSaleBean.class);
                    List<Long> list_order_ids_request = list.stream().map(OrderSaleBean::getId).toList();
                    //1.查找当前时间段内--本地所有好业财拉取的单据---可删除的--只能是没有开始的（排除手工建单，避免误删）
                    List<OrderSaleBean> list_range_local_order = orderSaleService.lambdaQuery()
                            .between(OrderSaleBean::getBizDate, start_date, end_date)
                            .eq(OrderSaleBean::getFinishCount, 0) //要删除只能是已完成数量是0的---失败的,已上传的,---进行中的---都不能删除
                            .isNull(OrderSaleBean::getSplitOrderTime)//不能查询---已拆弹的母单
                            .isNull(OrderSaleBean::getPid)//不能查询子单
                            .and(w -> w.eq(OrderSaleBean::getDocumentOrigin, DocumentOrigin.HYC_PULL)
                                    .or()
                                    .isNull(OrderSaleBean::getDocumentOrigin))
                            .eq(OrderSaleBean::getAppKey, appKey).list();

                    //2.已删除的单据
                    List<OrderSaleBean> list_orders_deletes = list_range_local_order.stream().filter(order -> !list_order_ids_request.contains(order.getOtherKey())).toList();

                    if (!list_orders_deletes.isEmpty()){
                        System.out.println("将删除的单据数为:"+list_orders_deletes.size());
                    }


                    //3.进行本地删除
                    boolean b = orderSaleService.removeBatchByIds(list_orders_deletes);


                    //是否启用双单位进行判断
                    SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(appKey);

                    //判断本地是否已有此单据
                    // 处理新订单
                    for (OrderSaleBean newOrder : list) {
                        //先查看本地是否已有此单据
                        OrderSaleBean order_Sale_local = orderSaleService.getOriOrderByOtherKey(newOrder.getId(), appKey);



//                            //2.将是分割品的取出来
                        List<String> list_cut_goods_code = itemBomService.lambdaQuery().eq(ItemBomBean::getAppKey, appKey).isNotNull(ItemBomBean::getPid).list().stream().map(ItemBomBean::getGoodsCode).toList();


                        if (order_Sale_local != null) {
                            if (DocumentOrigin.isManual(order_Sale_local.getDocumentOrigin())) {
                                // 手工单绝不删除重建，仅在缺失好业财编码或明细otherKey时静默补齐
                                reconcileManualOrderFromHyc(order_Sale_local, newOrder);
                                continue;
                            }
                            if (!StrUtil.isEmptyIfStr(order_Sale_local.getSplitOrderTime())) {
                                continue;
                            }
                            if (order_Sale_local.getFinishCount() == 0) {
                                //2.计算总额是否相等----相等的话,跳过---不相等的话,那么删除掉------减少重建的次数
                                BigDecimal total_tax_money = newOrder.getList_items().stream()
                                        .map(item -> StrUtil.isEmptyIfStr(item.getNetAmountWithTax()) ? BigDecimal.ZERO : new BigDecimal(item.getNetAmountWithTax()))
                                        .reduce(BigDecimal::add)
                                        .orElse(BigDecimal.ZERO)
                                        .setScale(2, RoundingMode.DOWN);
                                if (total_tax_money.compareTo(new BigDecimal(order_Sale_local.getNetAmountWithTax())) != 0) {
                                    orderSaleService.removeById(order_Sale_local.getId());
                                    addSaleItem(appKey, newOrder, systemSettingBean, list_cut_goods_code);
                                    System.out.println(order_Sale_local.getSoldToCustName() + "//" + order_Sale_local.getCode() + ":::单据明细有变动,重新创建!");
                                } else { //金额相等----相等的话,客户的名称是否一样
                                    continue;
                                }
                            } else {
                                continue;
                            }
                        } else {
                            newOrder.setDocumentOrigin(DocumentOrigin.HYC_PULL);
                            addSaleItem(appKey, newOrder, systemSettingBean, list_cut_goods_code);
                        }
                    }
                    return Result.success();
                } else {
                    System.out.println("请求单据失败1：" + body);
                    return Result.error(body);
                }
            } else {
                System.out.println("请求单据失败2：" + body);
                return Result.error(body);


            }
        } else {
            System.out.println("刷新token失败：");
            return result_token;
        }
//        } catch (Exception e) {
//            if (e.toString().contains("openToken已失效")) {
//                tokenService.getToken_rpc(appKey);
//            }
//            return Result.error(e.toString());
//
//        }
    }

    private void addSaleItem(String appKey, OrderSaleBean newOrder, SystemSettingBean systemSettingBean, List<String> list_cut_goods_code) {
        if (newOrder.getOtherKey() == null && newOrder.getId() != null) {
            newOrder.setOtherKey(newOrder.getId());
        }
        newOrder.setId(null);
        newOrder.setAppKey(appKey);
        if (StrUtil.isEmptyIfStr(newOrder.getDocumentOrigin())) {
            newOrder.setDocumentOrigin(DocumentOrigin.HYC_PULL);
        }
        newOrder.setCount(newOrder.getList_items().size());
        orderSaleService.handlerWeightCountAndPath(newOrder, appKey);
        orderSaleService.handlerVehicleAndDriver(newOrder, appKey);
        orderSaleService.save(newOrder);
        BigDecimal bg_orderNetAmount = new BigDecimal("0");


        for (OrderItemSaleBean item : newOrder.getList_items()) {
            if (item.getOtherKey() == null && item.getId() != null) {
                item.setOtherKey(item.getId());
            }
            item.setId(null);
            item.setOrderId(newOrder.getId());

            //1.是否是白条
//            if (item.getProductName().contains(Constant.productName_pig_like)) {
//                //如果第二个单位是空的--那么手动设置为0
//                item.setPigFlag(true); //使用批次--进行管理了
//                if (item.getTrans2Qty() == null) { //后续双单位处理了--这里没有也可以
//                    item.setTrans2Qty(BigDecimal.ZERO); //数据库已进行定义--这里不需要
//                }
//            }


            item.setAppKey(appKey);
            item.setIndex2(newOrder.getIndex2());//设置index
            item.setJp(PinyinHelperUtils.getPinYinHeadChar(item.getProductName()));
            item.setSoldToCustName(newOrder.getSoldToCustName());
            item.setSoldToCustCode(newOrder.getSoldToCustCode());
            item.setBizDate(newOrder.getBizDate());
            item.setPathName(newOrder.getPathName());


            //item上查找货品类别---好业财上,需要设置
            Goods goods = goodsService.lambdaQuery().eq(Goods::getAppKey, appKey).eq(Goods::getCode, item.getProductCode()).oneOpt().orElse(null);
            //2.类别-----是否是批次管理
            if (goods != null) {
                item.setGoodsCategory(goods.getParentName());
                item.setLotCtrl(goods.isLotCtrlEnabled());//批次管理
            } else {
                //尝试类别--进行匹配----custome自定义字段--用的是自定义字段--customfiled523434234
            }
            //3.是否是分割品
            item.setCutProduct(list_cut_goods_code.contains(item.getProductCode()));


            if (StrUtil.isEmptyIfStr(item.getNetAmountWithTax())) {
                item.setNetAmountWithTax("0.00");
            }
            bg_orderNetAmount = bg_orderNetAmount.add(new BigDecimal(item.getNetAmountWithTax()));
            //这里会处理价格与双单位---比例
            orderItemSaleService.handlerWeightPrice(item, systemSettingBean.isOpenDoubleUnit());
            orderItemSaleService.save(item);
        }

        //更新order的总金额
        orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>().set(OrderSaleBean::getNetAmountWithTax, bg_orderNetAmount.setScale(2, RoundingMode.HALF_DOWN).toPlainString()).eq(OrderSaleBean::getId, newOrder.getId()));
        newOrder.setNetAmountWithTax(bg_orderNetAmount.setScale(2, RoundingMode.HALF_DOWN).toPlainString());
    }

    /**
     * 拉取同步命中手工单时：不删除不重建，仅补齐可能缺失的好业财单号及明细 otherKey
     */
    private void reconcileManualOrderFromHyc(OrderSaleBean localOrder, OrderSaleBean hycOrder) {
        if (localOrder == null || hycOrder == null) {
            return;
        }
        // 若好业财自动编码生成了真实 code，补齐本地 code
        if (!StrUtil.isEmptyIfStr(hycOrder.getCode()) && !hycOrder.getCode().equals(localOrder.getCode())) {
            orderSaleService.lambdaUpdate()
                    .set(OrderSaleBean::getCode, hycOrder.getCode())
                    .eq(OrderSaleBean::getId, localOrder.getId())
                    .update();
            localOrder.setCode(hycOrder.getCode());
        }
        // 若存在明细缺失 otherKey，按 productCode + transUomName 顺序匹配补齐
        List<OrderItemSaleBean> localItems = orderItemSaleService.lambdaQuery()
                .eq(OrderItemSaleBean::getOrderId, localOrder.getId())
                .orderByAsc(OrderItemSaleBean::getId)
                .list();
        List<OrderItemSaleBean> hycItems = hycOrder.getList_items();
        if (localItems == null || localItems.isEmpty() || hycItems == null || hycItems.isEmpty()) {
            return;
        }
        boolean anyMissingOtherKey = localItems.stream().anyMatch(i -> i.getOtherKey() == null);
        if (!anyMissingOtherKey) {
            return;
        }
        Set<Integer> matchedHycIndexes = new HashSet<>();
        List<OrderItemSaleBean> toUpdate = new ArrayList<>();
        for (OrderItemSaleBean localItem : localItems) {
            if (localItem.getOtherKey() != null) {
                continue;
            }
            for (int i = 0; i < hycItems.size(); i++) {
                if (matchedHycIndexes.contains(i)) {
                    continue;
                }
                OrderItemSaleBean hycItem = hycItems.get(i);
                boolean codeMatch = Objects.equals(localItem.getProductCode(), hycItem.getProductCode());
                boolean uomMatch = Objects.equals(localItem.getTransUomName(), hycItem.getTransUomName());
                if (codeMatch && (uomMatch || hycItems.size() == localItems.size())) {
                    if (hycItem.getId() != null) {
                        localItem.setOtherKey(hycItem.getId());
                        if (!StrUtil.isEmptyIfStr(hycItem.getHierarchyPkgQtysText())) {
                            localItem.setHierarchyPkgQtysText(hycItem.getHierarchyPkgQtysText());
                        }
                        if (!StrUtil.isEmptyIfStr(hycItem.getVAvailSalesBaseQty())) {
                            localItem.setVAvailSalesBaseQty(hycItem.getVAvailSalesBaseQty());
                        }
                        toUpdate.add(localItem);
                        matchedHycIndexes.add(i);
                        break;
                    }
                }
            }
        }
        if (!toUpdate.isEmpty()) {
            orderItemSaleService.updateBatchById(toUpdate);
        }
    }

    /**
     * 手工创建销售订单（仅好业财产品使用；Web 端与 Android 端共用规范契约）
     * 流程：校验 & 重算 -> 幂等校验 -> 写回好业财 salesorder/add -> 反查补齐明细ID -> 落本地库
     */
    public Result createSaleOrder(String appKey, CreateSaleOrderRequest req) {
        if (req == null) {
            return Result.error("请求参数不能为空");
        }
        if (StrUtil.isEmptyIfStr(req.getSoldToCustCode())) {
            return Result.error("请选择客户");
        }
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return Result.error("请至少添加一条商品明细");
        }

        // 1. 幂等校验：相同 appKey + clientRequestId 直接返回已有订单
        String clientRequestId = StrUtil.isEmptyIfStr(req.getClientRequestId()) ? null : req.getClientRequestId().trim();
        if (clientRequestId != null) {
            OrderSaleBean existing = orderSaleService.lambdaQuery()
                    .eq(OrderSaleBean::getAppKey, appKey)
                    .eq(OrderSaleBean::getClientRequestId, clientRequestId)
                    .oneOpt()
                    .orElse(null);
            if (existing != null) {
                List<OrderItemSaleBean> existingItems = orderItemSaleService.lambdaQuery()
                        .eq(OrderItemSaleBean::getOrderId, existing.getId())
                        .list();
                existing.setList_items(existingItems);
                return Result.success(existing, "已返回既有订单");
            }
        }

        // 2. 校验客户档案
        CustomerOrg customer = customerOrgService.lambdaQuery()
                .eq(CustomerOrg::getAppkey, appKey)
                .eq(CustomerOrg::getCode, req.getSoldToCustCode())
                .oneOpt()
                .orElse(null);
        if (customer == null) {
            return Result.error("客户不存在或未同步: " + req.getSoldToCustCode());
        }

        String bizDate = StrUtil.isEmptyIfStr(req.getBizDate()) ? DateUtils.get_ymd() : req.getBizDate().trim();
        String expectedDeliveryDate = StrUtil.isEmptyIfStr(req.getExpectedDeliveryDate()) ? bizDate : req.getExpectedDeliveryDate().trim();
        String noteTypeEnum = normalizeNoteTypeEnum(req.getExpenseNoteTypeEnum());
        String documentOrigin = DocumentOrigin.fromSourceChannel(req.getSourceChannel());
        String externalOrderCode = buildStableOrderCode(bizDate, clientRequestId);

        // 预加载本租户仓库编码->名称映射，方便补全 warehouseName
        Map<String, String> warehouseNameMap = buildWarehouseNameMap(appKey);

        // 3. 逐行校验货品、单位、换算与价格，并构建好业财请求 DTO
        HycSaleOrderAddDto addDto = new HycSaleOrderAddDto();
        addDto.setBizDate(bizDate);
        addDto.setCode(externalOrderCode);
        addDto.setBizTypeId(100001); // 100001: 普通销售
        addDto.setIsNeedRecommendPrice(false);
        addDto.setExternalVoucherId(externalOrderCode);
        addDto.setRedBlueFlagEnum("BLUE");
        addDto.setCustVendorCode(customer.getCode());
        addDto.setExpectedDeliveryDate(expectedDeliveryDate);
        addDto.setNoteTypeEnum(noteTypeEnum);
        addDto.setComments(req.getComments());
        addDto.setDataSource("LANSDATA_SORT");

        List<HycSaleOrderAddDto.ItemDto> dtoItems = new ArrayList<>();
        List<OrderItemSaleBean> fallbackItems = new ArrayList<>();
        String resolvedHeaderWhCode = req.getWarehouseCode();
        String resolvedHeaderWhName = req.getWarehouseName();

        for (int i = 0; i < req.getItems().size(); i++) {
            CreateSaleOrderRequest.ItemRequest itemReq = req.getItems().get(i);
            if (itemReq == null || StrUtil.isEmptyIfStr(itemReq.getProductCode())) {
                return Result.error("第" + (i + 1) + "行商品编码不能为空");
            }
            if (itemReq.getTransQty() == null || itemReq.getTransQty().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("第" + (i + 1) + "行订货数量必须大于0");
            }

            Goods goods = goodsService.lambdaQuery()
                    .eq(Goods::getAppKey, appKey)
                    .eq(Goods::getCode, itemReq.getProductCode())
                    .oneOpt()
                    .orElse(null);
            if (goods == null) {
                return Result.error("第" + (i + 1) + "行货品不存在或未同步: " + itemReq.getProductCode());
            }

            // 仓库解析（行仓库 -> 表头仓库 -> 货品默认仓库）
            String rowWhCode = !StrUtil.isEmptyIfStr(itemReq.getWarehouseCode())
                    ? itemReq.getWarehouseCode().trim()
                    : (!StrUtil.isEmptyIfStr(req.getWarehouseCode()) ? req.getWarehouseCode().trim() : goods.getDefaultWarehouseCode());
            if (StrUtil.isEmptyIfStr(rowWhCode)) {
                return Result.error("货品[" + goods.getName() + "]缺少仓库编码，请先选择仓库");
            }
            String rowWhName = !StrUtil.isEmptyIfStr(itemReq.getWarehouseName())
                    ? itemReq.getWarehouseName().trim()
                    : (Objects.equals(rowWhCode, goods.getDefaultWarehouseCode()) && !StrUtil.isEmptyIfStr(goods.getDefaultWarehouseName())
                    ? goods.getDefaultWarehouseName()
                    : warehouseNameMap.getOrDefault(rowWhCode, !StrUtil.isEmptyIfStr(req.getWarehouseName()) ? req.getWarehouseName() : rowWhCode));
            if (StrUtil.isEmptyIfStr(resolvedHeaderWhCode)) {
                resolvedHeaderWhCode = rowWhCode;
                resolvedHeaderWhName = rowWhName;
            }

            // 多计量单位与换算校验
            boolean isMultiUom = Boolean.TRUE.equals(goods.getIsMultiUomEnabled());
            boolean isFloating = isMultiUom && Boolean.TRUE.equals(goods.getAuxUomIsFloating());
            String transUomName;
            GoodsUomOption selectedOpt;
            if (!isMultiUom) {
                transUomName = goods.getBaseUomName();
                if (!StrUtil.isEmptyIfStr(itemReq.getTransUomName()) && !itemReq.getTransUomName().equals(transUomName)) {
                    return Result.error("货品[" + goods.getName() + "]为单计量商品，仅允许使用主单位[" + transUomName + "]");
                }
                selectedOpt = HycGoodsUomUtils.findUomOption(goods, transUomName);
            } else {
                transUomName = !StrUtil.isEmptyIfStr(itemReq.getTransUomName())
                        ? itemReq.getTransUomName().trim()
                        : (!StrUtil.isEmptyIfStr(goods.getSalesUomName()) ? goods.getSalesUomName() : goods.getBaseUomName());
                selectedOpt = HycGoodsUomUtils.findUomOption(goods, transUomName);
                if (selectedOpt == null) {
                    return Result.error("货品[" + goods.getName() + "]不支持计量单位[" + transUomName + "]");
                }
            }

            // 价格与金额计算
            boolean isFreeGift = itemReq.getIsFreeGift() != null && itemReq.getIsFreeGift() == 1;
            BigDecimal unitPrice;
            BigDecimal lineAmount;
            if (isFreeGift) {
                unitPrice = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                lineAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            } else {
                if (itemReq.getPrice() != null && itemReq.getPrice().compareTo(BigDecimal.ZERO) >= 0) {
                    unitPrice = itemReq.getPrice().setScale(2, RoundingMode.HALF_UP);
                } else {
                    unitPrice = HycGoodsUomUtils.resolveUnitPrice(goods, transUomName);
                }
                lineAmount = unitPrice.multiply(itemReq.getTransQty()).setScale(2, RoundingMode.HALF_UP);
            }

            String lineExternalId = externalOrderCode + "-" + (i + 1);
            HycSaleOrderAddDto.ItemDto dtoItem = new HycSaleOrderAddDto.ItemDto();
            dtoItem.setProductCode(goods.getCode());
            dtoItem.setProductName(goods.getName());
            dtoItem.setSpec(goods.getSpecNo());
            dtoItem.setWarehouseCode(rowWhCode);
            dtoItem.setExternalCode(lineExternalId);
            dtoItem.setExternalVoucherDetailId(lineExternalId);
            dtoItem.setIsFreeGift(isFreeGift ? "1" : "0");
            if (goods.getTaxRate() != null) {
                dtoItem.setTaxPct(goods.getTaxRate());
            }
            dtoItem.setQuantity(itemReq.getTransQty());
            dtoItem.setUnit(transUomName);
            dtoItem.setPrice(unitPrice.toPlainString());
            dtoItem.setAmount(lineAmount);
            dtoItem.setComments(itemReq.getComments());

            // 计算双单位辅助量（本地兜底和浮动写回使用）
            String resolvedTrans2Uom = null;
            BigDecimal resolvedTrans2Qty = null;
            BigDecimal baseQty = itemReq.getTransQty();
            if (isMultiUom) {
                boolean selectedIsBase = selectedOpt != null && selectedOpt.isBase();
                BigDecimal convRate = (selectedOpt != null && selectedOpt.getConversionRate() != null && selectedOpt.getConversionRate().compareTo(BigDecimal.ZERO) > 0)
                        ? selectedOpt.getConversionRate()
                        : (goods.getConversionRate() != null && goods.getConversionRate().compareTo(BigDecimal.ZERO) > 0 ? goods.getConversionRate() : BigDecimal.ONE);

                if (selectedIsBase) {
                    baseQty = itemReq.getTransQty();
                    if (!StrUtil.isEmptyIfStr(goods.getAuxUomName())) {
                        resolvedTrans2Uom = !StrUtil.isEmptyIfStr(itemReq.getTrans2UomName()) ? itemReq.getTrans2UomName() : goods.getAuxUomName();
                        if (isFloating && itemReq.getTrans2Qty() != null && itemReq.getTrans2Qty().compareTo(BigDecimal.ZERO) > 0) {
                            resolvedTrans2Qty = itemReq.getTrans2Qty();
                        } else if (goods.getConversionRate() != null && goods.getConversionRate().compareTo(BigDecimal.ZERO) > 0) {
                            resolvedTrans2Qty = itemReq.getTransQty().divide(goods.getConversionRate(), 4, RoundingMode.HALF_UP);
                        }
                    }
                } else {
                    resolvedTrans2Uom = !StrUtil.isEmptyIfStr(itemReq.getTrans2UomName()) ? itemReq.getTrans2UomName() : goods.getBaseUomName();
                    if (isFloating && itemReq.getTrans2Qty() != null && itemReq.getTrans2Qty().compareTo(BigDecimal.ZERO) > 0) {
                        resolvedTrans2Qty = itemReq.getTrans2Qty();
                        baseQty = itemReq.getTrans2Qty();
                    } else {
                        resolvedTrans2Qty = itemReq.getTransQty().multiply(convRate).setScale(4, RoundingMode.HALF_UP);
                        baseQty = resolvedTrans2Qty;
                    }
                }

                // 仅浮动换算且调用方传入了有效数量2时，才向好业财传 trans2Qty/trans2Uom；固定换算由好业财自动推算
                if (isFloating && resolvedTrans2Qty != null && resolvedTrans2Qty.compareTo(BigDecimal.ZERO) > 0 && !StrUtil.isEmptyIfStr(resolvedTrans2Uom)) {
                    dtoItem.setTrans2Qty(resolvedTrans2Qty.stripTrailingZeros().toPlainString());
                    dtoItem.setTrans2Uom(resolvedTrans2Uom);
                }
            }
            dtoItems.add(dtoItem);

            // 同步构建本地兜底明细行（当好业财刚建完暂未进入 EFFECTIVE 列表时使用）
            OrderItemSaleBean fallbackItem = new OrderItemSaleBean();
            fallbackItem.setProductCode(goods.getCode());
            fallbackItem.setProductName(goods.getName());
            fallbackItem.setProductSpecNo(goods.getSpecNo());
            fallbackItem.setProductBaseUomName(goods.getBaseUomName());
            fallbackItem.setTransUomName(transUomName);
            fallbackItem.setTransQty(itemReq.getTransQty());
            fallbackItem.setTrans2UomName(resolvedTrans2Uom);
            fallbackItem.setTrans2Qty(resolvedTrans2Qty != null ? resolvedTrans2Qty : BigDecimal.ZERO);
            fallbackItem.setVAvailSalesBaseQty(baseQty.stripTrailingZeros().toPlainString());
            fallbackItem.setNetPriceWithTax(unitPrice);
            fallbackItem.setNetAmountWithTax(lineAmount.toPlainString());
            fallbackItem.setListPrice(unitPrice.doubleValue());
            fallbackItem.setDiscount(BigDecimal.ONE);
            fallbackItem.setTaxPct(goods.getTaxRate() != null ? goods.getTaxRate().doubleValue() : 0.0);
            fallbackItem.setIsFreeGift(isFreeGift ? 1 : 0);
            fallbackItem.setWarehouseCode(rowWhCode);
            fallbackItem.setWarehouseName(rowWhName);
            fallbackItem.setComments(itemReq.getComments());
            if (isMultiUom && isFloating && resolvedTrans2Qty != null && !StrUtil.isEmptyIfStr(resolvedTrans2Uom)) {
                fallbackItem.setHierarchyPkgQtysText(
                        itemReq.getTransQty().stripTrailingZeros().toPlainString() + transUomName + "/"
                                + resolvedTrans2Qty.stripTrailingZeros().toPlainString() + resolvedTrans2Uom);
            } else {
                fallbackItem.setHierarchyPkgQtysText(itemReq.getTransQty().stripTrailingZeros().toPlainString() + transUomName);
            }
            fallbackItems.add(fallbackItem);
        }

        addDto.setWarehouseCode(resolvedHeaderWhCode);
        addDto.setGoodsItem(dtoItems);

        // 4. 调用好业财新增销售订单接口
        Result result_token = tokenService.getToken(appKey);
        if (result_token.getCode() != 200) {
            return result_token;
        }
        Token token = (Token) result_token.getData();
        String uri = "accounting/openapi/cc/salesorder/add/" + token.getBookid();

        Long hycOrderId = null;
        String respBody;
        try {
            ResponseEntity<String> response = restClient.post()
                    .uri(uri)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("openToken", token.getToken())
                    .header("appKey", token.getAppKey())
                    .header("appSecret", token.getAppSecret())
                    .header("Content-Type", "application/json")
                    .body(addDto)
                    .retrieve()
                    .toEntity(String.class);
            respBody = response.getBody();
        } catch (RestClientResponseException ex) {
            respBody = ex.getResponseBodyAsString();
            if (respBody != null && respBody.contains("openToken已失效")) {
                tokenService.getToken_rpc(appKey);
            }
            // 处理幂等重试遇到 sale.e1005（单据编号重复）的恢复逻辑
            if (respBody != null && respBody.contains("sale.e1005")) {
                OrderSaleBean recovered = fetchHycOrderByIdOrCode(token, bizDate, null, externalOrderCode);
                if (recovered != null) {
                    OrderSaleBean localAlready = orderSaleService.getOriOrderByOtherKey(recovered.getId(), appKey);
                    if (localAlready != null) {
                        localAlready.setList_items(orderItemSaleService.lambdaQuery().eq(OrderItemSaleBean::getOrderId, localAlready.getId()).list());
                        return Result.success(localAlready, "订单已存在，已返回对应单据");
                    }
                    return saveCreatedHycOrderLocally(appKey, recovered, documentOrigin, clientRequestId, externalOrderCode);
                }
            }
            return Result.error("好业财创建销售订单失败: " + extractHycErrorMessage(respBody, ex.getMessage()));
        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) {
                tokenService.getToken_rpc(appKey);
            }
            return Result.error("调用好业财新增销售订单异常: " + e.getMessage());
        }

        if (StrUtil.isEmptyIfStr(respBody)) {
            return Result.error("好业财新增销售订单返回为空");
        }
        JSONObject respJson = JSON.parseObject(respBody);
        Boolean success = respJson.getBoolean("success");
        if (!Boolean.TRUE.equals(success)) {
            String errCode = respJson.getString("code");
            if ("sale.e1005".equalsIgnoreCase(errCode)) {
                OrderSaleBean recovered = fetchHycOrderByIdOrCode(token, bizDate, null, externalOrderCode);
                if (recovered != null) {
                    OrderSaleBean localAlready = orderSaleService.getOriOrderByOtherKey(recovered.getId(), appKey);
                    if (localAlready != null) {
                        localAlready.setList_items(orderItemSaleService.lambdaQuery().eq(OrderItemSaleBean::getOrderId, localAlready.getId()).list());
                        return Result.success(localAlready, "订单已存在，已返回对应单据");
                    }
                    return saveCreatedHycOrderLocally(appKey, recovered, documentOrigin, clientRequestId, externalOrderCode);
                }
            }
            return Result.error("好业财创建销售订单失败: " + extractHycErrorMessage(respBody, respBody));
        }

        JSONObject dataObj = respJson.getJSONObject("data");
        if (dataObj != null) {
            hycOrderId = dataObj.getLong("id");
        }
        if (hycOrderId == null) {
            return Result.error("好业财创建成功但未返回单据ID: " + respBody);
        }

        // 5. 立即反查好业财销售订单以获取权威 code 与每行明细 detailId（供后续销货单/出库单回传使用）
        OrderSaleBean authoritativeHycOrder = fetchHycOrderByIdOrCode(token, bizDate, hycOrderId, externalOrderCode);
        if (authoritativeHycOrder != null && authoritativeHycOrder.getList_items() != null && !authoritativeHycOrder.getList_items().isEmpty()) {
            // 防止并发下重复落库
            OrderSaleBean localAlready = orderSaleService.getOriOrderByOtherKey(hycOrderId, appKey);
            if (localAlready != null) {
                localAlready.setList_items(orderItemSaleService.lambdaQuery().eq(OrderItemSaleBean::getOrderId, localAlready.getId()).list());
                return Result.success(localAlready);
            }
            return saveCreatedHycOrderLocally(appKey, authoritativeHycOrder, documentOrigin, clientRequestId, externalOrderCode);
        }

        // 6. 兜底落库（如账套启用审批流导致新建单尚非 EFFECTIVE）：写入主单 otherKey，后续拉取同步会自动补齐 code 与明细 otherKey
        OrderSaleBean fallbackOrder = new OrderSaleBean();
        fallbackOrder.setOtherKey(hycOrderId);
        fallbackOrder.setCode(externalOrderCode);
        fallbackOrder.setExternalCode(externalOrderCode);
        fallbackOrder.setBizDate(bizDate);
        fallbackOrder.setExpectedDeliveryDate(expectedDeliveryDate);
        fallbackOrder.setSoldToCustCode(customer.getCode());
        fallbackOrder.setSoldToCustName(customer.getName());
        fallbackOrder.setWarehouseCode(resolvedHeaderWhCode);
        fallbackOrder.setWarehouseName(resolvedHeaderWhName);
        fallbackOrder.setExpenseNoteTypeEnum(noteTypeEnum);
        fallbackOrder.setBizTypeName("普通销售");
        fallbackOrder.setComments(req.getComments());
        fallbackOrder.setDocumentOrigin(documentOrigin);
        fallbackOrder.setClientRequestId(clientRequestId);
        fallbackOrder.setList_items(fallbackItems);

        return saveCreatedHycOrderLocally(appKey, fallbackOrder, documentOrigin, clientRequestId, externalOrderCode);
    }

    private Result saveCreatedHycOrderLocally(
            String appKey,
            OrderSaleBean orderToSave,
            String documentOrigin,
            String clientRequestId,
            String externalOrderCode
    ) {
        orderToSave.setDocumentOrigin(documentOrigin);
        orderToSave.setClientRequestId(clientRequestId);
        if (StrUtil.isEmptyIfStr(orderToSave.getExternalCode())) {
            orderToSave.setExternalCode(externalOrderCode);
        }
        SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(appKey);
        List<String> list_cut_goods_code = itemBomService.lambdaQuery()
                .eq(ItemBomBean::getAppKey, appKey)
                .isNotNull(ItemBomBean::getPid)
                .list()
                .stream()
                .map(ItemBomBean::getGoodsCode)
                .toList();
        addSaleItem(appKey, orderToSave, systemSettingBean, list_cut_goods_code);
        return Result.success(orderToSave);
    }

    /**
     * 通过好业财销售订单列表按单据 ID 或外部单号反查完整订单（包含权威 code 及明细行 id）
     */
    private OrderSaleBean fetchHycOrderByIdOrCode(Token token, String bizDate, Long hycOrderId, String externalOrderCode) {
        try {
            String uri = "accounting/openapi/cc/salesorder/list/" + token.getBookid();
            YYParams params = new YYParams();
            params.setStartDate(bizDate);
            params.setEndDate(bizDate);
            ResponseEntity<String> response = restClient.post()
                    .uri(uri)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("openToken", token.getToken())
                    .header("appKey", token.getAppKey())
                    .header("appSecret", token.getAppSecret())
                    .header("Content-Type", "application/json")
                    .body(params)
                    .retrieve()
                    .toEntity(String.class);
            String body = response.getBody();
            if (!response.getStatusCode().is2xxSuccessful() || StrUtil.isEmptyIfStr(body)) {
                return null;
            }
            JSONObject jsonObject = JSON.parseObject(body);
            if (!Boolean.TRUE.equals(jsonObject.getBoolean("success"))) {
                return null;
            }
            JSONObject dataObj = jsonObject.getJSONObject("data");
            if (dataObj == null) {
                return null;
            }
            JSONArray rows = dataObj.getJSONArray("rows");
            if (rows == null || rows.isEmpty()) {
                return null;
            }
            for (int i = 0; i < rows.size(); i++) {
                JSONObject row = rows.getJSONObject(i);
                if (row == null) {
                    continue;
                }
                Long rowId = row.getLong("id");
                String rowCode = row.getString("code");
                String rowExtCode = row.getString("externalCode");
                String rowExtCodeSnake = row.getString("external_code");
                boolean matchId = hycOrderId != null && hycOrderId.equals(rowId);
                boolean matchCode = !StrUtil.isEmptyIfStr(externalOrderCode)
                        && (externalOrderCode.equals(rowCode)
                        || externalOrderCode.equals(rowExtCode)
                        || externalOrderCode.equals(rowExtCodeSnake));
                if (matchId || matchCode) {
                    String orderJson = row.toJSONString().replaceAll("voucherDetailList", "list_items");
                    return JSON.parseObject(orderJson, OrderSaleBean.class);
                }
            }
        } catch (Exception e) {
            System.out.println("反查好业财新建销售订单失败: " + e.getMessage());
        }
        return null;
    }

    private String normalizeNoteTypeEnum(String raw) {
        if (StrUtil.isEmptyIfStr(raw)) {
            return "NO_INVOICE";
        }
        String trimmed = raw.trim();
        if ("NO_INVOICE".equals(trimmed)
                || "NORMORL_INVOICE".equals(trimmed)
                || "SPECIAL_INVOICE".equals(trimmed)
                || "RECEIPT".equals(trimmed)) {
            return trimmed;
        }
        return getEexpenseNoteType(trimmed);
    }

    private String buildStableOrderCode(String bizDate, String clientRequestId) {
        String datePart = !StrUtil.isEmptyIfStr(bizDate) ? bizDate.replace("-", "") : DateUtils.get_ymd2();
        if (!StrUtil.isEmptyIfStr(clientRequestId)) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] digest = md.digest(clientRequestId.getBytes(StandardCharsets.UTF_8));
                StringBuilder hex = new StringBuilder();
                for (int i = 0; i < 4; i++) {
                    hex.append(String.format("%02X", digest[i]));
                }
                return "SO-" + datePart + "-" + hex;
            } catch (Exception ignored) {
                // fall through
            }
        }
        return "SO-" + datePart + "-" + DateUtils.get_hms3();
    }

    private Map<String, String> buildWarehouseNameMap(String appKey) {
        Map<String, String> map = new HashMap<>();
        List<Goods> goodsList = goodsService.listByAppKey(appKey);
        if (goodsList != null) {
            for (Goods g : goodsList) {
                if (!StrUtil.isEmptyIfStr(g.getDefaultWarehouseCode()) && !StrUtil.isEmptyIfStr(g.getDefaultWarehouseName())) {
                    map.putIfAbsent(g.getDefaultWarehouseCode(), g.getDefaultWarehouseName());
                }
            }
        }
        List<StorageBean> storages = storageService.lambdaQuery()
                .eq(StorageBean::getAppKey, appKey)
                .list();
        if (storages != null) {
            for (StorageBean s : storages) {
                if (!StrUtil.isEmptyIfStr(s.getWarehouseCode()) && !StrUtil.isEmptyIfStr(s.getWarehouseName())) {
                    map.putIfAbsent(s.getWarehouseCode(), s.getWarehouseName());
                }
            }
        }
        return map;
    }

    private String extractHycErrorMessage(String respBody, String fallback) {
        if (StrUtil.isEmptyIfStr(respBody)) {
            return fallback;
        }
        try {
            JSONObject obj = JSON.parseObject(respBody);
            String msg = obj.getString("message");
            String data = obj.getString("data");
            if (!StrUtil.isEmptyIfStr(data) && !StrUtil.isEmptyIfStr(msg)) {
                return msg + " (" + data + ")";
            }
            if (!StrUtil.isEmptyIfStr(data)) {
                return data;
            }
            if (!StrUtil.isEmptyIfStr(msg)) {
                return msg;
            }
        } catch (Exception ignored) {
            // 返回原始响应体
        }
        return respBody;
    }


    public Result pushOrder(Long orderSaleId, int orderTransType) {
        Result result = switch (orderTransType) {
            case OrderTransType.XSD_TO_XSCHKD -> pushHycSaleStockoutOrder(orderSaleId);
            case OrderTransType.XSD_TO_XHD -> pushHycXiaoHuoOrder(orderSaleId);
            default -> Result.error("请配置单据转换方式");
        };

        //失败的话,重试机制加+1
//        if (!Objects.equals(result.getCode(), ResultCode.SUCCESS.getCode())) {
//            orderSaleService.addOrderSalePushFailRetryCount(orderSaleId);
//        }
        return result;
    }


    /**
     * 生成其他出库单句
     */
    public Result pushOtherOrder(int orderTransType, List<OrderItemSaleDetail> list_details) {
        Result result = switch (orderTransType) {
            case OrderTransType.DETAIL_TO_OTHER_IN -> pushOtherInOrder(list_details);  //其他入库单
            case OrderTransType.DETAIL_TO_OTHER_OUT -> pushOtherOutOrder(list_details);//其他出库单
            default -> Result.error("请配置单据转换方式");
        };

        return result;
    }


    //生成其他入库单
    private Result pushOtherInOrder(List<OrderItemSaleDetail> listDetails) {


        OrderItemSaleDetail itemDetail_first = listDetails.get(0);

        //1.构建单据

        OtherInOrderDto dto = new OtherInOrderDto();
        dto.setBizDate(DateUtils.get_ymd());
        //单据编号需要设置成6位的
        String code = "IC-" + DateUtils.get_ymd2() + "-" + DateUtils.get_hms3();
        dto.setCode(code);
        dto.setBizTypeId("100203");//业务类型ID 100203
        dto.setRedBlueFlagEnum("BLUE");
        dto.setWarehouseCode(itemDetail_first.getWarehouseCode());
        dto.setComments("电子秤生成---分割品入库!");

        for (OrderItemSaleDetail itemDetail : listDetails) {
            OrderItemSaleBean itemSaleBean = itemDetail.getItemSaleBean();
            OtherInOrderDto.Detail detail = new OtherInOrderDto.Detail();
            detail.setProductCode(itemSaleBean.getProductCode());
            detail.setWarehouseCode(itemSaleBean.getWarehouseCode());
            //设置单位---只回传称重的单位---非称重的不回传
            if (WeightCheckUtils.isWeightUnit(itemSaleBean.getTransUomName())) {
                detail.setTransUomName(itemSaleBean.getTransUomName());
            } else if (!StrUtil.isEmptyIfStr(itemSaleBean.getTrans2UomName()) && WeightCheckUtils.isWeightUnit(itemSaleBean.getTrans2UomName())) {
                detail.setTransUomName(itemSaleBean.getTrans2UomName());
            }

            detail.setInventoryLotNo(itemDetail.getLotNo());
            detail.setTransQty(itemDetail.getActualWeight());


            //价格需要进行计算---如果下单是头--回传的是斤--那么价格就需要计算
            BigDecimal cost_price = BigDecimal.ZERO;
            if (WeightCheckUtils.isWeightUnit(itemSaleBean.getTransUomName())) {
                cost_price = itemSaleBean.getPrice();
                //下单单位是称重的--那么价格就是一致的
            } else {//下单是头--那么单价需要进行计算
                cost_price = itemSaleBean.getPrice().divide(itemSaleBean.getRatio(), 2, RoundingMode.HALF_DOWN);
            }

            detail.setCostPrice(cost_price);

            //金额
//            BigDecimal cost_amount = itemSaleBean.getPrice().multiply(itemDetail.getActualWeight()).setScale(2, RoundingMode.DOWN);
            BigDecimal cost_amount = cost_price.multiply(itemDetail.getActualWeight()).setScale(2, RoundingMode.DOWN);
            detail.setCostAmount(cost_amount);
            detail.setComments("电子秤生成---分割品入库!");

            dto.getDetailList().add(detail);

        }

        //进行上传
        Result result_token = tokenService.getToken(itemDetail_first.getAppKey());
        if (result_token.getCode() == 200) {
            Token token = (Token) result_token.getData();
            String uri = "accounting/openapi/cc/stock/add/" + token.getBookid();
            ResponseEntity<String> response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(dto).retrieve().toEntity(String.class);

            String body = response.getBody();
            System.out.println("body::" + response.getBody());
            if (response.getStatusCode().is2xxSuccessful()) {
                JSONObject jsonObject = JSON.parseObject(body);
                Boolean success = jsonObject.getBoolean("success");
                if (success) {
                    //成功了
                    JSONObject object_data = jsonObject.getJSONObject("data");
                    long id = object_data.getLongValue("id");


                    //修改状态
                    String finishTime = DateUtils.get_hms2();
                    for (OrderItemSaleDetail detail : listDetails) {
                        detail.setOtherInTime(finishTime);
                        detail.setOrderInId(id);
                    }
                    boolean b = orderItemSaleDetailService.updateBatchById(listDetails);

                    return Result.success();
                } else {
                    System.out.println("同步单据失败：" + body);
                    return Result.error(body);
                }
            } else {
                System.out.println("同步单据失败：" + body);
                return Result.error(body);
            }
        } else {
            return result_token;
        }


    }

    //生成其他出库单
    private Result pushOtherOutOrder(List<OrderItemSaleDetail> listDetails) {


        OrderItemSaleDetail itemDetail_first = listDetails.get(0);

        //1.构建单据

        OtherInOrderDto dto = new OtherInOrderDto();
        dto.setBizDate(DateUtils.get_ymd());
        //单据编号需要设置成6位的
        String code = "ID-" + DateUtils.get_ymd2() + "-" + DateUtils.get_hms3();
        dto.setCode(code);
        dto.setBizTypeId("100213");//业务类型ID 100203
        dto.setRedBlueFlagEnum("BLUE");
        dto.setWarehouseCode(itemDetail_first.getWarehouseCode());
        dto.setComments("电子秤生成---分割出库!");

        for (OrderItemSaleDetail itemDetail : listDetails) {
            OrderItemSaleBean itemSaleBean = itemDetail.getItemSaleBean();
            OtherInOrderDto.Detail detail = new OtherInOrderDto.Detail();
            detail.setProductCode(itemDetail.getProductCode());
            detail.setWarehouseCode(itemDetail.getWarehouseCode());//仓库使用----库存中的仓库
            //设置单位---只回传称重的单位---非称重的不回传

//            detail.setTransUomName(itemDetail.getBaseUomName());

            detail.setInventoryLotNo(itemDetail.getLotNo());
            detail.setTransQty(itemDetail.getActualWeight());

            //设置单位---只回传称重的单位---非称重的不回传
            if (WeightCheckUtils.isWeightUnit(itemSaleBean.getTransUomName())) {
                detail.setTransUomName(itemSaleBean.getTransUomName());
            } else if (!StrUtil.isEmptyIfStr(itemSaleBean.getTrans2UomName()) && WeightCheckUtils.isWeightUnit(itemSaleBean.getTrans2UomName())) {
                detail.setTransUomName(itemSaleBean.getTrans2UomName());
            }

            //价格需要进行计算---如果下单是头--回传的是斤--那么价格就需要计算
            BigDecimal cost_price = BigDecimal.ZERO;
            if (WeightCheckUtils.isWeightUnit(itemSaleBean.getTransUomName())) {
                cost_price = itemSaleBean.getPrice();
                //下单单位是称重的--那么价格就是一致的
            } else {//下单是头--那么单价需要进行计算
                cost_price = itemSaleBean.getPrice().divide(itemSaleBean.getRatio(), 2, RoundingMode.HALF_DOWN);
            }


            //价格---金额----使用子件的价格和金额---母件的在库存中灭有价格
//            detail.setCostPrice(itemSaleBean.getPrice());
            detail.setCostPrice(cost_price);


            //金额
//            BigDecimal cost_amount = itemSaleBean.getPrice().multiply(itemDetail.getActualWeight()).setScale(2, RoundingMode.DOWN);
            BigDecimal cost_amount = cost_price.multiply(itemDetail.getActualWeight()).setScale(2, RoundingMode.DOWN);
            detail.setCostAmount(cost_amount);
            detail.setComments("电子秤生成---分割品入库!");

            dto.getDetailList().add(detail);

        }

        System.out.println("dto::" + JSON.toJSONString(dto));
        //进行上传
        Result result_token = tokenService.getToken(itemDetail_first.getAppKey());
        if (result_token.getCode() == 200) {
            Token token = (Token) result_token.getData();
            String uri = "accounting/openapi/cc/stock/add/" + token.getBookid();
            ResponseEntity<String> response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(dto).retrieve().toEntity(String.class);

            String body = response.getBody();
            System.out.println("body::" + response.getBody());
            if (response.getStatusCode().is2xxSuccessful()) {
                JSONObject jsonObject = JSON.parseObject(body);
                Boolean success = jsonObject.getBoolean("success");
                if (success) {
                    //成功了
                    JSONObject object_data = jsonObject.getJSONObject("data");
                    long id = object_data.getLongValue("id");


                    //修改状态
                    String finishTime = DateUtils.get_hms2();
                    for (OrderItemSaleDetail detail : listDetails) {
                        detail.setOtherOutTime(finishTime);
                        detail.setOrderOutId(id);
                    }
                    boolean b = orderItemSaleDetailService.updateBatchById(listDetails);

                    return Result.success();
                } else {
                    System.out.println("同步单据失败：" + body);
                    return Result.error(body);
                }
            } else {
                System.out.println("同步单据失败：" + body);
                return Result.error(body);
            }
        } else {
            return result_token;
        }


    }

    private Result pushHycXiaoHuoOrder(Long orderSaleId) {

        OrderSaleBean order = orderSaleService.getById(orderSaleId);

        //这里需要判断---是否已经上传过
//        if (order.isSynced()) {
//            return Result.error("单据已经上传过,不能重复上传");
//        }

        //校验是否有对应的分割品----并且分割品是否已完成了入库---母件是否已完成了出库----这些都完成了,那么就可以进行上传了---否则--直接中止--让先完成入库才说其他
        List<OrderItemSaleDetail> list_unfinish_other = orderItemSaleDetailService.lambdaQuery().eq(OrderItemSaleDetail::getOrderSaleId, orderSaleId).eq(OrderItemSaleDetail::isUseParent, true).isNull(OrderItemSaleDetail::getOtherInTime) //现在只校验--分割品是否入库了---母件是否出库了,先不校验
//                .and(wrapper ->
//                        wrapper.isNull(OrderItemSaleDetail::getOtherInTime)
//                                .or()
//                                .isNull(OrderItemSaleDetail::getOtherOutTime))
                .list();
        if (!list_unfinish_other.isEmpty()) {

//            return Result.error("当前单据中有" + list_unfinish_other.size() + "个分割品未完成出入库操作,请先完成出入库!");
            return Result.error("当前单据中有" + list_unfinish_other.size() + "个分割品未完成入库操作,请先完成分割品入库!");
        }


//        try {
        //查询数据
        List<OrderItemSaleBean> list_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, orderSaleId));
        //1.查询今天的,已上传的,有多少个
        String today_ymd = DateUtils.get_ymd();//不能以单据上的日期进行计算---7.9号的单子,今天上传,那么查到数据量与今天的编码日期是有重复的
        long count_synced = orderSaleService.count(new LambdaQueryWrapper<OrderSaleBean>().eq(OrderSaleBean::getAppKey, order.getAppKey())
                //昨天的单子--今天传,就会造成错误
                .like(OrderSaleBean::getUploadTime, today_ymd) //查询今天上传了多少
                .eq(OrderSaleBean::isSynced, true));
        OrderSaleXiaoHuoDto orderDto = new OrderSaleXiaoHuoDto();
        orderDto.setRefBoName("SalesOrder");//来源单据（GoodsIssue:销货单，SalesOrder：销售订单）
        orderDto.setRefVoucherId(order.getOtherKey()); //来源单据id
//        orderDto.setNeedRecommendPrice(true);  //是否需要自动取推荐价格，该参数传true时，明细行不传price和amount可根据系统设置的售价策略自动取价
        orderDto.setBizDate(today_ymd); //日期
        String code = "SA-" + DateUtils.get_ymd2() + "-" + (500 + count_synced);//从500开始算起
        orderDto.setCode(code);//此处虚拟定的code--和好业财上生成的code不一样--没有对应关系
        orderDto.setBizTypeId(100266); //100266：普通销售  100933：直运销售
        orderDto.setRedBlueFlagEnum("BLUE");//单据类型(BLUE:销货单，RED:销货退货单)
        orderDto.setNoteType(getEexpenseNoteType(order.getExpenseNoteTypeEnum()));//票据类型(NO_INVOICE:不开票，NORMORL_INVOICE:增值税普通发票，SPECIAL_INVOICE:增值税专用发票，RECEIPT:其他票据)
        orderDto.setCustVendorCode(order.getSoldToCustCode());//客户编码
        orderDto.setWarehouseCode(list_items.get(0).getWarehouseCode());//仓库编码
        orderDto.setComments(order.getComments() + "-来源于称重分拣出库");
        //详单构建
        List<OrderSaleXiaoHuoDto.ItemDto> list_items_dto = new ArrayList<>();
        List<String> list_lost_goods = new ArrayList<>();

        for (OrderItemSaleBean item : list_items) {

//                System.out.println("huowu::"+JSON.toJSONString(item));


            //todo   有时transQty为null,导致报错--需要解决---所以直接重新查找一遍
            if (StrUtil.isEmptyIfStr(item.getActualWeight()) && StrUtil.isEmptyIfStr(item.getActualQuantity())) {
                item = orderItemSaleService.getById(item.getId());
            }


            //白条猪上传---需要获取detail信息--白条是浮动换算
//            if (item.isPigFlag()) {
            if (item.isLotCtrl()) { //批次挂管理
                List<OrderItemSaleDetail> list_details = orderItemSaleDetailService.lambdaQuery().eq(OrderItemSaleDetail::getOrderItemSaleId, item.getId()).list();
                //1.一条记录--就需要构建一个销货详单
                for (OrderItemSaleDetail detail : list_details) {
                    OrderSaleXiaoHuoDto.ItemDto itemDto = orderDto.new ItemDto();
                    itemDto.setProductCode(item.getProductCode()); //商品编码
                    itemDto.setWarehouseCode(item.getWarehouseCode());//仓库编码


                    if (item.isHasDoubleUnit()) {
                        itemDto.setQuantity(detail.getActualWeight().toPlainString());//主数量---称重的
                        if (item.isFloatRate()) { //浮动
                            if (detail.getActualCount().compareTo(BigDecimal.ZERO) > 0) {
                                itemDto.setTrans2Qty(detail.getActualCount().toPlainString());//辅数量---不是称重的
                                itemDto.setTrans2Uom(item.getTrans2UomName());
                            }
                        } else {//固定

                        }

                    }

//                    itemDto.setQuantity(detail.getActualWeight().toPlainString());//主数量---称重的
//                    if (detail.getActualCount().compareTo(BigDecimal.ZERO) > 0) {
//                        itemDto.setTrans2Qty(detail.getActualCount().toPlainString());//辅数量---不是称重的
//
//                    }

                    //获取称重单位
                    if (WeightCheckUtils.isWeightUnit(item.getTransUomName())) {
                        itemDto.setUnit(item.getTransUomName());
//                        itemDto.setTrans2Uom(item.getTrans2UomName());
                        if (item.getPrice().compareTo(BigDecimal.ZERO) > 0) {
                            itemDto.setPrice(item.getPrice()); //单价
                        }
                    } else {
                        itemDto.setUnit(item.getTrans2UomName());
//                        itemDto.setTrans2Uom(item.getTransUomName());
                        //价格更改了--重新计算价格---price的价格是transUomName的价格
                        BigDecimal curr_price = item.getPrice().divide(item.getRatio(), RoundingMode.HALF_UP);
                        if (curr_price.compareTo(BigDecimal.ZERO) > 0) {
                            itemDto.setPrice(curr_price); //单价
                        }
                    }


                    itemDto.setInventoryLotNo(detail.getLotNo()); //库存批次


                    //计算金额
                    if (itemDto.getPrice() != null && itemDto.getPrice().compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal amount = itemDto.getPrice().multiply(new BigDecimal(itemDto.getQuantity()));
                        itemDto.setAmount(amount);
                    }


                    itemDto.setRefBoName("SalesOrder");//来源单据（GoodsIssue:销货单，SalesOrder：销售订单）
                    itemDto.setRefDetailBoName("SalesOrderDetail");//来源单据明细（GoodsIssueDetail: 销货单明细 SalesOrderDetail：销售订单明细）
                    itemDto.setRefVoucherId(order.getOtherKey());//来源单据ID
                    itemDto.setRefVoucherDetailId(item.getOtherKey());//来源单据明细ID
                    itemDto.setFreeGift(item.getIsFreeGift() == 1);//是否是赠品
//                    itemDto.setIssuedQty(item.getTransQty().toPlainString());//应发数量
                    list_items_dto.add(itemDto);
                }
            } else {
                OrderSaleXiaoHuoDto.ItemDto itemDto = orderDto.new ItemDto();
                itemDto.setProductCode(item.getProductCode()); //商品编码
                itemDto.setWarehouseCode(item.getWarehouseCode());//仓库编码


                //分拣量
                if (item.isHasDoubleUnit()) { //双单位
                    itemDto.setQuantity(item.getActualWeight());//主数量---称重的
                    //判断是浮动换算还是固定换算
                    if (item.isFloatRate()) {
                        //浮动换算--才可以有两个数值--否则会报错的
                        itemDto.setTrans2Qty(item.getActualQuantity());//辅数量---不是称重的
                        //获取称重单位
                        if (WeightCheckUtils.isWeightUnit(item.getTransUomName())) {
                            itemDto.setUnit(item.getTransUomName());
                            itemDto.setTrans2Uom(item.getTrans2UomName());
                            itemDto.setPrice(item.getPrice()); //单价
                        } else {
                            itemDto.setUnit(item.getTrans2UomName());
                            itemDto.setTrans2Uom(item.getTransUomName());
                            //价格更改了--重新计算价格---price的价格是transUomName的价格
                            BigDecimal curr_price = item.getPrice().divide(item.getRatio(), RoundingMode.HALF_UP);
                            itemDto.setPrice(curr_price); //单价
                        }
                    } else { //固定换算---只回传一个数值就可以了
                        if (WeightCheckUtils.isWeightUnit(item.getTransUomName())) {
                            itemDto.setUnit(item.getTransUomName());
                            itemDto.setPrice(item.getPrice()); //单价
                        } else {
                            itemDto.setUnit(item.getTrans2UomName());
                            //待确认是否要携带价格
                            BigDecimal curr_price = item.getPrice().divide(item.getRatio(), RoundingMode.HALF_UP);
                            itemDto.setPrice(curr_price); //单价
                        }
                    }


                } else { //不是双单位的
                    String transQty = "0";
                    if (item.isWeigh()) {
                        transQty = item.getActualWeight();
                    } else {
                        transQty = item.getActualQuantity();
                    }

                    itemDto.setQuantity(transQty); //数量
                    itemDto.setUnit(item.getTransUomName());//计量单位
                    itemDto.setPrice(item.getPrice()); //单价

                }


                //如果数量是0--就跳过
                if (new BigDecimal(itemDto.getQuantity()).compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println(DateUtils.get_hms2() + ":" + item.getProductName() + "-" + itemDto.getQuantity() + ":缺货跳过");
                    list_lost_goods.add(item.getProductName());
                    continue;
                }

                //计算金额
                BigDecimal amount = itemDto.getPrice().multiply(new BigDecimal(itemDto.getQuantity()));
                itemDto.setAmount(amount);
                itemDto.setRefBoName("SalesOrder");//来源单据（GoodsIssue:销货单，SalesOrder：销售订单）
                itemDto.setRefDetailBoName("SalesOrderDetail");//来源单据明细（GoodsIssueDetail: 销货单明细 SalesOrderDetail：销售订单明细）
                itemDto.setRefVoucherId(order.getOtherKey());//来源单据ID
                itemDto.setRefVoucherDetailId(item.getOtherKey());//来源单据明细ID
                itemDto.setFreeGift(item.getIsFreeGift() == 1);//是否是赠品
                itemDto.setIssuedQty(item.getTransQty().toPlainString());//应发数量
                list_items_dto.add(itemDto);
            }


        }
        ;
        //有缺货的话,写备注
        if (!list_lost_goods.isEmpty()) {
            String str_lost_goodsName = String.join(",", list_lost_goods);
            orderDto.setComments("缺货商品共" + list_lost_goods.size() + "个,明细为:" + str_lost_goodsName);
        }
        //构建单据
        orderDto.setGoodsItem(list_items_dto);


        System.out.println("dto::" + JSON.toJSONString(orderDto));


        //进行发送到好业财
        Result result_token = tokenService.getToken(order.getAppKey());
        if (result_token.getCode() == 200) {
            Token token = (Token) result_token.getData();
            String uri = "accounting/openapi/cc/goodsissue/add/" + token.getBookid();
            ResponseEntity<String> response = null;
            response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(orderDto).retrieve().toEntity(String.class);
            String body = response.getBody();
            System.out.println("body::" + response.getBody());
            if (response.getStatusCode().is2xxSuccessful()) {
                JSONObject jsonObject = JSON.parseObject(body);
                Boolean success = jsonObject.getBoolean("success");
                if (success) {
                    //更新单据为已同步
                    order.setSynced(true);
                    order.setFinishCount(order.getCount());//确保同步
                    order.setUploadTime(DateUtils.get_hms2());
                    orderSaleService.updateById(order);
                    return Result.success();
                } else {
                    System.out.println("同步单据失败：" + body);
                    return Result.error(body);
                }

            } else {
                System.out.println("同步单据失败：" + body);
                return Result.error(body);

            }
//            return  Result.success();
        } else {
            return result_token;
        }
//        } catch (Exception e) {
//            if (e.toString().contains("openToken已失效")) {
//              tokenService.getToken_rpc(order.getAppKey());
//            }
//            return Result.error(e.toString());
//        }
    }

    private Result pushHycSaleStockoutOrder(Long orderSaleId) {


        OrderSaleBean order = orderSaleService.getById(orderSaleId);
        try {
            //查询数据
            List<OrderItemSaleBean> list_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, orderSaleId));
            //1.查询今天的,已上传的,有多少个
            String today_ymd = DateUtils.get_ymd();//不能以单据上的日期进行计算---7.9号的单子,今天上传,那么查到数据量与今天的编码日期是有重复的
            long count_synced = orderSaleService.count(new LambdaQueryWrapper<OrderSaleBean>().eq(OrderSaleBean::getAppKey, order.getAppKey()).like(OrderSaleBean::getUploadTime, today_ymd) //查询今天上传了多少
                    .eq(OrderSaleBean::isSynced, true));
            OrderSaleChukuDto orderDto = new OrderSaleChukuDto();
            //1.日期
            orderDto.setBizDate(today_ymd); //日期
            //2.生成销售单的编码
//            String code = "IO-" + DateUtils.get_ymd2() + "-" + String.format("%03d", count_synced + 1);
            String code = "IO-" + DateUtils.get_ymd2() + "-" + (500 + count_synced);//从500开始算起
//            System.out.println("code:::" + code);
            orderDto.setCode(code);//此处虚拟定的code--和好业财上生成的code不一样--没有对应关系
            orderDto.setBizTypeId(100266); //100266：普通销售  100933：直运销售
            orderDto.setRedBlueFlagEnum("BLUE");//单据类型(BLUE:销货单，RED:销货退货单)
            orderDto.setRefBoName("SalesOrder");//来源单据（GoodsIssue:销货单，SalesOrder：销售订单）
            orderDto.setNoteTypeEnum(getEexpenseNoteType(order.getExpenseNoteTypeEnum()));//票据类型(NO_INVOICE:不开票，NORMORL_INVOICE:增值税普通发票，SPECIAL_INVOICE:增值税专用发票，RECEIPT:其他票据)
            orderDto.setSoldToCustCode(order.getSoldToCustCode());//客户编码
            orderDto.setWarehouseCode(list_items.get(0).getWarehouseCode());//仓库编码
//            orderDto.setComments(order.getComments()+"-来源于称重分拣出库");
            orderDto.setComments(order.getComments() + "-测试数据");

            //详单构建
            List<OrderSaleChukuDto.ItemDto> list_items_dto = new ArrayList<>();
            List<String> list_lost_goods = new ArrayList<>();
            for (OrderItemSaleBean item : list_items) {
                OrderSaleChukuDto.ItemDto itemDto = orderDto.new ItemDto();
                itemDto.setProductCode(item.getProductCode()); //商品编码
                itemDto.setWarehouseCode(item.getWarehouseCode());//仓库编码
                itemDto.setFreeGift(item.getIsFreeGift() == 1);//是否是赠品
                itemDto.setRefBoName("SalesOrder");//来源单据（GoodsIssue:销货单，SalesOrder：销售订单）
                itemDto.setRefDetailBoName("SalesOrderDetail");//来源单据明细（GoodsIssueDetail: 销货单明细 SalesOrderDetail：销售订单明细）
                itemDto.setRefVoucherId(order.getOtherKey());//来源单据ID
                itemDto.setRefVoucherDetailId(item.getOtherKey());//来源单据明细ID
                itemDto.setDiscount(item.getDiscount().doubleValue());//折扣率
                itemDto.setTaxPct(item.getTaxPct());//税率
                itemDto.setIssuedQty(item.getTransQty().toPlainString());//应发数量
                // itemDto.setPrice(item.getListPrice()); //单价
                BigDecimal price = item.getPrice();
                itemDto.setPrice(price); //单价
                itemDto.setTransUomName(item.getTransUomName());//计量单位
                itemDto.setListPrice(item.getListPrice());//报价
                //分拣量
                String transQty = "0";
                if (item.isWeigh()) {
                    transQty = item.getActualWeight();
                } else {
                    transQty = item.getActualQuantity();
                }
                itemDto.setTransQty(transQty); //数量
                //如果数量是0--就跳过
                if (new BigDecimal(transQty).compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println(DateUtils.get_hms2() + ":" + item.getProductName() + "-" + transQty + ":缺货跳过");
                    list_lost_goods.add(item.getProductName());
                    continue;
                }
                //计算金额
                double amount = new BigDecimal(transQty).multiply(price).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();

                itemDto.setAmount(amount);
                list_items_dto.add(itemDto);
            }
            ;

            //有缺货的话,写备注
            if (!list_lost_goods.isEmpty()) {
                String str_lost_goodsName = String.join(",", list_lost_goods);
                orderDto.setComments("缺货商品共" + list_lost_goods.size() + "个,明细为:" + str_lost_goodsName);
            }
            //构建单据
            orderDto.setDetailList(list_items_dto);
            //进行发送到好业财
            Result result_token = tokenService.getToken(order.getAppKey());
            if (result_token.getCode() == 200) {
                Token token = (Token) result_token.getData();
                String uri = "accounting/openapi/cc/salesstockout/add/" + token.getBookid();
                ResponseEntity<String> response = null;
                response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(orderDto).retrieve().toEntity(String.class);
                String body = response.getBody();
//                System.out.println("body::" + response.getBody());
                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject jsonObject = JSON.parseObject(body);
                    Boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        //更新单据为已同步
                        order.setSynced(true);
                        order.setFinishCount(order.getCount());//确保同步
                        order.setUploadTime(DateUtils.get_hms2());
                        orderSaleService.updateById(order);
//                        return "远程数据同步成功";
                        return Result.success();
                    } else {
//                        String error_msg = jsonObject.getString("message");
                        System.out.println("同步单据失败：" + body);
                        return Result.error(body);
                    }

                } else {
                    System.out.println("同步单据失败：" + body);
                    return Result.error(body);

                }
            } else {
//                return result.getMsg();
                return result_token;
            }
        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) {
                tokenService.getToken_rpc(order.getAppKey());
            }
            return Result.error(e.toString());
        }
    }


    private String getEexpenseNoteType(String expenseNoteTypeEnum) {
        if (StrUtil.isEmptyIfStr(expenseNoteTypeEnum)) {
            return "NO_INVOICE";
        } else if (expenseNoteTypeEnum.contains("不开票")) {
            return "NO_INVOICE";
        } else if (expenseNoteTypeEnum.contains("增值税普通")) {
            return "NORMORL_INVOICE";
        } else if (expenseNoteTypeEnum.contains("增值税专用")) {
            return "SPECIAL_INVOICE";
        } else if (expenseNoteTypeEnum.contains("其他")) {
            return "RECEIPT";
        }
        return "NO_INVOICE";
    }

    public Result listStorageGoods(String appKey) {
        try {
            //1.获取token
            Result result_token = tokenService.getToken(appKey);
            if (result_token.getCode() == 200) {
                Token token = (Token) result_token.getData();
                //2.获取库存量
                String uri = "accounting/openapi/cc/inv/onhandqty/" + token.getBookid();

                //2.将本地的库存加载出来
                List<StorageBean> list_storage_Bean_local = storageService.list(new LambdaQueryWrapper<StorageBean>().eq(StorageBean::getAppKey, appKey));

                List<Long> list_lot_ids_local = list_storage_Bean_local.stream().map(StorageBean::getInventoryLotId).toList();//批次号id

                ResponseEntity<String> response = null;
                response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(new StorageParams()).retrieve().toEntity(String.class);
                assert response.getBody() != null;
                String body = response.getBody();

                if (response.getStatusCode().is2xxSuccessful()) {

                    JSONObject jsonObject = JSON.parseObject(body);
                    Boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        JSONObject object_data = jsonObject.getJSONObject("data");
                        JSONArray json_goods = object_data.getJSONArray("rows");
                        List<StorageBean> list = JSON.parseArray(json_goods.toString(), StorageBean.class);

//                        List<StorageBean> list_storage_Bean_lot = list.stream().filter(item -> item.getProductName().contains(Constant.productName_pig_like)).toList();
//                        List<StorageBean> list_storage_Bean_lot = list.stream().filter(item -> Constant.list_pigs.contains(item.getProductName())).toList();

                        //需要删除的----本地有--新请求的没有
//                        List<Long> list_lot_ids_request = list_storage_Bean_lot.stream().map(StorageBean::getInventoryLotId).toList();
                        List<Long> list_lot_ids_request = list.stream().map(StorageBean::getInventoryLotId).toList();
                        List<Long> list_need_delete_lot_ids = list_lot_ids_local.stream().filter(item -> !list_lot_ids_request.contains(item)).toList();
                        //进行删除
                        if (!list_need_delete_lot_ids.isEmpty()) {
                            boolean remove = storageService.lambdaUpdate().in(StorageBean::getInventoryLotId, list_need_delete_lot_ids).remove();
                        }

                        //因为--可能是不自动同步到畅捷通---所以还是需要库存表数据的---这里不能省略
//                        for (StorageBean storageBean : list_storage_Bean_lot) {
                        for (StorageBean storageBean : list) {
                            StorageBean storage_Bean_local = storageService.getOneOpt(new LambdaQueryWrapper<StorageBean>().eq(StorageBean::getInventoryLotId, storageBean.getInventoryLotId())).orElse(null);
                            if (storage_Bean_local == null) {//需要新增的
                                storageBean.setAppKey(appKey);
                                storageBean.setRemainBaseOnHandQty(storageBean.getBaseOnHandQty());
                                storageBean.setRemainAuxOnHandQty(storageBean.getAuxOnHandQty());
                                storageService.save(storageBean);
                            } else {
                                //这里的更新---也不能有--比如:单据不是自动同步畅捷通--那么刷新时候就会覆盖掉--
//                                storage_Bean_local.setRemainBaseOnHandQty(storageBean.getBaseOnHandQty());
//                                storage_Bean_local.setRemainAuxOnHandQty(storageBean.getAuxOnHandQty());
//                                storageService.updateById(storage_Bean_local);
                            }

                        }

                        return Result.success();
                    } else {
                        System.out.println("请求库存现存量失败：" + body);
                        return Result.error(body);
                    }

                } else {
                    System.out.println("请求库存现存量失败2：" + body);
                    return Result.error(body);
                }


            } else {
                System.out.println("刷新token失败：");
                return result_token;
            }
        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) {
                tokenService.getToken_rpc(appKey);
            }
            return Result.error(e.toString());
        }


    }

    public Result listGoods(String appKey) {
        try {
            //1.获取token
            Result result_token = tokenService.getToken(appKey);
            if (result_token.getCode() == 200) {
                Token token = (Token) result_token.getData();
                //2.获取货品（按好业财分页接口循环翻页拉取全部启用商品，单页最大20）
                String uri = "accounting/openapi/cc/product/list/" + token.getBookid();
                List<Goods> list_goods_local = goodsService.listByAppKey(appKey);
                Map<Long, Long> map_otherId_id = list_goods_local.stream()
                        .filter(g -> g.getOtherId() != null)
                        .collect(Collectors.toMap(Goods::getOtherId, Goods::getId, (existing, replacement) -> existing));

                ArrayList<Goods> list_goods = new ArrayList<>();
                int pageNo = 1;
                int totalPage = 1;
                final int maxPages = 500;

                do {
                    YYInfoParams params = new YYInfoParams();
                    params.setPageSize(20);
                    params.setPageNo(pageNo);
                    ResponseEntity<String> response = restClient.post().uri(uri)
                            .accept(MediaType.APPLICATION_JSON)
                            .header("openToken", token.getToken())
                            .header("appKey", token.getAppKey())
                            .header("appSecret", token.getAppSecret())
                            .header("Content-Type", "application/json")
                            .body(params)
                            .retrieve()
                            .toEntity(String.class);
                    String body = response.getBody();
                    if (!response.getStatusCode().is2xxSuccessful() || body == null) {
                        System.out.println("请求货品失败：" + body);
                        return Result.error(body);
                    }
                    JSONObject jsonObject = JSON.parseObject(body);
                    Boolean success = jsonObject.getBoolean("success");
                    if (!Boolean.TRUE.equals(success)) {
                        System.out.println("请求货品失败：" + body);
                        return Result.error(body);
                    }
                    JSONObject object_data = jsonObject.getJSONObject("data");
                    if (object_data == null) {
                        break;
                    }
                    JSONArray json_goods = object_data.getJSONArray("rows");
                    if (json_goods == null || json_goods.isEmpty()) {
                        break;
                    }
                    if (pageNo == 1) {
                        Integer respTotalPage = object_data.getInteger("totalPage");
                        Integer respCount = object_data.getInteger("count");
                        if (respTotalPage != null && respTotalPage > 0) {
                            totalPage = respTotalPage;
                        } else if (respCount != null && respCount > 0) {
                            totalPage = (int) Math.ceil((double) respCount / json_goods.size());
                        }
                    }

                    List<HycGoodsDto> list = JSON.parseArray(json_goods.toString(), HycGoodsDto.class);
                    for (HycGoodsDto dto : list) {
                        Goods goods = new Goods();
                        goods.setOtherId(dto.getId());
                        goods.setCode(dto.getCode());
                        goods.setLotCtrlEnabled(Boolean.TRUE.equals(dto.getLotCtrlEnabled()));//是否批次管理--进行同步
                        goods.setName(dto.getName());
                        goods.setSpecNo(dto.getSpecNo());
                        //主计量单位
                        HycGoodsDto.BaseUomId baseUomId = dto.getBaseUomId();
                        if (baseUomId != null) {
                            goods.setBaseUomName(baseUomId.getUomName());
                            goods.setBaseUomCode(baseUomId.getUomCode());
                        }
                        //仓库
                        HycGoodsDto.DefaultWarehouseId defaultWarehouse = dto.getDefaultWarehouseId();
                        if (defaultWarehouse != null) {
                            goods.setDefaultWarehouseName(defaultWarehouse.getName());
                            goods.setDefaultWarehouseCode(defaultWarehouse.getCode());
                        }
                        //类别
                        HycGoodsDto.ParentId parentId = dto.getParentId();
                        if (parentId != null) {
                            goods.setParentName(parentId.getName());
                            goods.setParentCode(parentId.getCode());
                        }
                        goods.setTaxRate(dto.getTaxRate());
                        goods.setAppKey(appKey);
                        //写入多计量、辅单位、换算比例与价格
                        HycGoodsUomUtils.enrichGoodsFromHycDto(goods, dto);

                        if (dto.getId() != null && map_otherId_id.containsKey(dto.getId())) {
                            goods.setId(map_otherId_id.get(dto.getId()));
                        }
                        list_goods.add(goods);
                    }
                    pageNo++;
                } while (pageNo <= totalPage && pageNo <= maxPages);

                if (!list_goods.isEmpty()) {
                    goodsService.saveOrUpdateBatch(list_goods);
                }
                return Result.success();
            } else {
                System.out.println("刷新token失败：");
                return result_token;
            }
        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) {
                tokenService.getToken_rpc(appKey);
            }
            return Result.error(e.toString());
        }
    }


    public Result listBom(String appKey) {
        try {
            //1.获取token
            Result result_token = tokenService.getToken(appKey);
            if (result_token.getCode() == 200) {
                Token token = (Token) result_token.getData();
                //2.获取物料清单---bom
                String uri = "accounting/openapi/cc/inv/bom/list/" + token.getBookid();
                YYParams params = new YYParams();
                ResponseEntity<String> response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(params).retrieve().toEntity(String.class);
                String body = response.getBody();

                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject jsonObject = JSON.parseObject(body);
                    Boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        JSONObject object_data = jsonObject.getJSONObject("data");
                        JSONArray json_goods = object_data.getJSONArray("rows");
                        List<HycBomDto> list = JSON.parseArray(json_goods.toString(), HycBomDto.class);
                        for (HycBomDto dto : list) {
                            //1.创建bom
                            ItemBomBean itemBomBean_p = new ItemBomBean();
                            itemBomBean_p.setAppKey(appKey);

                            HycBomDto.VoucherDetail voucherDetail = dto.getVoucherDetailList().get(0);
                            //设置仓库信息
                            HycBomDto.WarehouseVO warehouseId = voucherDetail.getWarehouseId();
                            if (warehouseId != null) {
                                if (StrUtil.isEmptyIfStr(warehouseId.getCode())) {
                                    continue;
                                }
                                itemBomBean_p.setWarehouseName(warehouseId.getName());
                                itemBomBean_p.setWarehouseCode(warehouseId.getCode());
                            } else {
                                continue;
                            }
                            //名称
                            HycBomDto.ProductVO productId = voucherDetail.getProductId();
                            itemBomBean_p.setGoodsName(productId.getName());
                            itemBomBean_p.setGoodsCode(productId.getCode());
                            itemBomBean_p.setGoodsId(productId.getId());
                            //单位
                            HycBomDto.UomVO uomId = voucherDetail.getUomId();
                            itemBomBean_p.setUomName(uomId.getUomName());
                            itemBomBean_p.setUomId(uomId.getUomId());
                            itemBomBean_p.setWeigh(WeightCheckUtils.isWeightUnit(uomId.getUomName()));
                            //生产量与金额
                            itemBomBean_p.setProductionQty(voucherDetail.getProductionQty());
                            itemBomBean_p.setRequiredQty(voucherDetail.getProductionQty());
                            itemBomBean_p.setRequiredQty2(voucherDetail.getProductionQty());
                            itemBomBean_p.setAmount(voucherDetail.getAmount());

                            //进行保存
                            itemBomService.save(itemBomBean_p);


                            //2.创建bom的详单
                            ArrayList<ItemBomBean> list_items = new ArrayList<>();
                            List<HycBomDto.VoucherDetail> voucherDetailList2 = dto.getVoucherDetailList2();
                            for (HycBomDto.VoucherDetail detail : voucherDetailList2) {
                                ItemBomBean itemBomBean = new ItemBomBean();
                                itemBomBean.setPid(itemBomBean_p.getId());
//                                itemBomBean.setOrderId(bom.getId());
                                itemBomBean.setAppKey(appKey);
                                //设置仓库信息
                                HycBomDto.WarehouseVO warehouseId1 = detail.getWarehouseId();
                                if (warehouseId1 != null) {
                                    if (StrUtil.isEmptyIfStr(warehouseId1.getCode())) {
                                        continue;
                                    }
                                    itemBomBean.setWarehouseName(warehouseId1.getName());
                                    itemBomBean.setWarehouseCode(warehouseId1.getCode());
                                } else {
                                    continue;
                                }

                                //设置名称
                                HycBomDto.ProductVO productId1 = detail.getProductId();
                                itemBomBean.setGoodsName(productId1.getName());
                                itemBomBean.setGoodsCode(productId1.getCode());
                                itemBomBean.setGoodsId(productId1.getId());
                                //设置单位
                                HycBomDto.UomVO uomId1 = detail.getUomId();
                                itemBomBean.setUomName(uomId1.getUomName());
                                itemBomBean.setUomId(uomId1.getUomId());
                                itemBomBean.setWeigh(WeightCheckUtils.isWeightUnit(uomId.getUomName()));

                                //设置生产量与需求量
                                itemBomBean.setProductionQty(detail.getProductionQty());
                                itemBomBean.setRequiredQty(detail.getRequiredQty());
                                itemBomBean.setRequiredQty2(detail.getRequiredQty());//默认需求量---需要的精确数量
                                //设置成本单价和金额
                                itemBomBean.setUnitCost(detail.getUnitCost());
                                itemBomBean.setAmount(detail.getAmount());
                                list_items.add(itemBomBean);
                            }
                            //3.进行保存详单
                            itemBomService.saveBatch(list_items);


                        }
                        ;
                        return Result.success();
                    } else {
                        System.out.println("请求单据失败：" + body);
                        return Result.error(body);
                    }
                } else {
                    System.out.println("请求单据失败：" + body);
                    return Result.error(body);
                }


            } else {
                System.out.println("刷新token失败：");
                return result_token;
            }
        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) {
                tokenService.getToken_rpc(appKey);
            }
            return Result.error(e.toString());
        }
    }


    public Result listGoodsCategory(String appKey) {
        try {
            //1.获取token
            Result result_token = tokenService.getToken(appKey);
            if (result_token.getCode() == 200) {
                Token token = (Token) result_token.getData();
                //2.获取货品
                String uri = "accounting/openapi/cc/productCategory/list/" + token.getBookid();
                YYParams params = new YYParams();
                ResponseEntity<String> response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(params).retrieve().toEntity(String.class);
                String body = response.getBody();
                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject jsonObject = JSON.parseObject(body);
                    Boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        JSONObject object_data = jsonObject.getJSONObject("data");
                        JSONArray json_goods = object_data.getJSONArray("rows");
                        List<HycGoodsCategoryDto> list = JSON.parseArray(json_goods.toString(), HycGoodsCategoryDto.class);
                        list.forEach(dto -> {
                            //查询本有没有此数据
                            GoodsCategoryBean goodsCategoryBean = new GoodsCategoryBean();
                            goodsCategoryBean.setAppKey(appKey);

                            goodsCategoryBean.setName(dto.getName());
                            goodsCategoryBean.setOtherId(dto.getId());
                            goodsCategoryBean.setCode(dto.getCode());
                            //父级
                            HycGoodsCategoryDto.ParentVO parentId = dto.getParentId();
                            if (parentId != null) {
                                goodsCategoryBean.setParentCode(parentId.getCode());
                            }
                            goodsCategoryService.save(goodsCategoryBean);

                        });
                        return Result.success();
                    } else {
                        System.out.println("请求单据失败：" + body);
                        return Result.error(body);
                    }
                } else {
                    System.out.println("请求单据失败：" + body);
                    return Result.error(body);
                }


            } else {
                System.out.println("刷新token失败：");
                return result_token;
            }
        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) {
                tokenService.getToken_rpc(appKey);
            }
            return Result.error(e.toString());
        }
    }

    public Result generateAssemblyOrder(Long assemblyOrderId) {
        OrderAssembly orderAssembly = orderAssemblyService.getById(assemblyOrderId);
        //1.先将所有详单查出来
        List<OrderItemAssembly> list_all_items = orderItemAssemblyService.lambdaQuery().eq(OrderItemAssembly::getOrderId, assemblyOrderId).list();

        //warehouseCode 不能为空---如果是空,就需要打回
        List<OrderItemAssembly> list_fu = new ArrayList<>();
        List<OrderItemAssembly> list_zi = new ArrayList<>();

        for (OrderItemAssembly item : list_all_items) {
//            if (StrUtil.isEmptyIfStr(item.getWarehouseCode())){
//                return   Result.error("仓库编码为空:"+item.getGoodsName());
//            }
            if (item.getPid() == null) {
                list_fu.add(item);
            } else {
                list_zi.add(item);
            }
        }


        //2.找出父件
//        List<OrderItemAssembly> list_fu = list_all_items.stream().filter(item -> item.getPid() == null).toList();
//        //3.找出子件
//        List<OrderItemAssembly> list_zi = list_all_items.stream().filter(item -> item.getPid() != null).toList();
//


        //4.进行构建
        //a.获取到父件--现在只能有一个
        if (!list_fu.isEmpty()) {
            OrderItemAssembly item_fu = list_fu.get(0);
            String appKey = item_fu.getAppKey();
            OrderItemAssembly item_first_zi = list_zi.get(0);
            //编码计算
            //1.查询今天的,已上传的,有多少个
//            Long count_synced = orderAssemblyService.lambdaQuery().eq(OrderAssembly::getAppKey, appKey)
//                    .like(OrderAssembly::getCreateTime, DateUtils.get_ymd())
//                    .isNotNull(OrderAssembly::getPushedTime)
//                    .count();
            OrderAssemblyDTO orderDto = new OrderAssemblyDTO();
            orderDto.setBizDate(DateUtils.get_ymd());
//            String code = "AD-"+DateUtils.get_ymd2()+"-"+(500+count_synced);
            orderDto.setCode(orderAssembly.getCode());//编码
            orderDto.setBizTypeId("100251");//100251:组装单  100252:拆卸单
            orderDto.setWarehouseCode(item_first_zi.getWarehouseCode());//子件仓库编码
            orderDto.setFahterWarehouseCode(item_fu.getWarehouseCode());//父件仓库编码
            orderDto.setComments("电子秤生成");
            orderDto.setRedBlueFlagEnum("BLUE");//红蓝标志---随机定的blue

            //2.父件信息
            List<OrderAssemblyDTO.ParentProduct> list_parent = orderDto.getParentProductList();
            OrderAssemblyDTO.ParentProduct parentProduct = new OrderAssemblyDTO.ParentProduct();
            parentProduct.setProductCode(item_fu.getGoodsCode());//商品编码
            parentProduct.setTransUomName(item_fu.getUomName());
            parentProduct.setWarehouseCode(item_fu.getWarehouseCode());//调出仓库编码---出库的编码
            //设置数量
            if (item_fu.isWeigh()) {
                parentProduct.setTransQty(item_fu.getActualWeight().toString());
            } else {
                parentProduct.setTransQty(item_fu.getActualCount().toString());
            }
            //调出成本---单价
            parentProduct.setCostPrice(item_fu.getUnitCost().toString());
            parentProduct.setCostAmount(item_fu.getAmount().toString());//调出金额
            parentProduct.setFatherId(item_fu.getId().toString());//父id，随机值。保证和childlist里的一致
            list_parent.add(parentProduct);
            //3.子件信息
            List<OrderAssemblyDTO.ChildProduct> list_child = orderDto.getChildProductList();
            for (OrderItemAssembly child_assembly : list_zi) {
                OrderAssemblyDTO.ChildProduct childProduct = new OrderAssemblyDTO.ChildProduct();
                childProduct.setProductCode(child_assembly.getGoodsCode());
                childProduct.setTransUomName(child_assembly.getUomName());
                childProduct.setWarehouseCode(child_assembly.getWarehouseCode());
                childProduct.setTransUomName(child_assembly.getUomName());//单位
                //数量
                if (child_assembly.isWeigh()) {
                    childProduct.setTransQty(child_assembly.getActualWeight().toPlainString());
                } else {
                    childProduct.setTransQty(child_assembly.getActualCount().toPlainString());
                }
                childProduct.setCostPrice(child_assembly.getUnitCost().toString());//成本单价
                childProduct.setCostAmount(child_assembly.getAmount().toString());//成本金额
                childProduct.setFatherId(item_fu.getId().toString());//父级id
                list_child.add(childProduct);
            }
            //5.进行上传
            Result result_token = tokenService.getToken(appKey);
            if (result_token.getCode() == 200) {
                Token token = (Token) result_token.getData();
                String uri = "accounting/openapi/cc/assembly/add/" + token.getBookid();

                System.out.println("同步组转拆分单:" + JSON.toJSONString(orderDto));
                ResponseEntity<String> response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(orderDto).retrieve().toEntity(String.class);
                String body = response.getBody();
                System.out.println("body::" + response.getBody());
                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject jsonObject = JSON.parseObject(body);
                    Boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        //更新单据为已同步
                        String hms = DateUtils.get_hms2();
                        //进行更新
                        orderAssemblyService.updatePushedTime(hms, orderAssembly.getId());
                        orderItemAssemblyService.updatePushedTimeByOrderId(hms, assemblyOrderId);
                        return Result.success();
                    } else {
                        orderAssembly.setRetryCount(orderAssembly.getRetryCount() + 1);
                        orderAssemblyService.updateById(orderAssembly);
                        return Result.error("同步组装单失败：" + body);
                    }
                } else {
                    System.out.println("同步组装单失败：" + body);
                    return Result.error(body);
                }
            } else {
                return result_token;
            }
        } else {
            return Result.error("没有找到父件,请联系管理员!");
        }
    }
}





































