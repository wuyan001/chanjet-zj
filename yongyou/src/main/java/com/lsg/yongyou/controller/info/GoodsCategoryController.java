package com.lsg.yongyou.controller.info;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.GoodsCategoryBean;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.GoodsCategoryService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/category")
public class GoodsCategoryController {
    @Autowired
    GoodsCategoryService goodsCategoryService;

    @Autowired
    RpcClient rpcClient;

    @GetMapping("/listSync")
    @Transactional(rollbackFor = Exception.class)
    public Result listSync(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();

        //1.先将旧的本地数据删除--然后再插入
        boolean remove = goodsCategoryService.lambdaUpdate().eq(GoodsCategoryBean::getAppKey, appkey).remove();


        Result result_orders_rpc = rpcClient.listGoodsCategory(appkey);
        Result result_list = list(currentPage, pageSize);

        String msg1 = result_list.getMsg();
        String msg2 = result_orders_rpc.getMsg();
        StringBuilder sb = new StringBuilder();
        if (msg1 != null) sb.append(msg1);
        if (msg2 != null) sb.append(msg2);
        return Result.success(result_list.getData(),sb.toString());
    }
    @GetMapping("/list")
    public Result list(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<GoodsCategoryBean> queryWrapper = new LambdaQueryWrapper<GoodsCategoryBean>()
                .eq(GoodsCategoryBean::getAppKey, appkey)
                .isNull(GoodsCategoryBean::getParentCode);
        Page<GoodsCategoryBean> page = goodsCategoryService.page(new Page<>(currentPage, pageSize), queryWrapper);

        //需要构建上下级
        for (GoodsCategoryBean categoryBean : page.getRecords()) {
            //获取他的下级
            getChildren(categoryBean);
        }

        return Result.success(page);
    }






        //获取他下级的货品
    private  void getChildren(GoodsCategoryBean parent){
            //1.查询子级
        List<GoodsCategoryBean> children = goodsCategoryService.lambdaQuery()
                .eq(GoodsCategoryBean::getParentCode, parent.getCode()).list();
        parent.setChildren(children);
        for (GoodsCategoryBean child : children) {
            getChildren(child);
        }
    }
}



























