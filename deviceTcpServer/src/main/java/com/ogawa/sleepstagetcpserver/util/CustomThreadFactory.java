package com.ogawa.sleepstagetcpserver.util;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author yaozhenyang
 * @fileName CustomThreadFactory
 * @createTime 2023-08-31 10:59
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
public class CustomThreadFactory implements ThreadFactory {
    /**
     * 计数器
     */
    private final AtomicInteger i = new AtomicInteger(1);

    @Override
    public Thread newThread(Runnable r) {
        // 创建线程，并指定任务
        Thread thread = new Thread(r);
        // 设置线程名称
        thread.setName("线程" + i.getAndIncrement() + "号");
        // 返回线程
        return thread;
    }

    public Thread newThreadAndSetName(Runnable r, String name) {
        // 创建线程，并指定任务
        Thread thread = new Thread(r);
        // 设置线程名称
        thread.setName("线程" + i.getAndIncrement() + name + "号");
        // 返回线程
        return thread;
    }

//    private int count = 0;
//    private final String namePrefix;
//
//    public CustomThreadFactory(String namePrefix) {
//        this.namePrefix = namePrefix;
//    }
//
//    @Override
//    public Thread newThread(Runnable r) {
//        count++;
//        Thread thread = new Thread(r);
//        thread.setName(namePrefix + "-" + count);
//        return thread;
//    }
//
//    ThreadPoolExecutor executor = new ThreadPoolExecutor(
//            5, // 核心线程数
//            10, // 最大线程数
//            60L, // 线程空闲超过60秒则销毁
//            TimeUnit.SECONDS, // 时间单位是秒
//            new SynchronousQueue<>(), // 使用SynchronousQueue作为任务队列，此队列不允许存储任务
//            new CustomThreadFactory("MyThreadPoolThread") // 自定义线程工厂
//    );
}
