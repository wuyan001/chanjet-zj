package com.lsg.yongyou.controller;

import com.lsg.yongyou.utils.Result;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutorService;

@Slf4j
@RestController
@RequestMapping("test")
public class TestController implements ErrorController {
    @RequestMapping("/test")
    public Result handleError(HttpServletRequest request) {
        // 从 request 里取错误信息
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object exception = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object uri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        int code = status != null ? Integer.parseInt(status.toString()) : 500;
        String msg = message != null ? message.toString() : "系统异常";

        // 打印堆栈（如果是异常）
        if (exception instanceof Throwable t) {
            log.error("请求 {} 出错", uri, t);
        }

        return Result.error( msg);
    }




}
