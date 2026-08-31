package com.ogawa.sleepstagetcpserver.tcpserver;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;

/**
 * @author yaozhenyang
 * @fileName MyIdleHandlerHandler
 * @createTime 2023-06-10 10:39
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@Slf4j
public class MyIdleHandlerHandler extends ChannelInboundHandlerAdapter {
    /**
     * @param ctx 上下文
     * @param evt 事件
     * @throws Exception 异常
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            // 将 evt 向下转型
            IdleStateEvent event = (IdleStateEvent) evt;
            String eventType = null;
            switch (event.state()) {
                case READER_IDLE:
                    eventType = "读空闲";
                    break;
                case WRITER_IDLE:
                    eventType = "写空闲";
                    break;
                case ALL_IDLE:
                    eventType = "读写空闲";
                    break;
            }
//            AttributeKey<String> attributeKey = AttributeKey.valueOf("mac");
//            String theChannelMac = ctx.channel().attr(attributeKey).get();//获取key参数值
            log.info("eventType :{} #", eventType);

            if (eventType.equals("读写空闲")) {
                ctx.close();
            }
//            System.out.println(ctx.channel().remoteAddress() + "--超时事件发生-->" + eventType);
//            System.out.println("服务器做相应处理......");
        } else {
            // 事件不是一个 IdleStateEvent 的话，就将它传递给下一个处理程序
            super.userEventTriggered(ctx, evt);
        }
    }
}
