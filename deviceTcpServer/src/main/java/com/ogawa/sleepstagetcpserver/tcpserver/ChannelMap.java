package com.ogawa.sleepstagetcpserver.tcpserver;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author yaozhenyang
 * @fileName ChannelMap
 * @createTime 2023-05-06 17:17
 * @email yzy.tao@ogawatech.com.cn
 * @describe 连接通道保存MAP
 */
public class ChannelMap {
    /**
     * 存放客户端标识ID（消息ID）与channel的对应关系
     */
    private static volatile ConcurrentHashMap<String, Channel> channelMap = null;

    private ChannelMap() {
    }

    public static ConcurrentHashMap<String, Channel> getChannelMap() {
        if (null == channelMap) {
            synchronized (ChannelMap.class) {
                if (null == channelMap) {
                    channelMap = new ConcurrentHashMap<>();
                }
            }
        }
        return channelMap;
    }

    public static Channel getChannel(String id) {
        return getChannelMap().get(id);
    }

    public static Boolean containsKey(String key) {
        boolean flag = false;
        if (getChannelMap() != null) {
            flag = getChannelMap().containsKey(key);
        }
        return flag;
    }

    public static Boolean containsValue(Channel channel) {
        boolean flag = false;
        if (getChannelMap() != null) {
            flag = getChannelMap().containsValue(channel);
        }
        return flag;
    }

    public static void put(String key, Channel channel) {
        if (getChannelMap() != null) {
            getChannelMap().put(key, channel);
        }
    }

    public static Channel getChannelById(String id) {
        if (getChannelMap() != null) {
            return getChannelMap().get(id);
        }
        return null;
    }

    public static Integer getChannelSize() {
        if (getChannelMap() == null) {
            return 0;
        } else {
            return getChannelMap().size();
        }
    }

    public static String getIdByChannel(ChannelHandlerContext ctx) {
        for (String key : getChannelMap().keySet()) {
            if (getChannelMap().get(key).equals(ctx.channel())) {
                return key;
            }
        }
        return "";
    }



    //有的使用mac作用标识有的使用sn作为标识
    //这里的mac的例子是28372FBD091A，大写，没有“:”
    //sn的例子是28372FBD091A03，03标识左设备，不分左右的设备默认也是03
    //获取mac
    public static String getMacByChannel(ChannelHandlerContext ctx) {
        String shortestMacId = null;

        for (Map.Entry<String, Channel> entry : getChannelMap().entrySet()) {
            if (entry.getValue().equals(ctx.channel())) {
                String id = entry.getKey();

                // 检查ID是否符合MAC地址长度标准（通常是12位或17位）
                if (isValidMacFormat(id)) {
                    // 如果当前没有找到MAC ID，或者找到更短的MAC ID
                    if (shortestMacId == null || id.length() < shortestMacId.length()) {
                        shortestMacId = id;
                    }
                    // 如果长度相同，可以选择其他标准（如字典序）
                    else if (id.length() == shortestMacId.length() && id.compareTo(shortestMacId) < 0) {
                        shortestMacId = id;
                    }
                }
            }
        }

        return shortestMacId != null ? shortestMacId : "";
    }

    /**
     * 检查ID长度是否符合MAC地址标准
     * MAC地址通常有几种格式：
     * - 12位：000000000000 （无分隔符）
     * - 17位：00:00:00:00:00:00 或 00-00-00-00-00-00 （有分隔符）
     */
    private static boolean isValidMacLength(String id) {
        int length = id.length();
        return length == 12 || length == 17;
    }

    // 或者更严格的MAC地址格式验证（可选）
    private static boolean isValidMacFormat(String id) {
        if (id == null) return false;

        // 12位数字和字母（无分隔符）
        if (id.length() == 12) {
            return id.matches("[0-9A-Fa-f]{12}");
        }
        // 17位带分隔符（冒号或连字符）
        else if (id.length() == 17) {
            return id.matches("([0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}");
        }

        return false;
    }
}
