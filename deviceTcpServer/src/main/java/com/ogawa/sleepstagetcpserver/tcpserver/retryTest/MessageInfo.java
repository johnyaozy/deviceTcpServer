package com.ogawa.sleepstagetcpserver.tcpserver.retryTest;

import io.netty.channel.Channel;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author yaozhenyang
 * @fileName MessageInfo
 * @createTime 2024-07-08 14:54
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
public class MessageInfo {
    private final String messageId;
    private final String message;
    private final Channel channel;
    private final AtomicInteger retryCount = new AtomicInteger(0);
    private String response;

    public MessageInfo(String messageId, String message, Channel channel, int retryCount) {
        this.messageId = messageId;
        this.message = message;
        this.channel = channel;
        this.retryCount.set(retryCount);
    }

    public String getMessageId() {
        return messageId;
    }

    public String getMessage() {
        return message;
    }

    public Channel getChannel() {
        return channel;
    }

    public int getRetryCount() {
        return retryCount.get();
    }

    public void setRetryCount(int retryCount) {
        this.retryCount.set(retryCount);
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }
}
