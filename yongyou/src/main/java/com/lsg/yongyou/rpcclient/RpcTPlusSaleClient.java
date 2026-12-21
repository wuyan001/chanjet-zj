package com.lsg.yongyou.rpcclient;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.common.OrderTransType;
import com.lsg.yongyou.dto.tplus.*;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Slf4j
@Service
public class RpcTPlusSaleClient {

    @Autowired
    RestClient restClient;
    @Autowired
    TokenService tokenService;
    @Autowired
    private OrderSaleService orderSaleService;
    @Autowired
    private OrderItemSaleService orderItemSaleService;
    @Autowired
    SystemSettingService systemSettingService;
    @Autowired
    GoodsService goodsService;
    @Autowired
    CustomerPriceService customerPriceService;
    @Autowired
    OrderPurchaseService orderPurchaseService;
    @Autowired
    OrderItemPurchaseService orderItemPurchaseService;

    public Result listSaledOrder(String appkey) {
        Result result_token = tokenService.getToken(appkey);

        if (result_token.getCode() == 200) {

//            try {
            Token token = (Token) result_token.getData();
            // 创建主 JSON 对象
            JSONObject jsonObject = new JSONObject();

            // 添加基本字段
            jsonObject.put("pageSize", 6666);
            jsonObject.put("pageIndex", 0);

            // 添加 selectFields 数组
            JSONArray selectFields = new JSONArray();
            if (!appkey.equals("kjJsI55t")) {//湖南仁和这家不支持查询订单执行状态
                selectFields.add("SaleOrder.SaleOrderAllState"); // 单据执行状态
            }
            selectFields.add("SaleOrder.VoucherState.Name"); // 单据状态
            selectFields.add("SaleOrder.Code"); // 订单编码
            selectFields.add("SaleOrder.BusinessType.Name"); // 业务类型名称
            selectFields.add("SaleOrder.ID"); // 订单ID
            selectFields.add("SaleOrder.VoucherDate"); // 订单日期
            selectFields.add("SaleOrder.Customer.Code"); // 客户编码
            selectFields.add("SaleOrder.Customer.Name"); // 客户名称
            selectFields.add("SaleOrder.SettleCustomer.Code"); // 结算客户编码
            selectFields.add("SaleOrder.pubuserdefnvc1"); // 终端客户编码
            selectFields.add("SaleOrder.DeliveryDate"); // 交货日期
            selectFields.add("SaleOrder.OrigTaxAmount"); // 订单含税金额
            selectFields.add("SaleOrder.SaleOrderDetails.Warehouse.Name"); // 仓库名称
            selectFields.add("SaleOrder.SaleOrderDetails.Warehouse.Code"); // 仓库编码
            selectFields.add("SaleOrder.SaleOrderDetails.Inventory.Name"); // 商品名称
            selectFields.add("SaleOrder.SaleOrderDetails.Inventory.Code"); // 商品编码
            selectFields.add("SaleOrder.SaleOrderDetails.Inventory.Specification"); // 商品规格
            selectFields.add("SaleOrder.SaleOrderDetails.Inventory.InventoryClass.Name");//货品类别
//            selectFields.add("SaleOrder.SaleOrderDetails.Inventory.IsWeigh"); // 商品称重标识
            selectFields.add("SaleOrder.SaleOrderDetails.Unit.Name"); // 单位名称
            selectFields.add("SaleOrder.SaleOrderDetails.Quantity"); // 数量
            selectFields.add("SaleOrder.SaleOrderDetails.Unit2.Name"); // 辅助单位名称
            selectFields.add("SaleOrder.SaleOrderDetails.Quantity2"); // 辅助数量
            selectFields.add("SaleOrder.SaleOrderDetails.OrigDiscountPrice"); // 原币折扣单价
            selectFields.add("SaleOrder.SaleOrderDetails.OrigTaxPrice"); // 原币含税单价
            selectFields.add("SaleOrder.SaleOrderDetails.OrigDiscountAmount"); // 原币折扣额
            selectFields.add("SaleOrder.SaleOrderDetails.OrigTaxAmount"); // 原币含税金额
            selectFields.add("SaleOrder.SaleOrderDetails.DeliveryDate"); // 计划交货日期
            selectFields.add("SaleOrder.SaleOrderDetails.ID"); // 订单明细ID
            selectFields.add("SaleOrder.SaleOrderDetails.pubuserdefnvc2"); // 订单明细备注

            jsonObject.put("selectFields", selectFields);
//                System.out.println("sleect:"+jsonObject.getString("selectFields"));


            //获取时间---前一天->后一天
            JSONObject object_paramDic = new JSONObject();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String date_start = LocalDate.now().plusDays(-1).format(formatter);
            String date_end = LocalDate.now().plusDays(1).format(formatter);
            JSONObject object_start = new JSONObject();
            JSONObject object_end = new JSONObject();
            object_start.put("text", date_start);
            object_start.put("value", date_start);
            object_end.put("text", date_end);
            object_end.put("value", date_end);
            JSONArray array_param = new JSONArray();
            array_param.add(object_start);
            array_param.add(object_end);
//                object_paramDic.put("SaleOrder.DeliveryDate", array_param);//预计交货日期
            object_paramDic.put("SaleOrder.VoucherDate", array_param);//单据日期

            jsonObject.put("paramDic", object_paramDic);

            ResponseEntity<String> response = restClient.post().uri("/tplus/api/v2/SaleOrderOpenApi/FindVoucherList")
                    .accept(MediaType.APPLICATION_JSON)
                    .header("openToken", token.getToken())
                    .header("appKey", token.getAppKey())
                    .header("appSecret", token.getAppSecret())
                    .header("Content-Type", "application/json")
                    .body(jsonObject)
                    .retrieve()
                    .toEntity(String.class);
            String body = response.getBody();
            if (response.getStatusCode().is2xxSuccessful()) {
                JSONObject jsonObject_res = JSONObject.parseObject(body);
                String message = jsonObject_res.getString("message");
                String code = jsonObject_res.getString("code");

//                    JSONObject exception_obj = jsonObject_res.getJSONObject("exception");
//                    if (exception_obj != null){
//                        String exception = exception_obj.toString();
//                    }

//                System.out.println("body::" + body);

                if (code.equals("0")) {

                    JSONObject object_data = jsonObject_res.getJSONObject("data");
                    JSONArray array_rows = object_data.getJSONArray("Rows");


                    ArrayList<OrderSaleBean> list_orders = new ArrayList<>();


                    //是否启用双单位进行判断
                    SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(appkey);
                    for (Object item : array_rows) {

                        int index = 0;
                        JSONArray item_array = (JSONArray) item;
                        String orderState = item_array.getString(index++);//单据状态
                        if (orderState.contains("未审")) {
                            continue;
                        }

                        //湖南仁和--不支持单据执行状态查询----其他的支持
                        if (!appkey.equals("kjJsI55t")) {
                            String orderAllState = item_array.getString(index++); //单据整单状态
                            if (orderAllState.contains("已出库")) {
                                continue;
                            }
                        }

                        String orderCode = item_array.getString(index++);
                        String bizType = item_array.getString(index++);
                        Long orderId = Long.parseLong(item_array.getString(index++));
                        String bizDate = item_array.getString(index++);
                        bizDate = bizDate.replaceAll("/", "-");
                        String customerCode = item_array.getString(index++);
                        String customerName = item_array.getString(index++);
                        String jiesuanCustomerCode = item_array.getString(index++);//结算单位编码
                        String finalCustomerName = item_array.getString(index++);//终端客户名名称
                        String plainTime = item_array.getString(index++); //预计交货日期---表头
                        if (plainTime == null || plainTime.equals("")) {
                            plainTime = DateUtils.get_ymd();
                        } else {
                            plainTime = plainTime.replaceAll("/", "-");
                        }
                        String orderNetAmountWithTax = item_array.getString(index++);//含税订单金额
                        String wareHouserName = item_array.getString(index++);
                        String wareHouseCode = item_array.getString(index++);
                        if (StrUtil.isEmptyIfStr(wareHouseCode)) {
                            continue;
                        }
//                            System.out.println("ordercode" + ":"+orderCode+":"+wareHouseCode);
                        //湖南仁和---只需要0401这个仓库的单据----其他的不需要
                        if (appkey.equals("kjJsI55t") && !wareHouseCode.equals("0401")) {
                            continue;
                        }
                        String goodsName = item_array.getString(index++);
                        String goodsCode = item_array.getString(index++);
                        String goodsSpec = item_array.getString(index++);
                        String goodsCategory = item_array.getString(index++);
                        String transUomName = item_array.getString(index++);
                        BigDecimal transQty = item_array.getBigDecimal(index++);
                        String trans2UomName = item_array.getString(index++);
                        BigDecimal trans2Qty = item_array.getBigDecimal(index++);
                        BigDecimal price = item_array.getBigDecimal(index++);
                        BigDecimal netPriceWithTax = item_array.getBigDecimal(index++);//含税单价
                        String itemMoney = item_array.getString(index++);//不含税金额
                        String netAmountWithTax = item_array.getString(index++);//含税金额
                        if (StrUtil.isEmptyIfStr(netAmountWithTax)) {
                            netAmountWithTax = "0.00";
                        }
                        String plainTime2 = item_array.getString(index++);//预计交货日期---表体
                        Long itemId = Long.parseLong(item_array.getString(index++));
                        String itemMemo = item_array.getString(index++);//明细行备注

                        OrderSaleBean order = new OrderSaleBean();
                        order.setCode(orderCode);
                        order.setBizDate(bizDate);
                        order.setSoldToCustName(customerName);
                        order.setSoldToCustCode(customerCode);
                        order.setExpectedDeliveryDate(plainTime);
                        order.setNetAmountWithTax(orderNetAmountWithTax);
                        order.setBizTypeName(bizType);
                        order.setSettleCustomerCode(jiesuanCustomerCode);
                        order.setWarehouseCode(wareHouseCode);
                        order.setWarehouseName(wareHouserName); //仓库名称
                        order.setAppKey(appkey);
                        order.setOtherKey(orderId);


                        OrderItemSaleBean itemSale = new OrderItemSaleBean();
                        itemSale.setProductName(goodsName);
                        itemSale.setProductSpecNo(goodsSpec);
                        itemSale.setProductCode(goodsCode);
                        itemSale.setGoodsCategory(goodsCategory); //类别
                        itemSale.setPrice(price);
                        itemSale.setProductBaseUomName(transUomName);//主单位--使用销售单位
                        itemSale.setTransQty(transQty);
                        itemSale.setTransUomName(transUomName);
                        if (trans2Qty == null) {
                            trans2Qty = BigDecimal.ZERO;
                        }
                        itemSale.setTrans2Qty(trans2Qty);
                        itemSale.setWarehouseCode(wareHouseCode);//仓库编码
                        itemSale.setWarehouseName(wareHouserName);//仓库名称
                        itemSale.setOrderId(orderId);
                        itemSale.setComments(itemMemo);
                        itemSale.setBizDate(bizDate);
                        itemSale.setAppKey(appkey);
                        itemSale.setTrans2UomName(trans2UomName);
                        itemSale.setNetPriceWithTax(netPriceWithTax);
                        itemSale.setNetAmountWithTax(netAmountWithTax);
//                      itemSale.setNetAmountWithTax(new BigDecimal(netAmountWithTax));
//                      itemSale.setSoldToCustName(customerName);


                        if (!StrUtil.isEmptyIfStr(finalCustomerName)) {
                            itemSale.setSoldToCustName(finalCustomerName);//这里使用终端客户名换成呢个
                        } else {
                            itemSale.setSoldToCustName(customerName);
                        }

                        itemSale.setSoldToCustCode(customerCode);
                        itemSale.setVAvailSalesBaseQty(transQty.toPlainString());//基准数量
                        itemSale.setOtherKey(itemId);

                        List<OrderItemSaleBean> list_items = List.of(itemSale);
                        order.setList_items(list_items);
                        list_orders.add(order);
                    }
                    //处理数据
                    ArrayList<OrderSaleBean> list_result = new ArrayList<>();
                    Map<String, List<OrderSaleBean>> map_orderNo_list_orders = list_orders.stream().collect(Collectors.groupingBy(OrderSaleBean::getCode));
                    map_orderNo_list_orders.forEach((orderNo, list_orders_no) -> {
                        OrderSaleBean first_order = list_orders_no.get(0);
                        List<OrderItemSaleBean> list_items = list_orders_no.stream().flatMap(item -> item.getList_items().stream()).toList();
                        first_order.setList_items(list_items);
                        list_result.add(first_order);
                    });

                    //需要同步是否有单据进行了删除
                    List<OrderSaleBean> list_range_local = orderSaleService.lambdaQuery()
                            .between(OrderSaleBean::getBizDate, date_start, date_end)//要删除只能是已完成数量是0的---失败的,已上传的,---进行中的---都不能删除
                            .eq(OrderSaleBean::getFinishCount, 0)
                            .isNull(OrderSaleBean::getSplitOrderTime)//不能查询---已拆弹的母单
                            .isNull(OrderSaleBean::getPid)//不能查询子单
                            .eq(OrderSaleBean::getAppKey,appkey)//这里必须得有---好业财和T+--两边都得有---只能查询自己体内的ordersale
                            .list();
//                    List<Long> list_local_order_id = list_range_local.stream().map(OrderSaleBean::getOtherKey).toList();
                    List<Long> list_request_order_id = list_result.stream().map(OrderSaleBean::getOtherKey).toList();
                    //删除掉的order--找出来
                    List<OrderSaleBean> list_delete_order_ids = list_range_local.stream().filter(order -> !list_request_order_id.contains(order.getOtherKey())).toList();
                    //进行删除
                    boolean b = orderSaleService.removeBatchByIds(list_delete_order_ids);


                    //校验此订单本地是否已存在
                    for (OrderSaleBean newOrder : list_result) {

                        OrderSaleBean order_local = orderSaleService.getOriOrderByOtherKey(newOrder.getOtherKey(), appkey);
                        //本地存在
                        if (order_local != null) {
                            if (!StrUtil.isEmptyIfStr(order_local.getSplitOrderTime())) {
                                continue;
                            }
                            if (order_local.getFinishCount() == 0) {
//                                orderSaleService.removeById(order_local.getId());
//                                addSaleItem(appkey, newOrder, systemSettingBean);

                                //2.比较金额是否相等---不相等---则删除--重建----减少重建的次数
                                if (new BigDecimal(order_local.getNetAmountWithTax()).compareTo(new BigDecimal(newOrder.getNetAmountWithTax())) != 0) {
                                    //删除掉,然后重新增加
                                    System.out.println(order_local.getSoldToCustName() + "//" + order_local.getCode() + ":::单据明细有变动,重新创建!");
                                    orderSaleService.removeById(order_local.getId());
                                    addSaleItem(appkey, newOrder, systemSettingBean);
                                } else {
                                    continue;
                                }

                            } else {
                                continue;
                            }

                        } else {
                            addSaleItem(appkey, newOrder, systemSettingBean);

                        }

//                        if (order_local == null) {
//                            addSaleItem(appkey, newOrder, systemSettingBean);
//                        }
                    }
                    ;
                    return Result.success("远程同步成功");
                } else {
                    return Result.error(message);
                }

            } else {
//                    System.out.println("error::"+body);
                return Result.error("is2xxSuccessful != 2xx;body:" + body);
            }
//            } catch (Exception e) {
//                if (e.toString().contains("openToken已失效")) { //需要的是远程token
//                    tokenService.getToken_rpc(appkey);
//                }
//                return Result.error(e.toString());
//            }
        }

        return Result.error("远程同步失败");
    }

    private void addSaleItem(String appkey, OrderSaleBean newOrder, SystemSettingBean systemSettingBean) {
        newOrder.setCount(newOrder.getList_items().size());
        orderSaleService.handlerWeightCountAndPath(newOrder, appkey);
        orderSaleService.handlerVehicleAndDriver(newOrder, appkey);
        orderSaleService.save(newOrder);

        List<OrderItemSaleBean> list_items = newOrder.getList_items();
        for (OrderItemSaleBean item : list_items) {
            item.setOrderId(newOrder.getId());
            item.setPathName(newOrder.getPathName());
            item.setJp(PinyinHelperUtils.getPinYinHeadChar(item.getProductName()));
            orderItemSaleService.handlerWeightPrice(item, systemSettingBean.isOpenDoubleUnit());
        }
        orderItemSaleService.saveBatch(list_items);
    }

    public Result pushOrder(Long orderSaleId, int orderTransType) {

//        OrderSaleBean orderSale_local = orderSaleService.getById(orderSaleId);
//        if (orderSale_local.getAppKey().equals("kjJsI55t")) {
//            return Result.success("此单当前企业不需要回传!");
//        }

        Result result = switch (orderTransType) {
            case OrderTransType.XSD_TO_XSCHKD -> pushSaleStockoutOrder(orderSaleId);
            case OrderTransType.XSD_TO_XHD -> pushXiaoHuoOrder(orderSaleId);
            default -> Result.error("请配置单据转换方式");
        };
        //失败的话,重试机制加+1
//        if (!Objects.equals(result.getCode(), ResultCode.SUCCESS.getCode())) {
//            orderSaleService.addOrderSalePushFailRetryCount(orderSaleId);
//        }
        return result;
    }



    public Result updateSaleOrderItem(OrderItemSaleBean item, int orderTransType) {
        Result result = switch (orderTransType) {
            case OrderTransType.XSD_TO_XSCHKD -> updateSaleOrderItemStockout(item);
//            case OrderTransType.XSD_TO_XHD -> {}
            default -> Result.error("请配置单据转换方式");
        };
        return result;
    }

    //更改销售出库单明细
    private Result updateSaleOrderItemStockout(OrderItemSaleBean item) {
        try {
//        OrderItemSaleBean item = orderItemSaleService.getById(orderSaleItemId);
            OrderSaleBean order = orderSaleService.getById(item.getOrderId());
            //构建修改数据即可
            OrderSaleChukuUpdateDto dto = new OrderSaleChukuUpdateDto();
            dto.setCode(order.getCode2());
            dto.setTs(System.currentTimeMillis() + "");
            OrderSaleChukuUpdateDto.Item itemDto = dto.new Item();
//            itemDto.setID(item.getOtherKey() + "");
            itemDto.setID(14 + "");
            itemDto.setTs(System.currentTimeMillis() + "");
            itemDto.setStatus("2");//修改
            //分拣量
            String transQty = "0";
            if (item.isWeigh()) {
                transQty = item.getActualWeight();
            } else {
                transQty = item.getActualQuantity();
            }

            //修改数量
            itemDto.setQuantity(transQty);

            ArrayList<OrderSaleChukuUpdateDto.Item> list = new ArrayList<>();
            list.add(itemDto);
            dto.setRDRecordDetails(list);
            JSONObject jsonObject_content = (JSONObject) JSON.toJSON(dto);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("dto", jsonObject_content);

//            System.out.println("jsoon::" +jsonObject.toString() );


            //发起网络请求
            Result result_token = tokenService.getToken(order.getAppKey());
            if (result_token.getCode() == 200) {
                Token token = (Token) result_token.getData();
                ResponseEntity<String> response = restClient.post().uri("/tplus/api/v2/SaleDispatchOpenApi/Update").accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(jsonObject).retrieve().toEntity(String.class);


                String body = response.getBody();
                System.out.println("修改结果::" + body);
                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject jsonObject2 = JSON.parseObject(body);

                } else {
                    log.info("t+修改失败:" + body);
                    return Result.error("is2xxSuccessful != 2xx;body:" + body);
                }
            }
        } catch (Exception e) {
//            throw new RuntimeException(e);
            return Result.error(e.toString());
        }


        return null;
    }


    private Result pushSaleStockoutOrder(Long orderSaleId) {
        OrderSaleBean order = orderSaleService.getById(orderSaleId);
        List<OrderItemSaleBean> list_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, orderSaleId));
        try {
            //1.查询今天的,已上传的,有多少个
            String today_ymd = DateUtils.get_ymd();//不能以单据上的日期进行计算---7.9号的单子,今天上传,那么查到数据量与今天的编码日期是有重复的
            long count_synced = orderSaleService.count(new LambdaQueryWrapper<OrderSaleBean>().eq(OrderSaleBean::getAppKey, order.getAppKey()).like(OrderSaleBean::getUploadTime, today_ymd) //查询今天上传了多少
                    .eq(OrderSaleBean::isSynced, true));
            String temp_code = String.format("%04d", 500 + count_synced);//从500开始算起

            OrderSaleChukuDto order_t = new OrderSaleChukuDto();
            //获取年和月
            String code = "IO-" + DateUtils.get_ymd() + "-" + temp_code;
            order_t.setExternalCode(code);
            order_t.getPartner().setCode(order.getSoldToCustCode());
            order_t.getSettleCustomer().setCode(order.getSettleCustomerCode());
            order_t.setVoucherDate(today_ymd);
//            order_t.getBusiType().setCode(order.getBizTypeName());
            order_t.getBusiType().setCode("15");//15：普通销售  16：销售退货
            order_t.getWarehouse().setCode(order.getWarehouseCode());

            //明细
            List<OrderSaleChukuDto.RDRecordDetail> list_items_t = order_t.getRDRecordDetails();
            List<String> list_lost_goods = new ArrayList<>();

            for (OrderItemSaleBean item : list_items) {
                OrderSaleChukuDto.RDRecordDetail item_t = new OrderSaleChukuDto.RDRecordDetail();
                item_t.getInventory().setCode(item.getProductCode());
                //分拣量
                String transQty = "0";
                if (item.isWeigh()) {
                    transQty = item.getActualWeight();
                } else {
                    transQty = item.getActualQuantity();
                }
                item_t.setBaseQuantity(transQty);
                //如果数量是0--就跳过
                if (new BigDecimal(transQty).compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println(DateUtils.get_hms2() + ":" + item.getProductName() + "-" + transQty + ":缺货跳过");
                    list_lost_goods.add(item.getProductName());
                    continue;
                }


                item_t.setIdsourcevouchertype(43);
                item_t.setSourceVoucherCode(order.getCode());
                item_t.setSourceVoucherDetailId(item.getOtherKey());
                list_items_t.add(item_t);
            }

            //有缺货的话,写备注
            if (!list_lost_goods.isEmpty()) {
                String str_lost_goodsName = String.join(",", list_lost_goods);
                order_t.setMemo("缺货商品共" + list_lost_goods.size() + "个,明细为:" + str_lost_goodsName);
            }


            JSONObject json_param = new JSONObject();
            String jsonString = JSON.toJSONString(order_t);
            json_param.put("dto", JSON.parseObject(jsonString));

            //开始上传
            Result result_token = tokenService.getToken(order.getAppKey());
            if (result_token.getCode() == 200) {
                Token token = (Token) result_token.getData();
                ResponseEntity<String> response = restClient.post().uri("/tplus/api/v2/SaleDispatchOpenApi/Create").accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(json_param).retrieve().toEntity(String.class);
                String body = response.getBody();
//                System.out.println("上传结果::" + body);
                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject jsonObject = JSON.parseObject(body);
                    String code_res = jsonObject.getString("code");
                    String message = jsonObject.getString("message");
                    //                JSONObject exception_obj = jsonObject.getJSONObject("exception");
                    //                if (exception_obj != null) {
                    //                    String exception = exception_obj.toString();
                    //                }
                    if (code_res.equals("0")) {
                        JSONObject jsonobject_data = jsonObject.getJSONObject("data");
                        //更新单据为已同步
                        order.setSynced(true);
                        order.setFinishCount(order.getCount());//确保同步
                        order.setUploadTime(DateUtils.get_hms2());
                        //返回结果进行同步
                        order.setCode2(jsonobject_data.getString("Code"));
                        order.setId2(jsonobject_data.getLongValue("ID"));
                        order.setExternalCode(jsonobject_data.getString("ExternalCode"));

                        orderSaleService.updateById(order);
                        return Result.success("同步成功");
                    } else {
                        log.info("t上传失败1:" + message);
                        return Result.error(message);
                    }
                } else {
                    log.info("t上传失败2:" + body);
                    return Result.error("is2xxSuccessful != 2xx;body:" + body);
                }
            } else {
                return result_token;
            }
        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) { //需要的是远程token
                tokenService.getToken_rpc(order.getAppKey());
            }
            return Result.error(e.toString());
        }
//        log.info("t同步失败");
//        return Result.error("同步失败");
    }

    private Result pushXiaoHuoOrder(Long orderSaleId) {
        OrderSaleBean order = orderSaleService.getById(orderSaleId);
        List<OrderItemSaleBean> list_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, orderSaleId));
//        try {
        //1.查询今天的,已上传的,有多少个
        String today_ymd = DateUtils.get_ymd();//不能以单据上的日期进行计算---7.9号的单子,今天上传,那么查到数据量与今天的编码日期是有重复的
        long count_synced = orderSaleService.count(new LambdaQueryWrapper<OrderSaleBean>()
                .eq(OrderSaleBean::getAppKey, order.getAppKey())
                .like(OrderSaleBean::getUploadTime, today_ymd) //查询今天上传了多少
                .eq(OrderSaleBean::isSynced, true));
        String temp_code = String.format("%04d", 500 + count_synced);//从500开始算起


        TPlusXiaoHuoOrderDto dto = new TPlusXiaoHuoOrderDto();
        //获取年和月
        String code = "SA-" + DateUtils.get_ymd() + "-" + temp_code;
        dto.setExternalCode(code);
        dto.getBusinessType().setCode("15"); //15：普通销售  16：销售退货
        dto.getCustomer().setCode(order.getSoldToCustCode());//客户编码
        dto.getWarehouse().setCode(order.getWarehouseCode());//仓库编码
//            dto.setDiscountRate("0");//整单折扣率
        List<TPlusXiaoHuoOrderDto.SaleDeliveryDetailDTO> details = dto.getSaleDeliveryDetails();//销货单明细
        List<String> list_lost_goods = new ArrayList<>();

        for (OrderItemSaleBean item : list_items) {
            TPlusXiaoHuoOrderDto.SaleDeliveryDetailDTO detail = new TPlusXiaoHuoOrderDto.SaleDeliveryDetailDTO();
            if (!StrUtil.isEmptyIfStr(item.getWarehouseCode())) {
                detail.getWarehouse().setCode(item.getWarehouseCode());//仓库信息
            }
            detail.getInventory().setCode(item.getProductCode());//存货编码
            detail.getUnit().setName(item.getTransUomName());//单位1
//            detail.getUnit2().setName(item.getTrans2UomName());//单位2
//            detail.getUnit2().setName(item.getTransUomName());//单位2


            //批号--生产日期---这里是销货单---当后台设置了先进先出---那么这里就不需要手动设置日期和批号了---T+会自动寻找的
//            detail.setProductionDate(DateUtils.get_ymd()); //生产日期
//            String uuid = RandomUtil.randomString(6);
//            detail.setBatch(uuid);//批号----6位的批号


            String transQty = "0";
            if (item.isWeigh()) { //数量  普通销售时,设置正数；销售退货时，设置负数
                transQty = item.getActualWeight();
            } else {
                transQty = item.getActualQuantity();
            }
            //如果数量是0--就跳过
            if (new BigDecimal(transQty).compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println(DateUtils.get_hms2() + ":" + item.getProductName() + "-" + transQty + ":缺货跳过");
                list_lost_goods.add(item.getProductName());
                continue;
            }
            detail.setQuantity(transQty);//数量
            detail.setOrigPrice(item.getPrice().toString());//单价
            //计算报价
//            if (item.getDiscount() != null) { //折扣计算
//                BigDecimal curr_price = item.getPrice().multiply(item.getDiscount());
//                detail.setOrigTaxPrice(item.getPrice().toPlainString());
////                    detail.setOrigDiscountPrice(curr_price.toPlainString()); //折扣后的单价--这个是无效的--后台会计算
//
//                detail.setDiscountRate(item.getDiscount().toPlainString());//折扣率
//                //折扣金额计算
//                BigDecimal count_dex = new BigDecimal(transQty).subtract(item.getSettleCount());
//                BigDecimal discountAmount = item.getPrice().multiply(count_dex).setScale(2, RoundingMode.HALF_UP);
//                detail.setOrigDiscount(discountAmount.toPlainString());
////                    BigDecimal dexPrice = curr_price.subtract(item.getPrice());
////                    BigDecimal discountAmount = new BigDecimal(transQty).multiply(dexPrice).setScale(2, RoundingMode.HALF_UP);
////                    detail.setOrigDiscount(discountAmount.toPlainString());//折扣金额
//
//            }

            if (item.getTaxPct() != null) {
                detail.setTaxRate(item.getTaxPct().toString());//税率
            }
            detail.setIsPresent(false);//是否赠品
            detail.setIdsourcevouchertype(43);//来源单据类型  43:销售订单  104:销货单  19:销售出库单
            detail.setSourceVoucherCode(order.getCode());//来源单据编码
            detail.setSourceVoucherDetailId(item.getOtherKey().toString());//来源单据明细ID

            details.add(detail);
        }
        //有缺货的话,写备注
        if (!list_lost_goods.isEmpty()) {
            String str_lost_goodsName = String.join(",", list_lost_goods);
            dto.setMemo("缺货商品共" + list_lost_goods.size() + "个,明细为:" + str_lost_goodsName);
        }
        JSONObject json_param = new JSONObject();
        String jsonString = JSON.toJSONString(dto);
        json_param.put("dto", JSON.parseObject(jsonString));

//        System.out.println("上传参数::" + json_param.toJSONString());
        //开始上传
        Result result_token = tokenService.getToken(order.getAppKey());
        if (result_token.getCode() == 200) {
            Token token = (Token) result_token.getData();
            ResponseEntity<String> response = restClient.post().uri("/tplus/api/v2/SaleDeliveryOpenApi/Create").accept(MediaType.APPLICATION_JSON)
//            ResponseEntity<String> response = restClient.post().uri("tplus/api/v2/saleDelivery/Create").accept(MediaType.APPLICATION_JSON)
                    .header("openToken", token.getToken())
                    .header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret())
                    .header("Content-Type", "application/json")
                    .body(json_param).retrieve().toEntity(String.class);
            String body = response.getBody();
            if (response.getStatusCode().is2xxSuccessful()) { //需要关联的
                JSONObject jsonObject = JSON.parseObject(body);
                Integer code_res = jsonObject.getIntValue("code");
                String message = jsonObject.getString("message");
                if (code_res == 0) {
                    JSONObject jsonobject_data = jsonObject.getJSONObject("data");
                    //更新单据为已同步
                    order.setSynced(true);
                    order.setFinishCount(order.getCount());//确保同步
                    order.setUploadTime(DateUtils.get_hms2());
                    //返回结果进行同步
                    order.setCode2(jsonobject_data.getString("Code"));
                    order.setId2(jsonobject_data.getLongValue("ID"));
                    order.setExternalCode(jsonobject_data.getString("ExternalCode"));

                    orderSaleService.updateById(order);
                    return Result.success("同步成功");
                } else {
                    log.info("t上传失败1:" + message);
                    return Result.error(message);
                }
            } else {
                log.info("t上传失败2:" + body);
                return Result.error("is2xxSuccessful != 2xx;body:" + body);
            }

        } else {
            return result_token;
        }
//        } catch (Exception e) {
//            if (e.toString().contains("openToken已失效")) { //需要的是远程token
//                tokenService.getToken_rpc(order.getAppKey());
//            }
//            return Result.error(e.toString());
//        }

//        log.info("t同步失败");
//        return Result.error("同步失败");
    }


    public Result listGoods(String appKey) {
        try {
            Result result_token = tokenService.getToken(appKey);
            if (result_token.getCode() != 200) {
                return result_token;
            }
            Token token = (Token) result_token.getData();
            String ts = "";
//            String param = """
//                    {
//                        "param": {
//                            "pageSize":"1000",
//                            "SelectFields": "ID,Code,Name,Specification,IsWeigh, InventoryClass.Code,InventoryClass.Name,Unit.Code,Unit.Name,Warehouse.Code,Warehouse.Name,RetailPriceNew,taxrate.name,ts"
//                        }
//                    }
//                    """;


            JSONObject param_head = new JSONObject();
            JSONObject param = new JSONObject();
            param.put("pageSize", 1000);
            param.put("Disabled", false);
            param.put("SelectFields", "ID,Code,Name,Specification,IsWeigh, InventoryClass.Code,InventoryClass.Name,Unit.Code,Unit.Name,Warehouse.Code,Warehouse.Name,RetailPriceNew,taxrate.name,ts");
            param_head.put("param", param);
            do {
                if (!StrUtil.isEmptyIfStr(ts)) {
                    param.put("ts", ts);
                }
                ResponseEntity<String> response = restClient.post().uri("/tplus/api/v2/inventory/Query").accept(MediaType.APPLICATION_JSON)
                        .header("openToken", token.getToken())
                        .header("appKey", token.getAppKey())
                        .header("appSecret", token.getAppSecret())
                        .header("Content-Type", "application/json")
                        .body(param_head)
                        .retrieve().toEntity(String.class);
                String body = response.getBody();
//               System.out.println("货品内容::" + body);
                if (!response.getStatusCode().is2xxSuccessful()) {
                    return Result.error(response.getBody());
                }
                List<Goods> list_goods_local = goodsService.listByAppKey(appKey);
                Map<Long, Long> map_otherId_id = list_goods_local.stream().collect(Collectors.toMap(Goods::getOtherId, Goods::getId));
                List<TPlusGoodsDto> list = JSON.parseArray(body, TPlusGoodsDto.class);

                if (list.size() == 1000) {
                    ts = list.get(list.size() - 1).getTs();
                } else {
                    ts = "";
                }
                //依据类别获取需要的货品--设置
                SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(appKey);
                List<String> list_need_goodstypes = new ArrayList<>();
                if (systemSettingBean != null &&  !StrUtil.isEmptyIfStr( systemSettingBean.getNeedGoodsTypes())){
                    list_need_goodstypes = Arrays.asList(systemSettingBean.getNeedGoodsTypes().split(","));
                }

                ArrayList<Goods> list_goods = new ArrayList<>();
                for (TPlusGoodsDto dto : list) {
                    Goods goods = new Goods();

                    //类别
                    TPlusGoodsDto.InventoryClassInfo inventoryClass = dto.getInventoryClass();
                    if (inventoryClass != null) {
                        if (list_need_goodstypes.contains(inventoryClass.getName())){
                            goods.setParentName(inventoryClass.getName());
                        }else{
                            continue;
                        }
                    }else{
                        continue;
                    }
                    goods.setOtherId(dto.getID());
                    goods.setCode(dto.getCode());
                    goods.setName(dto.getName());
                    goods.setSpecNo(dto.getSpecification());
                    goods.setWeigh(dto.isIsWeigh());//称重标识

                    //单位
                    TPlusGoodsDto.UnitInfo unit = dto.getUnit();
                    goods.setBaseUomName(unit.getName());
                    goods.setBaseUomCode(unit.getCode());
                    //仓库
                    TPlusGoodsDto.WarehouseInfo warehouse = dto.getWarehouse();
                    if (warehouse != null) {
                        goods.setDefaultWarehouseName(warehouse.getName());
                        goods.setDefaultWarehouseCode(warehouse.getCode());
                    }

                    goods.setBaseUomRetailPrice(dto.getRetailPriceNew());
                    TPlusGoodsDto.TaxRateInfo taxrate = dto.getTaxrate();
                    if (taxrate != null) {
                        String name = taxrate.getName();
                        if (!StrUtil.isEmptyIfStr(name)) {
                            goods.setTaxRate(new BigDecimal(name));
                        }
                    }

                    goods.setAppKey(appKey);
                    if (map_otherId_id.containsKey(dto.getID())) {
                        goods.setId(map_otherId_id.get(dto.getID()));
                    }
                    list_goods.add(goods);
                }
                //1.将旧的数据都删除掉---然后插入新的数据
                //进行存储
                goodsService.saveOrUpdateBatch(list_goods);
            } while (!StrUtil.isEmptyIfStr(ts));//ts不为空
            return Result.success();


        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) { //需要的是远程token
                tokenService.getToken_rpc(appKey);
            }
            return Result.error(e.toString());
        }
    }

    public Result listCustomerPrice(String appKey) {
        try {
            Result result_token = tokenService.getToken(appKey);
            if (result_token.getCode() != 200) {
                return result_token;
            }
            Token token = (Token) result_token.getData();
            String param = """
                    {
                        "param": {
                           "pageSize":6666,
                           "pageindex":1
                        }
                    }
                    """;


            ResponseEntity<String> response = restClient.post().uri("/tplus/api/v2/CustomerInventoryPriceWithoutFormula/Query").accept(MediaType.APPLICATION_JSON)
                    .header("openToken", token.getToken())
                    .header("appKey", token.getAppKey())
                    .header("appSecret", token.getAppSecret())
                    .header("Content-Type", "application/json")
                    .body(param)
                    .retrieve().toEntity(String.class);
            String body = response.getBody();
            System.out.println("客户价格本::" + body);
            if (!response.getStatusCode().is2xxSuccessful()) {
                return Result.error(response.getBody());
            }

            JSONObject jsonObject = JSON.parseObject(body);
            int code = jsonObject.getIntValue("code");
            if (code != 0) {
                return Result.error(jsonObject.getString("message"));
            }


            List<CustomerPrice> list_goods_local = customerPriceService.listByAppKey(appKey);
            Map<Long, Long> map_otherId_id = list_goods_local.stream().collect(Collectors.toMap(CustomerPrice::getOtherId, CustomerPrice::getId));
            //正确数据
            JSONArray jsonArray = jsonObject.getJSONArray("CustomerInventoryPriceList");
            List<CustomerPriceDto> list = JSON.parseArray(jsonArray.toJSONString(), CustomerPriceDto.class);


            ArrayList<CustomerPrice> list_goods = new ArrayList<>();
            for (CustomerPriceDto dto : list) {
                CustomerPrice customerPrice = new CustomerPrice();
                customerPrice.setOtherId(dto.getID());
                //客户
                CustomerPriceDto.Customer customer = dto.getCustomer();
                customerPrice.setCustomerCode(customer.getCode());
                customerPrice.setCustomerName(customer.getName());
                customerPrice.setCustomerId(customer.getID());
                //货品
                CustomerPriceDto.Inventory inventory = dto.getInventory();
                customerPrice.setProductCode(inventory.getCode());
                customerPrice.setProductName(inventory.getName());
                customerPrice.setProductId(inventory.getID());
                customerPrice.setSpec(inventory.getSpecification());

                //更新时间
                customerPrice.setChanjetUpdateTime(dto.getUpdated());

                //单位
                CustomerPriceDto.Unit unit = dto.getUnit();
                customerPrice.setUnitName(unit.getName());
                customerPrice.setUnitCode(unit.getCode());
                //价格
                customerPrice.setTransactionPrice(dto.getTransactionPriceFormula());

                //进行更新
                customerPrice.setAppKey(appKey);
                if (map_otherId_id.containsKey(dto.getID())) {
                    customerPrice.setId(map_otherId_id.get(dto.getID()));
                }
                list_goods.add(customerPrice);
            }
            //1.将旧的数据都删除掉---然后插入新的数据
            //进行存储
            customerPriceService.saveOrUpdateBatch(list_goods);
            return Result.success();


        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) { //需要的是远程token
                tokenService.getToken_rpc(appKey);
            }
            return Result.error(e.toString());
        }


    }

    public Result listPurchaseOrder(String appkey) {
        Result result_token = tokenService.getToken(appkey);
        if (result_token.getCode() == 200) {
            Token token = (Token) result_token.getData();
            // 创建主 JSON 对象
            JSONObject jsonObject = new JSONObject();
            // 添加基本字段
            jsonObject.put("pageSize", 6666);
            jsonObject.put("pageIndex", 0);

            // 添加 selectFields 数组
            JSONArray selectFields = new JSONArray();
            selectFields.add("PurchaseOrder.VoucherState.Name");                               // 单据状态名称
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.CountQuantity");              // 累计执行数量
            selectFields.add("PurchaseOrder.ID");                                              // 单据ID
            selectFields.add("PurchaseOrder.Code");                                            // 单据编码
            selectFields.add("PurchaseOrder.Partner.Name");                                    // 供应商名称
            selectFields.add("PurchaseOrder.Partner.Code");                                    // 供应商编码
            selectFields.add("PurchaseOrder.VoucherDate");                                     // 单据日期
            selectFields.add("PurchaseOrder.OrigTotalTaxAmount");                              // 原币含税金额合计
            selectFields.add("PurchaseOrder.Warehouse.Name");                                  // 仓库名称
            selectFields.add("PurchaseOrder.Warehouse.Code");                                  // 仓库编码
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.ID");                         // 明细ID
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.Inventory.Name");             // 商品名称
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.Inventory.Code");             // 商品编码
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.Inventory.Specification");    // 商品规格
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.DiscountPrice");              // 本币单价（折扣价）
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.OrigTaxAmount");              // 原币含税金额
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.Quantity");                   // 数量
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.Unit.Name");                  // 计量单位
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.Quantity2");                  // 数量2
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.Unit2.Name");                 // 计量单位2

            selectFields.add("PurchaseOrder.PurchaseOrderDetails.Warehouse.Code");             // 明细仓库编码
            selectFields.add("PurchaseOrder.PurchaseOrderDetails.Warehouse.Name");             // 明细仓库名称

            jsonObject.put("selectFields", selectFields);

            // 获取时间---前一天->后一天
            JSONObject object_paramDic = new JSONObject();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String date_start = LocalDate.now().plusDays(-1).format(formatter);
            String date_end = LocalDate.now().plusDays(1).format(formatter);
            JSONObject object_start = new JSONObject();
            JSONObject object_end = new JSONObject();
            object_start.put("text", date_start);
            object_start.put("value", date_start);
            object_end.put("text", date_end);
            object_end.put("value", date_end);
            JSONArray array_param = new JSONArray();
            array_param.add(object_start);
            array_param.add(object_end);
            object_paramDic.put("PurchaseOrder.VoucherDate", array_param); // 单据日期

            jsonObject.put("paramDic", object_paramDic);


            ResponseEntity<String> response = restClient.post().uri("/tplus/api/v2/PurchaseOrderOpenApi/FindVoucherList")
                    .accept(MediaType.APPLICATION_JSON)
                    .header("openToken", token.getToken())
                    .header("appKey", token.getAppKey())
                    .header("appSecret", token.getAppSecret())
                    .header("Content-Type", "application/json")
                    .body(jsonObject)
                    .retrieve()
                    .toEntity(String.class);
            String body = response.getBody();
//            System.out.println(body);
            if (response.getStatusCode().is2xxSuccessful()) {
                JSONObject jsonObject_res = JSONObject.parseObject(body);
                String message = jsonObject_res.getString("message");
                String code = jsonObject_res.getString("code");

                if (code.equals("0")) {
                    JSONObject object_data = jsonObject_res.getJSONObject("data");
                    JSONArray array_rows = object_data.getJSONArray("Rows");

                    ArrayList<OrderPurchase> list_orders = new ArrayList<>();
                    //是否启用双单位进行判断
                    SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(appkey);
                    for (Object item : array_rows) {
                        int index = 0;
                        JSONArray item_array = (JSONArray) item;

                        String orderState = item_array.getString(index++);          // 单据状态名称
                        String countQuantity = item_array.getString(index++);       // 累计执行数量

                        if (orderState.contains("未审")) {
                            continue;
                        }


                        Long purchaseOrderId = item_array.getLong(index++);           // 单据ID
                        String orderCode = item_array.getString(index++);                 // 单据编码
                        String partnerName = item_array.getString(index++);               // 供应商名称
                        String partnerCode = item_array.getString(index++);               // 供应商编码
                        String bizDate = item_array.getString(index++);               // 单据日期
                        bizDate = bizDate.replaceAll("/","-");
                        BigDecimal origTotalTaxAmount = item_array.getBigDecimal(index++);        // 原币含税金额合计
                        String warehouseName = item_array.getString(index++);             // 仓库名称
                        String warehouseCode = item_array.getString(index++);             // 仓库编码

//                        if (StrUtil.isEmptyIfStr(warehouseCode)){
//                            continue;
//                        }


                        Long detailId = item_array.getLong(index++);                  // 明细ID
                        String inventoryName = item_array.getString(index++);             // 商品名称
                        String inventoryCode = item_array.getString(index++);             // 商品编码
                        String specification = item_array.getString(index++);             // 商品规格
                        BigDecimal discountPrice = item_array.getBigDecimal(index++);             // 本币单价（折扣价）
                        BigDecimal origTaxAmount = item_array.getBigDecimal(index++);             // 原币含税金额
                        BigDecimal quantity = item_array.getBigDecimal(index++);                  // 数量
                        String unitName = item_array.getString(index++);                  // 计量单位
                        BigDecimal quantity2 = item_array.getBigDecimal(index++);                 // 数量2
                        String unit2Name = item_array.getString(index++);                 // 计量单位2
                        String detailWarehouseCode = item_array.getString(index++);       // 明细仓库编码
                        String detailWarehouseName = item_array.getString(index++);       // 明细仓库名称


                        OrderPurchase order = new OrderPurchase();
                        order.setAppKey(appkey);
                        order.setOtherKey(purchaseOrderId);
                        order.setCode(orderCode);
                        order.setSupplierName(partnerName);
                        order.setSupplierCode(partnerCode);
                        order.setBizDate(bizDate);
                        order.setOrigTotalTaxAmount(origTotalTaxAmount);
                        order.setWarehouseName(warehouseName);
                        order.setWarehouseCode(warehouseCode);


                        OrderItemPurchase itemPurchase = new OrderItemPurchase();
                        itemPurchase.setAppKey(appkey);
                        itemPurchase.setOtherKey(detailId);
                        itemPurchase.setProductName(inventoryName);
                        itemPurchase.setProductCode(inventoryCode);
                        itemPurchase.setProductSpecNo(specification);
                        itemPurchase.setPrice(discountPrice);
                        itemPurchase.setNetPriceWithTax(discountPrice);
                        itemPurchase.setNetAmountWithTax(origTaxAmount);
                        itemPurchase.setTransQty(quantity);
                        itemPurchase.setTransUomName(unitName);
                        if (quantity2 == null) {
                            quantity2 = BigDecimal.ZERO;
                        }
                        itemPurchase.setTrans2Qty(quantity2);
                        itemPurchase.setTrans2UomName(unit2Name);
                        itemPurchase.setWarehouseCode(detailWarehouseCode);
                        itemPurchase.setWarehouseName(detailWarehouseName);



                        List<OrderItemPurchase> list_items = List.of(itemPurchase);
                        order.setList_items(list_items);
                        list_orders.add(order);
                    }
                    //处理数据
                    ArrayList<OrderPurchase> list_result = new ArrayList<>();
                    Map<String, List<OrderPurchase>> map_orderNo_list_orders = list_orders.stream().collect(Collectors.groupingBy(OrderPurchase::getCode));
                    map_orderNo_list_orders.forEach((orderNo, list_orders_no) -> {
                        OrderPurchase first_order = list_orders_no.get(0);
                        List<OrderItemPurchase> list_items = list_orders_no.stream().flatMap(item -> item.getList_items().stream()).toList();
                        first_order.setList_items(list_items);
                        list_result.add(first_order);
                    });

                    //需要同步是否有单据进行了删除
                    List<OrderPurchase> list_range_local = orderPurchaseService.lambdaQuery()
                            .between(OrderPurchase::getBizDate, date_start, date_end)//要删除只能是已完成数量是0的---失败的,已上传的,---进行中的---都不能删除
                            .eq(OrderPurchase::getFinishCount, 0)
                            .isNull(OrderPurchase::getSplitOrderTime)//不能查询---已拆弹的母单
                            .isNull(OrderPurchase::getPid)//不能查询子单
                            .list();
//                    List<Long> list_local_order_id = list_range_local.stream().map(OrderPurchase::getOtherKey).toList();

                    List<Long> list_request_order_id = list_result.stream().map(OrderPurchase::getOtherKey).toList();
                    List<OrderPurchase> list_orders_delete = list_range_local.stream().filter(order -> !list_request_order_id.contains(order.getOtherKey())).toList();
                    //进行删除
                    boolean b = orderPurchaseService.removeBatchByIds(list_orders_delete);
//                    boolean b = orderPurchaseService.removeByIds(list_orders_delete);

                    //校验此订单本地是否已存在
                    for (OrderPurchase newOrder : list_result) {

                        OrderPurchase order_local = orderPurchaseService.getOriOrderByOtherKey(newOrder.getOtherKey(), appkey);
                        //本地存在
                        if (order_local != null) {
                            if (!StrUtil.isEmptyIfStr(order_local.getSplitOrderTime())) {
                                continue;
                            }
                            if (order_local.getFinishCount() == 0) {
//                                orderSaleService.removeById(order_local.getId());
//                                addSaleItem(appkey, newOrder, systemSettingBean);

                                //2.比较金额是否相等---不相等---则删除--重建----减少重建的次数
                                if (order_local.getOrigTotalTaxAmount().compareTo(newOrder.getOrigTotalTaxAmount()) != 0) {
                                    //删除掉,然后重新增加
                                    System.out.println(order_local.getSupplierName() + "//" + order_local.getCode() + ":::单据明细有变动,重新创建!");
                                    orderPurchaseService.removeById(order_local.getId());
                                    addPurchaseItem(appkey, newOrder, systemSettingBean);
                                } else {
                                    continue;
                                }

                            } else {
                                continue;
                            }

                        } else {
                            addPurchaseItem(appkey, newOrder, systemSettingBean);

                        }
                    }

                    return Result.success("远程同步成功");
                }else{
                    return Result.error(message);
                }

            }else{
                return Result.error("is2xxSuccessful != 2xx;body:" + body);
            }

        }

        return Result.error("远程同步失败");
    }

    private void addPurchaseItem(String appkey, OrderPurchase newOrder, SystemSettingBean systemSettingBean) {
        newOrder.setCount(newOrder.getList_items().size());
        //绑定标品/非标品--路线---这里不考虑
        //  orderSaleService.handlerWeightCountAndPath(newOrder, appkey);
        //绑定司机
//        orderSaleService.handlerVehicleAndDriver(newOrder, appkey);
        orderPurchaseService.save(newOrder);

        List<OrderItemPurchase> list_items = newOrder.getList_items();
        for (OrderItemPurchase item : list_items) {
            item.setOrderId(newOrder.getId());
            item.setBizDate(newOrder.getBizDate());
            item.setSupplierName(newOrder.getSupplierName());
            item.setSupplierCode(newOrder.getSupplierCode());


            orderItemPurchaseService.handlerWeightPrice(item, systemSettingBean.isOpenDoubleUnit());
        }
        orderItemPurchaseService.saveBatch(list_items);






    }


    public Result pushOrderPurchase(Long orderSaleId, int orderTransType) {
        return  switch (orderTransType) {
            case OrderTransType.CGD_TO_DHD -> pushArrivalOrder(orderSaleId);
            default -> Result.error("请配置单据转换方式");
        };

    }

    private Result pushArrivalOrder(Long orderId) {
        OrderPurchase order = orderPurchaseService.getById(orderId);

        List<OrderItemPurchase> list_items = orderItemPurchaseService.lambdaQuery().eq(OrderItemPurchase::getOrderId, orderId).list();

        OrderArrivalDto dto = new OrderArrivalDto();

       dto.setExternalCode(order.getCode());
       dto.setVoucherDate(DateUtils.get_ymd());


       dto.getPartner().setCode(order.getSupplierCode());//供应商
        dto.getBusinessType().setCode("QMT01");//QMT01：采购到货; QMT02：采购到货退回; QMT03：生产报检; QMT04：生产报检退回; QMT05：委外报检 ; QMT06：委外报检退回

        for (OrderItemPurchase item : list_items) {
            OrderArrivalDto.QualityArrivalDetail detail  = new OrderArrivalDto.QualityArrivalDetail();
            detail.setIdSourceVoucherType("27"); //采购订单：27  检验单：50067
            detail.setSourceVoucherId(order.getOtherKey()); //来源单据id
            detail.setSourceVoucherDetailId(item.getOtherKey());//来源明细行id


            //自定义项--使用

            if (item.getActualWeight() != null){
                detail.getDynamicPropertyKeys().add("pubuserdefdecm2");   //公用数值2-----毛重
                detail.getDynamicPropertyValues().add(item.getActualWeight().toPlainString());
            }

            detail.getDynamicPropertyKeys().add("pubuserdefdecm3");   //公用数值3-----单件皮重的值
            detail.getDynamicPropertyValues().add(item.getSingleTareWeight().toPlainString());


            if (item.getActualQuantity() != null){
                detail.getDynamicPropertyKeys().add("pubuserdefdecm4");   //公用数值4-----到货件数
                detail.getDynamicPropertyValues().add(item.getActualQuantity().toPlainString());
            }






            detail.getInventory().setCode(item.getProductCode());
            detail.getWarehouse().setCode(item.getWarehouseCode());
//            detail.getUnit().setName(item.getTransUomName()); //采购单位；如果是关联其他单据，可不传（直接就从关联信息上取了）

            //分拣量---quantity2--设置是无效的---需要通过回传比例来设置
            if (item.isWeigh()) {
                detail.setQuantity(item.getActualWeight());

                if (item.isHasDoubleUnit()){
                    if (item.getSingleTareWeight().compareTo(BigDecimal.ZERO) > 0){
                        //重新计算quantity
                        //quantity = 毛重 - 单件皮重 * 实收数量
                        //a.单件皮重 * 实收数量
                        BigDecimal bg_total_pizhong = item.getSingleTareWeight().multiply(item.getActualQuantity());
                        BigDecimal bg_net_weight = item.getActualWeight().subtract(bg_total_pizhong).setScale(2,RoundingMode.DOWN);
                        detail.setQuantity(bg_net_weight);
                    }

                    //设置数量2-----quantity2----是无效的--需要传递一个比例过去
                    detail.setUnitExchangeRate(detail.getQuantity().divide(item.getActualQuantity(),2, RoundingMode.DOWN));

                }
            } else {
                detail.setQuantity(item.getActualQuantity());
            }

//            detail.setQuantity(transQty); //数量

            //如果数量是0--就跳过
            if (detail.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println(DateUtils.get_hms2() + ":" + item.getProductName() + "-" + detail.getQuantity() + ":缺货跳过");
                continue;
            }



            detail.getInspectType().setCode("Sampling");//检验方式   Exemption：免检   Sampling：抽检    Full：全检

            detail.setBatch(item.getLotNo());//批号

            dto.getQualityArrivalDetails().add(detail);

        }

        JSONObject json_param = new JSONObject();
        String jsonString = JSON.toJSONString(dto);
        json_param.put("dto", JSON.parseObject(jsonString));


        System.out.println("请求::"+JSON.toJSONString(json_param));

        //进行发送
        Result result_token = tokenService.getToken(order.getAppKey());
        if (result_token.getCode() == 200){
            Token token = (Token) result_token.getData();
            ResponseEntity<String> response = restClient.post().uri("/tplus/api/v2/QualityArrivalOpenApi/Create").accept(MediaType.APPLICATION_JSON)
                    .header("openToken", token.getToken())
                    .header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret())
                    .header("Content-Type", "application/json")
                    .body(json_param).retrieve().toEntity(String.class);
            String body = response.getBody();
            System.out.println("上传结果::" + body);
            if (response.getStatusCode().is2xxSuccessful()) { //需要关联的
                JSONObject jsonObject = JSON.parseObject(body);
                Integer code_res = jsonObject.getIntValue("code");
                String message = jsonObject.getString("message");
                if (code_res == 0) {
                    JSONObject jsonobject_data = jsonObject.getJSONObject("data");
                    //更新单据为已同步
                    order.setSynced(true);
                    order.setFinishCount(order.getCount());//确保同步
                    order.setUploadTime(DateUtils.get_hms2());
                    //返回结果进行同步
                    order.setCode2(jsonobject_data.getString("Code"));
                    order.setId2(jsonobject_data.getLongValue("ID"));
                    order.setExternalCode(jsonobject_data.getString("ExternalCode"));

                    orderPurchaseService.updateById(order);
                    return Result.success("同步成功");
                } else {
                    log.info("t上传失败1:" + message);
                    return Result.error(message);
                }
            } else {
                log.info("t上传失败2:" + body);
                return Result.error("is2xxSuccessful != 2xx;body:" + body);
            }



        }else{
            return result_token;
        }












    }
}





















































