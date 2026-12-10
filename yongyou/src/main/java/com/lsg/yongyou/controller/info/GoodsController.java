package com.lsg.yongyou.controller.info;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.Goods;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.GoodsService;
import com.lsg.yongyou.utils.HycGoodsUomUtils;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/goods")
public class GoodsController {
    @Autowired
    GoodsService goodsService;
    @Autowired
    RpcClient rpcClient;

    @GetMapping("/listSync")
    @Transactional(rollbackFor = Exception.class)
    public Result listSync(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();
        Result result_orders_rpc = rpcClient.listGoods(appkey);
        Result result_list = list(currentPage, pageSize, null);

        String msg1 = result_list.getMsg();
        String msg2 = result_orders_rpc.getMsg();
        StringBuilder sb = new StringBuilder();
        if (msg1 != null) sb.append(msg1);
        if (msg2 != null) sb.append(msg2);
        return Result.success(result_list.getData(),sb.toString());
    }
    @GetMapping("/list")
    public Result list(int currentPage, int pageSize, @RequestParam(required = false) String keyword) {
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<Goods>()
                .eq(Goods::getAppKey, appkey);
        if (!StrUtil.isEmptyIfStr(keyword)) {
            queryWrapper.and(w -> w.like(Goods::getName, keyword).or().like(Goods::getCode, keyword));
        }
        Page<Goods> page = goodsService.page(new Page<>(currentPage, pageSize), queryWrapper);
        for (Goods g : page.getRecords()) {
            g.setUomOptions(HycGoodsUomUtils.buildUomOptions(g));
        }
        return Result.success(page);
    }

    /**
     * 按关键字搜索货品（供 Web 端和 Android 端手工建单选品使用，返回多计量与换算单位选项）
     */
    @GetMapping("/search")
    public Result search(@RequestParam(required = false) String keyword,
                         @RequestParam(defaultValue = "50") int limit) {
        String appkey = LansTools.getUser().getAppkey();
        int safeLimit = Math.min(Math.max(limit, 1), 200);
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<Goods>()
                .eq(Goods::getAppKey, appkey)
                .orderByAsc(Goods::getCode);
        if (!StrUtil.isEmptyIfStr(keyword)) {
            String kw = keyword.trim();
            queryWrapper.and(w -> w.like(Goods::getName, kw)
                    .or().like(Goods::getCode, kw)
                    .or().like(Goods::getSpecNo, kw));
        }
        Page<Goods> page = goodsService.page(new Page<>(1, safeLimit), queryWrapper);
        List<Goods> records = page.getRecords();
        for (Goods g : records) {
            g.setUomOptions(HycGoodsUomUtils.buildUomOptions(g));
        }
        return Result.success(records);
    }
}



























