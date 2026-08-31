package com.ogawa.sleepstagetcpserver.util;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;

/**
 * @author yaozhenyang
 * @fileName MyClass
 * @createTime 2023-09-01 9:33
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
public class MyClass {
    private static final Map<String, ScheduledExecutorService> executors = new HashMap<>();

    public static void addExecutor(String name, ScheduledExecutorService executor) {
        executors.put(name, executor);
    }

    public static ScheduledExecutorService getExecutor(String name) {
        return executors.get(name);
    }

    public static void removeExecutor(String name) {
        executors.remove(name);
    }
}
