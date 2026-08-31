package com.ogawa.sleepstagetcpserver.redisListener;

import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import io.netty.util.TimerTask;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @author yaozhenyang
 * @fileName RetrySender
 * @createTime 2024-06-03 14:43
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
public class RetrySender {
    private static final int MAX_RETRIES = 2;
    private final HashedWheelTimer timer = new HashedWheelTimer();
    private final ConcurrentHashMap<Channel, Timeout> retryTimeouts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Integer> retryCounts = new ConcurrentHashMap<>();

    public void sendMessageWithRetry(Channel channel, Object message, String mes) {
        // 发送消息并监听结果
        channel.writeAndFlush(message).addListener((ChannelFuture future) -> {
            if (!future.isSuccess()) {
                // 如果发送失败，立即重试（或者你可以选择不这样做）
                // 这里简化处理，直接认为发送失败即需要重试
                retrySendMessage(channel, message);
            } else {
                // 发送成功，取消任何计划的重试任务
                cancelRetryTask(channel, mes);
            }
        });
        // 安排一个重试任务
        scheduleRetryTask(channel, message, mes);
    }

    private void scheduleRetryTask(Channel channel, Object message, String mes) {
        Timeout timeout = timer.newTimeout(new TimerTask() {
            @Override
            public void run(Timeout timeout) throws Exception {
                // 检查是否已经重试了两次
                if (hasReachedMaxRetries(mes)) {
                    // 停止重试
                    return;
                }
                // 重发消息
                retrySendMessage(channel, message);
                System.out.println("scheduleRetryTask.retrySendMessage");

                // 增加重试计数器（在这个例子中，我们假设每次重试都会增加计数器）
                // 注意：在真实场景中，你可能需要更复杂的逻辑来跟踪每个消息的重试次数
                incrementRetryCount(mes);

                // 你可以在这里选择是否再次安排重试任务，但在这个例子中，我们只重试两次
            }
        }, 1, TimeUnit.SECONDS); // 一秒后执行

        // 保存对Timeout的引用以便能够取消它
        retryTimeouts.put(channel, timeout);
    }

    private void retrySendMessage(Channel channel, Object message) {
        // 在这里重新发送消息
        ByteBuf buf = Unpooled.buffer();//netty需要用ByteBuf传输
        buf.writeBytes((byte[]) message);//对接需要16进制转byte，写人ByteBuf
        channel.writeAndFlush(buf);
    }

    private void cancelRetryTask(Channel channel, String mes) {
        // 取消计划的重试任务（如果有的话）
        Timeout timeout = retryTimeouts.remove(channel);
        retryCounts.remove(mes);
        if (timeout != null) {
            timeout.cancel();
        }
    }

    // 假设我们有一个简单的方法来跟踪每个Channel的重试次数
    // 在真实场景中，你可能需要更复杂的逻辑来跟踪每个消息的重试次数
    // 假设messageId是一个唯一标识消息的UUID
    private void incrementRetryCount(String mes) {
        // 可能需要一个更复杂的机制来跟踪每个消息的重试次数
        // ...
        // 直接将mes作为跟踪标记
        retryCounts.put(mes, retryCounts.getOrDefault(mes, 0) + 1);
    }

    private boolean hasReachedMaxRetries(String mes) {
        System.out.println("消息重发：" + retryCounts.getOrDefault(mes, 0) + "次");
        // 这里只是一个示例，实际上你可能需要检查与消息相关联的重试次数
        return retryCounts.getOrDefault(mes, 0) == MAX_RETRIES;
        //return false; // 示例中总是返回false，表示没有达到最大重试次数
    }

}
