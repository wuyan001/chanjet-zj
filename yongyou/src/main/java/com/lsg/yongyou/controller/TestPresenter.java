package com.lsg.yongyou.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;

@Service
public class TestPresenter {
    @Autowired
    @Qualifier("cachedExecutorService")
    ExecutorService executorService;

    @Async("cachedExecutorService")
    public void haha(){
        System.out.println("threadname::"+Thread.currentThread().getName()+"::"+Thread.currentThread().getId());
    }

    public void haha2(){
        executorService.execute(()->{
            System.out.println("threadname::" + Thread.currentThread().getName() + "::" + Thread.currentThread().getId());
        });
    }
}
