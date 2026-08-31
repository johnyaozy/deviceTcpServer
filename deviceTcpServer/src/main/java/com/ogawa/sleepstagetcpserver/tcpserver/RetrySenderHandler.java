package com.ogawa.sleepstagetcpserver.tcpserver;

import com.ogawa.sleepstagetcpserver.redisListener.RetrySender2;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

/**
 * @author yaozhenyang
 * @fileName RetrySenderHandler
 * @createTime 2024-06-04 13:54
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
public class RetrySenderHandler extends SimpleChannelInboundHandler<String> {
    private final RetrySender2 retrySender2 = new RetrySender2();

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        // 接收确认消息或其他响应
        System.out.println("cancelRetryTask: " + msg);
        // 清理重发任务
        retrySender2.cancelRetryTask(msg);
    }
}
