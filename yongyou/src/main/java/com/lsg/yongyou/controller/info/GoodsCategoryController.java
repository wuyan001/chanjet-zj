package com.lsg.yongyou.controller.info;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.GoodsCategoryDto;
import com.lsg.yongyou.rpcclient.RpcClient;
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
//    @Autowired
//    GoodsCategoryService goodsCategoryService;

    @Autowired
    RpcClient rpcClient;

//    @GetMapping("/listSync")
//    @Transactional(rollbackFor = Exception.class)
//    public Result listSync(int currentPage, int pageSize) {
//        String appkey = LansTools.getUser().getAppkey();
//
//        //1.先将旧的本地数据删除--然后再插入
//        boolean remove = goodsCategoryService.lambdaUpdate().eq(GoodsCategoryBean::getAppKey, appkey).remove();
//
//
//        Result result_orders_rpc = rpcClient.listGoodsCategory(appkey);
//        Result result_list = list(currentPage, pageSize);
//
//        String msg1 = result_list.getMsg();
//        String msg2 = result_orders_rpc.getMsg();
//        StringBuilder sb = new StringBuilder();
//        if (msg1 != null) sb.append(msg1);
//        if (msg2 != null) sb.append(msg2);
//        return Result.success(result_list.getData(),sb.toString());
//    }
//    @GetMapping("/list")
//    public Result list(int currentPage, int pageSize) {
//        String appkey = LansTools.getUser().getAppkey();
//        LambdaQueryWrapper<GoodsCategoryBean> queryWrapper = new LambdaQueryWrapper<GoodsCategoryBean>()
//                .eq(GoodsCategoryBean::getAppKey, appkey)
//                .isNull(GoodsCategoryBean::getParentCode);
//        Page<GoodsCategoryBean> page = goodsCategoryService.page(new Page<>(currentPage, pageSize), queryWrapper);
//
//        //需要构建上下级
//        for (GoodsCategoryBean categoryBean : page.getRecords()) {
//            //获取他的下级
//            getChildren(categoryBean);
//        }
//
//        return Result.success(page);
//    }


    @GetMapping("/list")
    public Result list() {
        String appkey = LansTools.getUser().getAppkey();
        Result result = rpcClient.listGoodsCategory(appkey);
        if (result.getCode() == 200){
            List<GoodsCategoryDto> list_result  = (List<GoodsCategoryDto>) result.getData();

            //新增"全部"根节点(自身无父级, 不要设置为自己的code)
            GoodsCategoryDto dto = new GoodsCategoryDto();
            dto.setId(0L);
            dto.setName("全部");
            dto.setCode("0");
            dto.setParentCode(null);

            //只把原来的一级类别(parentCode为空)挂到"全部"下, 其余类别保留原有上下级关系
            long id = 1;
            for (GoodsCategoryDto bean : list_result) {
                bean.setId(id++);
                if (bean.getParentCode() == null || bean.getParentCode().trim().isEmpty()) {
                    bean.setParentCode(dto.getCode());
                }
            }
            list_result.add(dto);
            result.setData(list_result);
        }


        return  result;
    }




}



























