package com.lsg.yongyou.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.dto.*;
import com.lsg.yongyou.service.TicketService;
import com.lsg.yongyou.service.TokenService;
import com.lsg.yongyou.utils.AESUtils;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("yy")
@Slf4j
public class TicketController {

    @Autowired
    TicketService ticketService;
    @Autowired
    TokenService tokenService;
    @Autowired
    RestClient restClient;
    /**
     * 用友的通知类型消息
     * ticket:每10分钟发送一次,30分钟失效
     */
    @PostMapping("/appTicket")
    public Map<String, String> appTicket(@RequestBody EncodeTicket encodeTicket) throws Exception {
        String json = AESUtils.aesDecrypt(encodeTicket.getEncryptMsg(), "lsglsglsglsglsgl");
        //进行解析
        ResponseTicket responseTicket = JSON.parseObject(json, ResponseTicket.class);
        if (responseTicket.getMsgType().equals("APP_TICKET")) {
            //直接覆盖app-ticket
            Ticket ticket_old = ticketService.getOneOpt(new QueryWrapper<Ticket>().eq("appKey", responseTicket.getAppKey())).orElse(null);
            if (ticket_old == null) {
                ticket_old = new Ticket();
            }
            ticket_old.setAppKey(responseTicket.getAppKey());
            ticket_old.setTicket(responseTicket.getBizContent().getAppTicket());
            ticket_old.setUpdateTime(DateUtils.get_hms2());
            ticketService.updateById(ticket_old);
        }
        Map<String, String> map = new HashMap<>();
        map.put("result", "success");
        return map;
    }


    @GetMapping("/getToken")
    public Result getToken(String appKey) {
        Result result_token = tokenService.getToken(appKey);
        return result_token;
    }

}

















