package com.lsg.yongyou.controller.mobile;

import com.lsg.yongyou.bean.StorageBean;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.StorageService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/mstorage")
public class MStorageController {
    @Autowired
    RpcClient rpcClient;
    @Autowired
    private StorageService storageService;

    @GetMapping("/list")
    public Result list(String productCode,boolean cutProduct){
        //1.获取数量大于0的
        String appkey = LansTools.getUser().getAppkey();

        //远程同步好业财单据
        Result result = rpcClient.listStorageGoods(appkey);
        //进行查询--需要剩余量大于0的---下方的不可去掉
        List<StorageBean> list = storageService.listAvailableStorageByProductCode(appkey,productCode,cutProduct);
        return Result.success(list);

    }
}
