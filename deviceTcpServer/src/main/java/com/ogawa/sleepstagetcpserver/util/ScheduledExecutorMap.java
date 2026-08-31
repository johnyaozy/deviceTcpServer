package com.ogawa.sleepstagetcpserver.util;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;


public class ScheduledExecutorMap {
    private static volatile ConcurrentHashMap<String, ScheduledExecutorService> scheduledExecutorMap = null;

    private ScheduledExecutorMap() {
    }

    public static ConcurrentHashMap<String, ScheduledExecutorService> getScheduledExecutorMap() {
        if (null == scheduledExecutorMap) {
            synchronized (ScheduledExecutorMap.class) {
                if (null == scheduledExecutorMap) {
                    scheduledExecutorMap = new ConcurrentHashMap<>();
                }
            }
        }
        return scheduledExecutorMap;
    }

//    public static void addExecutor(String name, ScheduledExecutorService executor) {
//        scheduledExecutorMap.put(name, executor);
//    }
//
//    public static ScheduledExecutorService getExecutor(String name) {
//        return scheduledExecutorMap.get(name);
//    }
//
//    public static void removeExecutor(String name) {
//        scheduledExecutorMap.remove(name);
//    }

    private static volatile ConcurrentHashMap<String, Thread> runnableMap = null;

    public static ConcurrentHashMap<String, Thread> getRunnableMap() {
        if (null == runnableMap) {
            synchronized (ScheduledExecutorMap.class) {
                if (null == runnableMap) {
                    runnableMap = new ConcurrentHashMap<>();
                }
            }
        }
        return runnableMap;
    }
}
