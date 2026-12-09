package com.lsg.yongyou.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lsg.yongyou.bean.User;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
* @author HP
* @description 针对表【user】的数据库操作Mapper
* @createDate 2025-02-25 10:32:32
* @Entity com.langjiu.bean.User
*/
public interface UserMapper extends BaseMapper<User> {
    @Select("select * from user where username = #{username}")
    User queryByUserName(String username);

    @Select("select u.* from user u " +
            "inner join user_role ur on u.id = ur.userId " +
            "inner join role r on ur.roleId = r.id " +
            "where r.tag = #{roleTag}")
    List<User> queryByRoleTag(String roleTag);



}




