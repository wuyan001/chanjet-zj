package com.lsg.yongyou.rpcclient;


import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.common.OrderTransType;
import com.lsg.yongyou.dto.*;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.*;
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
    OrderItemAssemblyService orderItemAssemblyService;
    @Autowired
    OrderAssemblyService orderAssemblyService;
    @Autowired
    WarehouseService warehouseService;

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
                    //1.查找当前时间段内--本地所有单据---可删除的--只能是没有开始的
                    List<OrderSaleBean> list_range_local_order = orderSaleService.lambdaQuery()
                            .between(OrderSaleBean::getBizDate, start_date, end_date)
                            .eq(OrderSaleBean::getFinishCount, 0) //要删除只能是已完成数量是0的---失败的,已上传的,---进行中的---都不能删除
                            .isNull(OrderSaleBean::getSplitOrderTime)//不能查询---已拆弹的母单
                            .isNull(OrderSaleBean::getPid)//不能查询子单
                            .eq(OrderSaleBean::getSourceType, 1)//0:手工创建,1:好业财那边请求过来的
                            .eq(OrderSaleBean::getAppKey, appKey).list();

                    //2.已删除的单据
                    List<OrderSaleBean> list_orders_deletes = list_range_local_order.stream().filter(order -> !list_order_ids_request.contains(order.getOtherKey())).toList();

                    if (!list_orders_deletes.isEmpty()) {
                        System.out.println("将删除的单据数为:" + list_orders_deletes.size());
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
                            if (!StrUtil.isEmptyIfStr(order_Sale_local.getSplitOrderTime())) {
                                continue;
                            }
                            if (order_Sale_local.getFinishCount() == 0) {
                                //2.计算总额是否相等----相等的话,跳过---不相等的话,那么删除掉------减少重建的次数
                                BigDecimal total_tax_money = newOrder.getList_items().stream().map(item -> new BigDecimal(item.getNetAmountWithTax())).reduce(BigDecimal::add).orElse(BigDecimal.ZERO).setScale(2, RoundingMode.DOWN);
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
        newOrder.setOtherKey(newOrder.getId());
        newOrder.setId(null);
        newOrder.setAppKey(appKey);
        newOrder.setCount(newOrder.getList_items().size());
        orderSaleService.handlerWeightCountAndPath(newOrder, appKey);
        orderSaleService.handlerVehicleAndDriver(newOrder, appKey);
        orderSaleService.save(newOrder);
        BigDecimal bg_orderNetAmount = new BigDecimal("0");


        for (OrderItemSaleBean item : newOrder.getList_items()) {
            item.setOtherKey(item.getId());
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


            bg_orderNetAmount = bg_orderNetAmount.add(new BigDecimal(item.getNetAmountWithTax()));
            //这里会处理价格与双单位---比例
            orderItemSaleService.handlerWeightPrice(item, systemSettingBean.isOpenDoubleUnit());
            orderItemSaleService.save(item);
        }

        //更新order的总金额
        orderSaleService.update(new LambdaUpdateWrapper<OrderSaleBean>().set(OrderSaleBean::getNetAmountWithTax, bg_orderNetAmount.setScale(2, RoundingMode.HALF_DOWN).toPlainString()).eq(OrderSaleBean::getId, newOrder.getId()));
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


//        if (order.getSourceType() == 0){ //手工创建,那么
//            orderDto.setBizDate(order.getBizDate());
//        }else{
//            orderDto.setBizDate(DateUtils.get_ymd());
//        }

//        orderDto.setBizDate(DateUtils.get_ymd());
        orderDto.setBizDate(order.getBizDate()); //销货单的日期---和销售订单日期保持一致就算了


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
                //2.获取货品
                String uri = "accounting/openapi/cc/product/list/" + token.getBookid();
                YYInfoParams params = new YYInfoParams();
                ResponseEntity<String> response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(params).retrieve().toEntity(String.class);
                String body = response.getBody();
                List<Goods> list_goods_local = goodsService.listByAppKey(appKey);
                Map<Long, Long> map_otherId_id = list_goods_local.stream().collect(Collectors.toMap(Goods::getOtherId, Goods::getId));
                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject jsonObject = JSON.parseObject(body);
                    Boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        JSONObject object_data = jsonObject.getJSONObject("data");
                        JSONArray json_goods = object_data.getJSONArray("rows");
                        List<HycGoodsDto> list = JSON.parseArray(json_goods.toString(), HycGoodsDto.class);
                        ArrayList<Goods> list_goods = new ArrayList<>();

                        //依据类别获取需要的货品--设置
                        SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(appKey);
                        List<String> list_need_goodstypes = new ArrayList<>();
                        if (systemSettingBean != null && !StrUtil.isEmptyIfStr(systemSettingBean.getNeedGoodsTypes())) {
                            list_need_goodstypes = Arrays.asList(systemSettingBean.getNeedGoodsTypes().split(","));
                        }


                        List<String> finalList_need_goodstypes = list_need_goodstypes;
                        for (HycGoodsDto dto : list) {

//                        list.forEach(dto -> {


                            //查询本有没有此数据

                            Goods goods = new Goods();


                            //类别
                            HycGoodsDto.ParentId parentId = dto.getParentId();
                            if (parentId != null) {
                                if (finalList_need_goodstypes.contains(parentId.getName())) {
                                    goods.setParentName(parentId.getName());
                                    goods.setParentCode(parentId.getCode());
                                } else {
                                    continue;
                                }
                            } else {
                                continue;
                            }


                            goods.setOtherId(dto.getId());
                            goods.setCode(dto.getCode());
                            goods.setLotCtrlEnabled(dto.getLotCtrlEnabled());//是否批次管理--进行同步
                            goods.setName(dto.getName());
                            goods.setSpecNo(dto.getSpecNo());
                            goods.setMultiUomEnabled(dto.getIsMultiUomEnabled());//是否开启多单位
                            goods.setAuxUomIsFloating(dto.getAuxUomIsFloating());//是否是浮动换算
                            goods.setLastSalePrice(dto.getLastSalePrice());//最近销售价格
                            goods.setAuxUomConversionRate(dto.getAuxUomConversionRate());//主辅单位换算比例
                            //单位
                            HycGoodsDto.BaseUomId baseUomId = dto.getBaseUomId();
                            goods.setBaseUomName(baseUomId.getUomName());
                            goods.setBaseUomCode(baseUomId.getUomCode());
                            //辅单位
                            HycGoodsDto.AuxUomId auxUomId = dto.getAuxUomId();
                            if (auxUomId != null) {
                                goods.setAuxUomName(auxUomId.getUomName());
                                goods.setAuxUomCode(auxUomId.getUomCode());
                            }


                            //仓库
                            HycGoodsDto.DefaultWarehouseId defaultWarehouse = dto.getDefaultWarehouseId();
                            if (defaultWarehouse != null) {
                                goods.setDefaultWarehouseName(defaultWarehouse.getName());
                                goods.setDefaultWarehouseCode(defaultWarehouse.getCode());
                            }


                            goods.setBaseUomRetailPrice(dto.getBaseUomRetailPrice());
                            goods.setTaxRate(dto.getTaxRate());
                            goods.setAppKey(appKey);
                            if (map_otherId_id.containsKey(dto.getId())) {
                                goods.setId(map_otherId_id.get(dto.getId()));
                            }
                            list_goods.add(goods);
                        }
                        ;
                        //1.将旧的数据都删除掉---然后插入新的数据
                        //进行存储
                        goodsService.saveOrUpdateBatch(list_goods);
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
                        List<GoodsCategoryDto> list_result = new ArrayList<>();
                        List<HycGoodsCategoryDto> list = JSON.parseArray(json_goods.toString(), HycGoodsCategoryDto.class);
                        list.forEach(dto -> {
                            //查询本有没有此数据
                            GoodsCategoryDto goodsCategoryDto = new GoodsCategoryDto();
                            goodsCategoryDto.setAppKey(appKey);

                            goodsCategoryDto.setName(dto.getName());
                            goodsCategoryDto.setOtherId(dto.getId());
                            goodsCategoryDto.setCode(dto.getCode());
                            //父级
                            HycGoodsCategoryDto.ParentVO parentId = dto.getParentId();
                            if (parentId != null) {
                                goodsCategoryDto.setParentCode(parentId.getCode());
                            }
                            list_result.add(goodsCategoryDto);

//                            goodsCategoryService.save(goodsCategoryBean);

                        });
                        return Result.success(list_result);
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

    public Result listWarehouse(String appKey) {
        try {
            //1.获取token
            Result result_token = tokenService.getToken(appKey);
            if (result_token.getCode() == 200) {
                Token token = (Token) result_token.getData();
                //2.获取货品
                String uri = "accounting/openapi/cc/warehouse/list/" + token.getBookid();
                YYInfoParams params = new YYInfoParams();
                ResponseEntity<String> response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON).header("openToken", token.getToken()).header("appKey", token.getAppKey()).header("appSecret", token.getAppSecret()).header("Content-Type", "application/json").body(params).retrieve().toEntity(String.class);
                String body = response.getBody();
                boolean remove = warehouseService.lambdaUpdate().eq(Warehouse::getAppKey, appKey).remove();
                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject jsonObject = JSON.parseObject(body);
                    Boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        JSONObject object_data = jsonObject.getJSONObject("data");
                        JSONArray json_goods = object_data.getJSONArray("rows");
                        List<HycWarehouseDto> list = JSON.parseArray(json_goods.toString(), HycWarehouseDto.class);
                        ArrayList<Warehouse> list_warehouse = new ArrayList<>();
                        list.forEach(dto -> {
                            //查询本有没有此数据

                            Warehouse warehouse = new Warehouse();
                            warehouse.setOtherId(dto.getId());
                            warehouse.setCode(dto.getCode());
                            warehouse.setName(dto.getName());
                            warehouse.setWarehouseCategory(dto.getWarehouseCategoryId().getName());
                            warehouse.setAppKey(appKey);

                            list_warehouse.add(warehouse);
                        });
                        //1.将旧的数据都删除掉---然后插入新的数据
                        //进行存储
                        warehouseService.saveBatch(list_warehouse);
                        return Result.success();
                    } else {
                        System.out.println("保存仓库失败:：" + body);
                        return Result.error(body);
                    }
                } else {
                    System.out.println("保存仓库失败：" + body);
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

    /**
     * 与畅捷通同步创建销售订单(好业财销售订单新增)
     * 接口文档: accounting/openapi/cc/salesorder/add/{bookid}
     * 入参单据必须携带 list_items 明细
     * 1)提交时: 单据还没落库(syncCjt=true), 创建成功只返回单据ID, 由调用方保存时写入 otherKey/同步标志
     * 2)已落库的单据: 创建成功回写 otherKey/同步标志(不回写 synced, 单据后续仍可回传销货单/出库单)
     */
    public Result createSaleOrder(OrderSaleBean order) {
        if (order == null) {
            return Result.error("单据信息不能为空");
        }
        List<OrderItemSaleBean> list_items = order.getList_items();
        if (list_items == null || list_items.isEmpty()) {
            return Result.error("单据明细不能为空");
        }
        if (StrUtil.isEmptyIfStr(order.getSoldToCustCode())) {
            return Result.error("客户不能为空");
        }
        //提交时(单据还没落库): 只推送, 不回写本地
        boolean is_presave = Boolean.TRUE.equals(order.getSyncCjt());
        if (!is_presave) {
            //已落库的单据: 重新从数据库查询一次, 校验来源与状态(避免并发/重复提交)
            OrderSaleBean order_check = order.getId() == null ? null : orderSaleService.getById(order.getId());
            if (order_check == null) {
                return Result.error("单据不存在:" + order.getId());
            }
            if (order_check.isSynced()) {
                return Result.error("单据已经上传过,不能重复上传");
            }
            //只有手工创建的销售订单才能同步创建(从畅捷通请求过来的单据不能同步)
            if (order_check.getSourceType() == null || order_check.getSourceType() != 0) {
                return Result.error("只有手工创建的销售订单才能在畅捷通创建");
            }
            if (Boolean.TRUE.equals(order_check.getCjtCreated())) {
                return Result.error("该单据已经与畅捷通同步创建,不能重复创建");
            }
        }

        //推送到好业财
        Result result_hyc = pushSaleOrderAdd(order, list_items);
        if (result_hyc.getCode() != 200) {
            return result_hyc;
        }
        Long otherId = result_hyc.getData() == null ? null : Long.valueOf(String.valueOf(result_hyc.getData()));
        if (!is_presave) {
            //已落库的单据: 回写畅捷通单据ID与同步标志
            order.setOtherKey(otherId);
            order.setCjtCreated(true);
            order.setUploadTime(DateUtils.get_hms2());
            orderSaleService.updateById(order);
        }
        return Result.success(otherId);
    }

    /**
     * 构建销售订单并推送到好业财, 成功返回好业财单据ID
     */
    private Result pushSaleOrderAdd(OrderSaleBean order, List<OrderItemSaleBean> list_items) {
        //1.构建单据头
        OrderSaleAddDto dto = new OrderSaleAddDto();
        dto.setManualFlag("PRICE_WITH_TAX");//按含税单价
        dto.setBizDate(StrUtil.isEmptyIfStr(order.getBizDate()) ? DateUtils.get_ymd() : order.getBizDate());
        dto.setCode(order.getCode());
        dto.setBizTypeId(100001);//100001:普通销售  100002:直运销售
        dto.setRedBlueFlagEnum("BLUE");
        dto.setCustVendorCode(order.getSoldToCustCode());
        dto.setWarehouseCode(order.getWarehouseCode());
        dto.setExpectedDeliveryDate(order.getExpectedDeliveryDate());
        dto.setNoteTypeEnum(getEexpenseNoteType(order.getExpenseNoteTypeEnum()));
        dto.setComments(order.getComments());
        //本地单据id(提交时还没落库, 此时不传)
        if (order.getId() != null) {
            dto.setExternalVoucherId(String.valueOf(order.getId()));
        }

        //2.构建明细, 数量为0的行跳过
        List<OrderSaleAddDto.ItemDto> list_items_dto = new ArrayList<>();
        for (OrderItemSaleBean item : list_items) {
            BigDecimal quantity = item.getTransQty() == null ? BigDecimal.ZERO : item.getTransQty();
            if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            //单价优先取含税单价
            BigDecimal price = item.getNetPriceWithTax() != null ? item.getNetPriceWithTax() : item.getPrice();
            if (price == null) {
                price = BigDecimal.ZERO;
            }

            OrderSaleAddDto.ItemDto itemDto = new OrderSaleAddDto.ItemDto();
            itemDto.setProductCode(item.getProductCode());
            itemDto.setProductName(item.getProductName());
            itemDto.setSpec(item.getProductSpecNo());
            itemDto.setWarehouseCode(StrUtil.isEmptyIfStr(item.getWarehouseCode()) ? order.getWarehouseCode() : item.getWarehouseCode());
            itemDto.setQuantity(quantity);
            itemDto.setUnit(StrUtil.isEmptyIfStr(item.getTransUomName()) ? item.getProductBaseUomName() : item.getTransUomName());
            itemDto.setPrice(price);
            itemDto.setAmount(quantity.multiply(price).setScale(2, RoundingMode.HALF_UP));
            if (item.getTaxPct() != null && item.getTaxPct() > 0) {
                itemDto.setTaxPct(item.getTaxPct());
            }
            itemDto.setIsFreeGift(item.getIsFreeGift() == null ? 0 : item.getIsFreeGift());
            //双单位且浮动换算时, 回传辅数量与辅单位
            if (item.isHasDoubleUnit() && item.isFloatRate()
                    && item.getTrans2Qty() != null && item.getTrans2Qty().compareTo(BigDecimal.ZERO) > 0
                    && !StrUtil.isEmptyIfStr(item.getTrans2UomName())) {
                itemDto.setTrans2Qty(item.getTrans2Qty().toPlainString());
                itemDto.setTrans2Uom(item.getTrans2UomName());
            }
            itemDto.setInventoryLotNo(item.getLotNo());
            if (order.getId() != null) {
                itemDto.setExternalVoucherId(String.valueOf(order.getId()));
            }
            if (item.getId() != null) {
                itemDto.setExternalVoucherDetailId(String.valueOf(item.getId()));
            }
            list_items_dto.add(itemDto);
        }
        if (list_items_dto.isEmpty()) {
            return Result.error("单据明细数量都为0,不能创建销售订单");
        }
        dto.setGoodsItem(list_items_dto);

        System.out.println("销售订单dto::" + JSON.toJSONString(dto));

        //3.发送到好业财
        String app_key = StrUtil.isEmptyIfStr(order.getAppKey()) ? LansTools.getUser().getAppkey() : order.getAppKey();
        Result result_token = tokenService.getToken(app_key);
        if (result_token.getCode() != 200) {
            return result_token;
        }
        Token token = (Token) result_token.getData();
        String uri = "accounting/openapi/cc/salesorder/add/" + token.getBookid();
        ResponseEntity<String> response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON)
                .header("openToken", token.getToken()).header("appKey", token.getAppKey())
                .header("appSecret", token.getAppSecret()).header("Content-Type", "application/json")
                .body(dto).retrieve().toEntity(String.class);
        String body = response.getBody();
        System.out.println("销售订单body::" + body);
        if (!response.getStatusCode().is2xxSuccessful()) {
            return Result.error(body);
        }
        JSONObject jsonObject = JSON.parseObject(body);
        if (!Boolean.TRUE.equals(jsonObject.getBoolean("success"))) {
            return Result.error(body);
        }
        JSONObject object_data = jsonObject.getJSONObject("data");
        Long otherId = object_data == null ? null : object_data.getLong("id");
        return Result.success(otherId);
    }
}





































