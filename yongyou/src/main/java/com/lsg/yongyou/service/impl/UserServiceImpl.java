package com.lsg.yongyou.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.config.RoleTag;
import com.lsg.yongyou.mapper.UserMapper;
import com.lsg.yongyou.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author HP
* @description 针对表【user】的数据库操作Service实现
* @createDate 2025-02-25 10:32:32
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService {
    @Autowired
    UserMapper userMapper;




    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.queryByUserName(username);
        //判断是否到期了
        if (user == null) {
            log.error("用户未找到");
            throw new UsernameNotFoundException("用户未找到");
        }
        //获取user角色
//        List<Role> list_roles = roleService.getRolesByUserId(user.getId());
//        List<String> list_roles_s = list_roles.stream().map(Role::getTag).toList();
//        user.setRoles(list_roles);
//        //获取用户权限
//        List<Permission> list_perms = permissionService.getPermListByUid(user.getId());
//        user.setPerms(list_perms);

//        user.setAuthorities(AuthorityUtils.createAuthorityList(list_roles_s));//角色--也可以添加权限--authorities是一个list<stirng>类型
//          List<String> list_roles_s = new ArrayList<>();
//          list_roles_s.add("admin");
//          user.setRoles(list_roles_s);
//
//        user.setAuthorities(AuthorityUtils.createAuthorityList(list_roles_s));//角色--也可以添加权限--authorities是一个list<stirng>类型
        return user;
    }

    @Override
    public User getAdminByAppKey(String appKey) {
        User user = getOneOpt(new LambdaQueryWrapper<User>().eq(User::getAppkey, appKey).like(User::getRoles, RoleTag.ROLE_ADMIN)).orElse(null);
        return user;
    }

    @Override
    public List<User> listAllAdmin() {
        List<User> list = list(new LambdaQueryWrapper<User>().like(User::getRoles, RoleTag.ROLE_ADMIN));
        return list;
    }
}




