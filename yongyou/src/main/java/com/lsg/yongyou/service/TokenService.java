package com.lsg.yongyou.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lsg.yongyou.bean.*;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestClient;

/**
* @author HP
* @description 针对表【token】的数据库操作Service
* @createDate 2024-06-29 15:32:42
*/
@Service
public interface TokenService extends IService<Token> {

   public Result getToken(String appKey);
   public Result getToken_rpc(String appKey);
}
