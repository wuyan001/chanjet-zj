package com.lsg.yongyou.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lsg.yongyou.bean.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

/**
* @author HP
* @description 针对表【user】的数据库操作Service
* @createDate 2025-02-25 10:32:32
*/
public interface UserService extends IService<User>,UserDetailsService {

    public User getAdminByAppKey(String appKey);
    public List<User> listAllAdmin();
}
