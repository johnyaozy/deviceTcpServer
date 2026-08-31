package com.ogawa.sleepstagetcpserver.testtcpserver;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * @author yaozhenyang
 * @fileName SimpleChatClientHandler
 * @createTime 2023-08-18 10:56
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@Slf4j
public class SimpleChatClientHandler extends SimpleChannelInboundHandler<String> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String s) throws Exception {
        log.info("有消息，{}", s);
        Channel channel = ctx.channel();
        System.out.println(channel+" , "+s);
    }
}
