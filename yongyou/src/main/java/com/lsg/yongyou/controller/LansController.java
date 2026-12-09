package com.lsg.yongyou.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lsg.yongyou.bean.Ticket;
import com.lsg.yongyou.bean.Token;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.config.RoleTag;
import com.lsg.yongyou.service.TicketService;
import com.lsg.yongyou.service.TokenService;
import com.lsg.yongyou.service.UserService;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("lans")
public class LansController {
    @Autowired
    UserService uerService;
    @Autowired
    TokenService tokenService;
    @Autowired
    TicketService ticketService;

    @GetMapping("listAdmins")
    public Result listAdmins(){
        List<User> list_user = uerService.list(new LambdaQueryWrapper<User>().eq(User::getRoles, RoleTag.ROLE_ADMIN));
        list_user.forEach(this::addUserOptions);
        return  Result.success(list_user);
    }



    @GetMapping("getById")
    public Result getById(Long adminId){
        //有新增的
        User user = uerService.getById(adminId);
        if (user!=null){
            addUserOptions(user);
        }
        return Result.success(user);
    }

    @PostMapping("saveOrUpdate")
    public Result saveOrUpdate(@RequestBody User user){
        Ticket ticket = ticketService.getOneOpt(new LambdaQueryWrapper<Ticket>().eq(Ticket::getAppKey, user.getAppkey())).orElse(null);
        if (ticket == null){
            ticket = new Ticket();
        }
        ticket.setAppKey(user.getAppkey());
        ticket.setAppSecret(user.getAppSecret());
        ticket.setCertificate(user.getCertificate());
        ticket.setYyAccount(user.getYyAccount());
        ticket.setYyPassword(user.getYyPassword());
        ticket.setPort(user.getPort());
        if (user.getType() == 1){
            ticket.setUserName("hyc");
        }else if (user.getType() == 2){
            ticket.setUserName("T+");
        }
//        else if (user.getType() == 3){
//            ticket.setUserName("hsy");
//        }
        ticketService.saveOrUpdate(ticket);
        Token token = tokenService.getOneOpt(new LambdaQueryWrapper<Token>().eq(Token::getAppKey, user.getAppkey())).orElse(null);
        if (token ==null){
          token = new Token();
        }
        token.setAppKey(user.getAppkey());
        token.setAppSecret(user.getAppSecret());
        token.setBookid(user.getBookid());
        tokenService.saveOrUpdate( token);

        //3.获取user的admin
        User user_admin = uerService.getById(user.getId());
        if (user_admin == null){
            user_admin = new User();
        }
        user_admin.setUsername(user.getUsername());
        user_admin.setPassword(user.getPassword());
        user_admin.setType(user.getType());
        user_admin.setNickname(user.getNickname());
        user_admin.setOrderTransType(user.getOrderTransType());
        user_admin.setAppkey(user.getAppkey());
        user_admin.setRoles(RoleTag.ROLE_ADMIN);
        uerService.saveOrUpdate(user_admin);

        //将当前机构下所有用户的orderTransType都进行修改
        boolean update = uerService.update(new LambdaUpdateWrapper<User>()
                .set(User::getOrderTransType, user.getOrderTransType())
                .eq(User::getAppkey, user.getAppkey()));
        return Result.success(user);
    }

    private void addUserOptions(User user) {
        //1.获取对应token
        Token token = tokenService.getOneOpt(new LambdaQueryWrapper<Token>().eq(Token::getAppKey, user.getAppkey())).orElse(null);
        if (token !=null){
            user.setAppSecret(token.getAppSecret());
            user.setBookid(token.getBookid());
        }
        //2.获取对应的凭证
        Ticket ticket = ticketService.getOneOpt(new LambdaQueryWrapper<Ticket>().eq(Ticket::getAppKey, user.getAppkey())).orElse(null);
        if (ticket != null){
            user.setCertificate(ticket.getCertificate());
            user.setYyAccount(ticket.getYyAccount());
            user.setYyPassword(ticket.getYyPassword());
            user.setPort(ticket.getPort());
        }
    }
}
