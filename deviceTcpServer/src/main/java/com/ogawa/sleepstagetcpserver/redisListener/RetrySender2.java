package com.ogawa.sleepstagetcpserver.redisListener;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.util.CharsetUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @author yaozhenyang
 * @fileName ResendChannelHandler
 * @createTime 2024-06-04 10:24
 * @email yzy.tao@ogawatech.com.cn
 * @describe 通过客户端的响应来取消重发任务
 */
public class RetrySender2 {

    // 消息标记 <-> 需要重发的消息实体
    public static final Map<String, ResendMessage> RESEND_CHANNEL_MAP = new ConcurrentHashMap<>();

    public static final DateTimeFormatter DTF_YMD_HMS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    public void sendMessageWithRetry(Channel channel, Object message, String mes, String sn) {
        fistSendMessage(channel, message, mes, sn);
        // 设置周期性定时任务，1 秒后执行，每隔 1s 执行一次
        channel.eventLoop().scheduleAtFixedRate(new Runnable() {
            public void run() {
                if (RESEND_CHANNEL_MAP.size() > 0) {
                    for (Map.Entry<String, ResendMessage> messageObjectEntry : RESEND_CHANNEL_MAP.entrySet()) {
                        ResendMessage resendMessage = messageObjectEntry.getValue();

                        // 重试次数
                        Integer retry = resendMessage.getRetry();

                        if (retry < 3) {
                            Channel clientChannel = resendMessage.getChannel();

                            // 重发消息
                            retrySendMessage(clientChannel, resendMessage.getMessage());

                            resendMessage.setRetry(++retry);

                            System.out.println(DTF_YMD_HMS.format(LocalDateTime.now()) + ": 重发消息 -> " + Arrays.toString(resendMessage.getMessage()));
                        }
                    }
                }
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    public void fistSendMessage(Channel channel, Object message, String mes, String sn) {
        ByteBuf buf = Unpooled.buffer();//netty需要用ByteBuf传输
        buf.writeBytes((byte[]) message);//对接需要16进制转byte，写人ByteBuf
        channel.writeAndFlush(buf);

        ResendMessage resendMessage = new ResendMessage(channel,
                sn,
                (byte[]) message,
                mes
        );
        RESEND_CHANNEL_MAP.put(mes, resendMessage);
    }

    public void retrySendMessage(Channel channel, Object message) {
        ByteBuf buf = Unpooled.buffer();//netty需要用ByteBuf传输
        buf.writeBytes((byte[]) message);//对接需要16进制转byte，写人ByteBuf
        channel.writeAndFlush(buf);
    }

    public void cancelRetryTask(String mes) {
        RESEND_CHANNEL_MAP.remove(mes);
    }
    public Integer getTaskSize() {
        return RESEND_CHANNEL_MAP.size();
    }
    public Set<String> getAllTaskKey() {
        return RESEND_CHANNEL_MAP.keySet();
    }
}
