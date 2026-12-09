package com.lsg.yongyou.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.config.RoleTag;
import com.lsg.yongyou.service.UserService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    UserService userService;

    /**
     *appKey:9ynze4XC
     *appSecret:37417B0BF6C0A172B474CBC4CBAFF2B8
     *certificate:OXYwHSWAc22UPHxfIUM0SQBjhXkvY+qbX4jxs5UiVKxKHetXKW70hxfoDmKRxDe0bbaoPCiINy7CCoHaqCD+5quh/DxDywljHbo9v0hwkP+RU7Yo1BpUKn2WEgio5O6HJ7i0St2qidSuMQPMwUAwl+hXeR5/0PGq5Rly09hp9ILfJBa85i4F+SrXY/SeSaTY
     */

    @GetMapping ("/list")
    public Result list(int currentPage, int pageSize){
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().eq(User::getAppkey, appkey);
        Page<User> page = userService.page(new Page<>(currentPage, pageSize), queryWrapper);
        return  Result.success(page);
    }

    @PostMapping ("/saveOrUpdate")
    public Result saveOrUpdate (@RequestBody User user){
//        //1.先判断用户名是否存在了
//        if (user.getId() > 0){
//            userService.updateById(user);
//        }else{
//            long count = userService.count(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername()));
//            if (count>0){
//                return  Result.error("用户名已存在");
//            }else{
//                int orderTransType = LansTools.getUser().getOrderTransType();
//                user.setAppkey(LansTools.getUser().getAppkey());
//                user.setRoles(RoleTag.ROLE_WORKER);
//                user.setOrderTransType(orderTransType);//增加单据流转类型
//                boolean save = userService.saveOrUpdate(user);
//            }
//        }
//
//      return  Result.success();

        //1. 先校验管理员---不能添加管理员
        if (user.getRoles().contains(RoleTag.ROLE_ADMIN)){
            //有一个地方---依据角色选择管理员---限制了只能有1个
            return  Result.error("不能添加管理员,请重新选择角色!");
        }

        //获取当前机构的管理员
        User user_admin = userService.getAdminByAppKey(LansTools.getUser().getAppkey());

        List<User> list = userService.list(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername()));
        if (!list.isEmpty()) {
            // 情况1：用户名已被其他用户占用（新增时或ID不匹配时）
            if (list.size() > 1 || user.getId() == null  || !Objects.equals(list.get(0).getId(), user.getId())) {
                return Result.error("用户名已存在");
            }
        }
        //1.先判断用户名是否存在了
        if (user.getId() > 0) { //更新
            boolean update = userService.update(new LambdaUpdateWrapper<User>()
                    .set(User::getNickname, user.getNickname())
                    .set(User::getUsername, user.getUsername())
                    .set(User::getRoles, user.getRoles())
                    .set(User::getPassword, user.getPassword())
                    .set(User::getMobile, user.getMobile())
                    .eq(User::getId, user.getId()));
        } else {//新增
            int orderTransType = LansTools.getUser().getOrderTransType();
            user.setAppkey(LansTools.getUser().getAppkey());
            user.setRoles(RoleTag.ROLE_WORKER);
            user.setOrderTransType(orderTransType);//增加单据流转类型
            user.setType(user_admin.getType());
            userService.save(user);
        }

        return Result.success();
    }

    @GetMapping("/listDriver")
    public Result listDriver(){
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().eq(User::getAppkey, appkey)
                .like(User::getRoles, RoleTag.ROLE_DRIVER);
        List<User> list = userService.list(queryWrapper);
        return Result.success(list);

    }
}



































