package com.lans.sorting.utils

import java.util.concurrent.ExecutorService
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

object ThreadPoolUtil {

    // 获取当前设备的 CPU 核心数
    private val CPU_COUNT = Runtime.getRuntime().availableProcessors()
    // 线程池的核心线程数为 CPU 核心数 + 1
    private val CORE_POOL_SIZE = CPU_COUNT + 1
    // 线程池的最大线程数为 CPU 核心数的两倍加 1
    private val MAXIMUM_POOL_SIZE = CPU_COUNT * 2 + 1
    // 当线程数大于核心线程数时，多余的空闲线程的存活时间为 1 秒
    private val KEEP_ALIVE_TIME = 1L

    // 创建一个线程池，用于执行异步任务
    private val executor: ExecutorService = ThreadPoolExecutor(
        CORE_POOL_SIZE,                      // 核心线程数
        MAXIMUM_POOL_SIZE,                   // 最大线程数
        KEEP_ALIVE_TIME,                     // 空闲线程存活时间
        TimeUnit.SECONDS,                    // 存活时间的单位
        LinkedBlockingQueue<Runnable>()       // 等待执行的任务队列
    )

    /**
     * 将任务提交到线程池中异步执行
     * @param runnable 要执行的任务
     */
    fun execute(runnable: Runnable) {
        executor.execute(runnable)
    }
}