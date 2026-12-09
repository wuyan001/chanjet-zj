package com.lsg.yongyou.controller.info;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.ItemBomBean;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.ItemBomService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/bom")
public class BomController {
//    @Autowired
//    BomService bomService;
    @Autowired
    ItemBomService itemBomService;
    @Autowired
    RpcClient rpcClient;

    @GetMapping("/listSync")
    @Transactional(rollbackFor = Exception.class)
    public Result listSync(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();

        //1.先将旧的本地数据删除--然后再插入
//        boolean remove = bomService.lambdaUpdate().eq(BomBean::getAppKey, appkey).remove();

        boolean remove1 = itemBomService.lambdaUpdate().eq(ItemBomBean::getAppKey, appkey).remove();

        Result result_orders_rpc = rpcClient.listBom(appkey);
        Result result_list = list(currentPage, pageSize);

        String msg1 = result_list.getMsg();
        String msg2 = result_orders_rpc.getMsg();
        StringBuilder sb = new StringBuilder();
        if (msg1 != null) sb.append(msg1);
        if (msg2 != null) sb.append(msg2);
        return Result.success(result_list.getData(),sb.toString());
    }
//    @GetMapping("/list")
//    public Result list(int currentPage, int pageSize) {
//        String appkey = LansTools.getUser().getAppkey();
//        LambdaQueryWrapper<BomBean> queryWrapper = new LambdaQueryWrapper<BomBean>()
//                .eq(BomBean::getAppKey, appkey);
//        Page<BomBean> page = bomService.page(new Page<>(currentPage, pageSize), queryWrapper);
//
//
//
//        //进行构建--都用成item
//        ArrayList<ItemBomBean> list = new ArrayList<>();
//        for (BomBean bom : page.getRecords()) {
//            ItemBomBean itemBom = new ItemBomBean();
//            itemBom.setGoodsId(bom.getGoodsId());
//            itemBom.setGoodsName(bom.getGoodsName());
//            itemBom.setGoodsCode(bom.getGoodsCode());
//            itemBom.setUomId(bom.getUomId());
//            itemBom.setUomName(bom.getUomName());
//            itemBom.setProductionQty(bom.getProductionQty());
//            itemBom.setAmount(bom.getAmount());
//            itemBom.setId(bom.getId()+100000L);
//            itemBom.setWarehouseName(bom.getWarehouseName());
//
//            //查找子项
//            List<ItemBomBean> list_items = itemBomService.lambdaQuery().eq(ItemBomBean::getOrderId, bom.getId()).list();
//            itemBom.setChildren(list_items);
//            list.add(itemBom);
////            list.addAll(list_items);
//        }
//        //构建一个page
//        Page<ItemBomBean> page_new = new Page<>(currentPage, pageSize);
//        page_new.setRecords(list);
//        page_new.setTotal(page.getTotal());
//        page_new.setPages(page.getPages());
//
//        return Result.success(page_new);
//    }

    @GetMapping("/list")
    public Result list(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<ItemBomBean> queryWrapper = new LambdaQueryWrapper<ItemBomBean>()
                .eq(ItemBomBean::getAppKey, appkey)
                .isNull(ItemBomBean::getPid);
        Page<ItemBomBean> page = itemBomService.page(new Page<>(currentPage, pageSize), queryWrapper);

        for (ItemBomBean bom_parent : page.getRecords()) {
            //1.查找子项
            List<ItemBomBean> list_items = itemBomService.lambdaQuery().eq(ItemBomBean::getPid, bom_parent.getId()).list();
            bom_parent.setChildren(list_items);
        }




        return Result.success(page);
    }


}



























