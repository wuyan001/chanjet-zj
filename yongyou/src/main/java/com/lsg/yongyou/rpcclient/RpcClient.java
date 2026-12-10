package com.lsg.yongyou.rpcclient;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.common.OrderTransType;
import com.lsg.yongyou.common.UserType;
import com.lsg.yongyou.service.OrderItemSaleService;
import com.lsg.yongyou.service.OrderPurchaseService;
import com.lsg.yongyou.service.OrderSaleService;
import com.lsg.yongyou.service.UserService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import com.lsg.yongyou.utils.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

@Service
public class RpcClient {
    @Autowired
    RpcHycInfoClient rpcHycInfoClient;
    @Autowired
    RpcTPluscInfoClient rpcTPluscInfoClient;
    @Autowired
    RpcHycSaleClient rpcHycSaleClient;
    @Autowired
    RpcTPlusSaleClient rpcTPlusSaleClient;
    @Autowired
    UserService userService;
    @Autowired
    @Qualifier("cachedExecutorService")
    ExecutorService executor;
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @Autowired
    private OrderPurchaseService orderPurchaseService;

    /**
     * 获取往来单位
     */
    public Result requestOrg(String orgId, int pageNo, int totalPage) {
        User user = LansTools.getUser();
        return switch (user.getType()) {
            case UserType.HYC -> rpcHycInfoClient.requestOrg(orgId, pageNo, totalPage);
            case UserType.TPLUS -> rpcTPluscInfoClient.requestOrg(orgId, pageNo, totalPage);
            default -> Result.error("暂不支持此产品");
        };
    }


    /**
     * 获取销售订单
     * 兼容定时任务执行
     */
    @Transactional(isolation = Isolation.READ_UNCOMMITTED)
    public Result listOrderSales(String appKey) {
        User user = userService.getAdminByAppKey(appKey);

        if (user.getOrderTransType() == OrderTransType.XSD_TO_XSCHKD || user.getOrderTransType() == OrderTransType.XSD_TO_XHD) {
            return switch (user.getType()) {
                case UserType.HYC -> rpcHycSaleClient.listSaledOrder(appKey);
                case UserType.TPLUS -> rpcTPlusSaleClient.listSaledOrder(appKey);
                default -> Result.error("暂不支持此产品");
            };
        }
//        else if ( user.getOrderTransType() == OrderTransType.CGD_TO_DHD){//采购单-->到货单
//            return switch (user.getType()) {
//                case UserType.TPLUS -> rpcTPlusSaleClient.listPurchaseOrder(appKey);
//                default -> Result.error("暂不支持此产品");
//            };
//        } else if ( user.getOrderTransType() == OrderTransType.DHD_TO_JYD){
//            return switch (user.getType()) {
//                case UserType.TPLUS -> rpcTPlusSaleClient.listArrivalOrder(appKey);
//                default -> Result.error("暂不支持此产品");
//            };
//        }
        else {
            return Result.error("此用户无销售单据类型配置");
        }


    }






    @Transactional(isolation = Isolation.READ_UNCOMMITTED)
    public Result listOrderPurchases(String appKey) {
        User user = userService.getAdminByAppKey(appKey);
        if (user.getOrderTransType() == OrderTransType.CGD_TO_DHD) {//采购单-->到货单
            return switch (user.getType()) {
                case UserType.TPLUS -> rpcTPlusSaleClient.listPurchaseOrder(appKey);
                default -> Result.error("暂不支持此产品");
            };
        }
//       else if ( user.getOrderTransType() == OrderTransType.DHD_TO_JYD){
//            return switch (user.getType()) {
//                case UserType.TPLUS -> rpcTPlusSaleClient.listArrivalOrder(appKey);
//                default -> Result.error("暂不支持此产品");
//            };
//        }
        else {
            return Result.error("此用户无采购单据类型配置!");
        }


    }


    /**
     * 同步货品
     */
    public Result listGoods(String appKey) {
        User user = userService.getAdminByAppKey(appKey);
        return switch (user.getType()) {
            case UserType.HYC -> rpcHycSaleClient.listGoods(appKey);
            case UserType.TPLUS -> rpcTPlusSaleClient.listGoods(appKey);
            default -> Result.error("暂不支持此产品");
        };
    }

    public Result listWarehouse(String appKey) {
        User user = userService.getAdminByAppKey(appKey);
        return switch (user.getType()) {
            case UserType.HYC -> rpcHycSaleClient.listWarehouse(appKey);
//            case UserType.TPLUS -> rpcTPlusSaleClient.listGoods(appKey);
            default -> Result.error("暂不支持此产品");
        };
    }

    /**
     * 同步客户价格本
     */
    public Result listCustomerPrice(String appKey) {
        User user = userService.getAdminByAppKey(appKey);
        return switch (user.getType()) {
            case UserType.TPLUS -> rpcTPlusSaleClient.listCustomerPrice(appKey);
            default -> Result.error("暂不支持此产品");
        };
    }

    /**
     * 同步物料清单
     */
    public Result listBom(String appKey) {
        User user = userService.getAdminByAppKey(appKey);
        return switch (user.getType()) {
            case UserType.HYC -> rpcHycSaleClient.listBom(appKey);
            default -> Result.error("暂不支持此产品");
        };
    }


    /**
     * 同步商品类别
     */
    public Result listGoodsCategory(String appKey) {
        User user = userService.getAdminByAppKey(appKey);
        return switch (user.getType()) {
            case UserType.HYC -> rpcHycSaleClient.listGoodsCategory(appKey);
            default -> Result.error("暂不支持此产品");
        };
    }

    /**
     * 推送销售订单
     */
//    public Result pushSaleOrder(User user,Long orderSaleId, int orderTransType) {
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_UNCOMMITTED)
    public Result pushOrder(User user, Long orderSaleId) {

        if (user.getAppkey().equals("kjJsI55t")) {
            return Result.success("此单当前企业不需要回传!");
        }
        //1.需要查清是什么单据--才可以进行验证
        if (user.getOrderTransType() == OrderTransType.XSD_TO_XHD || user.getOrderTransType() == OrderTransType.XSD_TO_XSCHKD) {
            OrderSaleBean order = orderSaleService.getById(orderSaleId);

            //手工创建且还没与畅捷通同步创建的, 先在畅捷通创建销售订单(具体创建时才区分产品类型)
            if (order != null && user.getType() == UserType.HYC
                    && order.getSourceType() != null && order.getSourceType() == 0
                    && !Boolean.TRUE.equals(order.getCjtCreated())) {
                //携带明细一起传给创建接口
                order.setList_items(orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>()
                        .eq(OrderItemSaleBean::getOrderId, orderSaleId)));
                return createSaleOrder(user, order);
            }

            //这里需要判断---是否已经上传过
            if (order.isSynced()) {
                return Result.error("单据已经上传过,不能重复上传");
            }
            //这个中间耗时--避免重复上传---上传失败的--后面会复位的
            boolean update = orderSaleService.lambdaUpdate().set(OrderSaleBean::isSynced, 1).eq(OrderSaleBean::getId, order.getId()).update();

        } else {
            return Result.error("请配置单据转换方式!");
        }

        //此时是异步---获取不到用户信息
//        User user = LansTools.getUser();
        Result result = switch (user.getType()) {
            case UserType.HYC -> rpcHycSaleClient.pushOrder(orderSaleId, user.getOrderTransType());
            case UserType.TPLUS -> rpcTPlusSaleClient.pushOrder(orderSaleId, user.getOrderTransType());
            default -> Result.error("暂不支持此产品");
        };
        //2.失败的话,重试机制加+1--同步的值进行复位
        if (!Objects.equals(result.getCode(), ResultCode.SUCCESS.getCode())) {
            if (user.getOrderTransType() == OrderTransType.XSD_TO_XHD || user.getOrderTransType() == OrderTransType.XSD_TO_XSCHKD) {
                orderSaleService.addOrderSalePushFailRetryCount(orderSaleId);
            }
        }
        //3.返回结果
        return result;
    }

    /**
     * 与畅捷通同步创建销售订单(手工创建的单据)
     * 入参单据必须携带 list_items 明细
     * 具体创建时才区分产品类型: 只给好业财, 其他产品直接返回不支持
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_UNCOMMITTED)
    public Result createSaleOrder(User user, OrderSaleBean order) {
        if (user == null) {
            return Result.error("用户信息不能为空");
        }
        if (order == null) {
            return Result.error("单据信息不能为空");
        }
        if (order.getList_items() == null || order.getList_items().isEmpty()) {
            return Result.error("单据明细不能为空");
        }
        return switch (user.getType()) {
            case UserType.HYC -> rpcHycSaleClient.createSaleOrder(order);
            default -> Result.error("暂不支持此产品");
        };
    }

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_UNCOMMITTED)
    public Result pushPurchaseOrder(User user, Long orderSaleId) {
        Result result = switch (user.getType()) {
            case UserType.TPLUS -> rpcTPlusSaleClient.pushOrderPurchase(orderSaleId, user.getOrderTransType());
            default -> Result.error("暂不支持此产品");
        };
        //2.失败的话,重试机制加+1--同步的值进行复位
        if (!Objects.equals(result.getCode(), ResultCode.SUCCESS.getCode())) {
            orderPurchaseService.addOrderPurchasePushFailRetryCount(orderSaleId);
        }


        return result;

    }

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_UNCOMMITTED)
    public Result pushOtherOrder(User user, int orderTransType, List<OrderItemSaleDetail> list_details) {
        Result result = switch (user.getType()) {
            case UserType.HYC -> rpcHycSaleClient.pushOtherOrder(orderTransType, list_details);
            default -> Result.error("暂不支持此产品");
        };


        return result;

    }


    public Result updateSaleOrder(User user, OrderItemSaleBean item) {
        return switch (user.getType()) {
//            case ChanjetProduct.HYC,ChanjetProduct.HSY -> rpcHycSaleClient.pushSaleOrder(orderSaleId,user.getOrderTransType());
            case UserType.TPLUS -> rpcTPlusSaleClient.updateSaleOrderItem(item, user.getOrderTransType());
            default -> Result.error("暂不支持此产品");
        };
    }

    @Transactional(rollbackFor = Exception.class)
    public Result listStorageGoods(String appkey) {
        User user = userService.getAdminByAppKey(appkey);
        return switch (user.getType()) {
            case UserType.HYC -> rpcHycSaleClient.listStorageGoods(appkey);
            default -> Result.error("暂不支持此产品");
        };

    }


    @Transactional(rollbackFor = Exception.class)
    public Result generateAssemblyOrder(String appkey, Long assemblyOrderId) {
        User user = userService.getAdminByAppKey(appkey);
        return switch (user.getType()) {
            case UserType.HYC -> rpcHycSaleClient.generateAssemblyOrder(assemblyOrderId);
            default -> Result.error("暂不支持此产品");
        };
    }
}






















