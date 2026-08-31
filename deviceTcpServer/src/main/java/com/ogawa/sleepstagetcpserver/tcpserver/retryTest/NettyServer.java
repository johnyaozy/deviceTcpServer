package com.ogawa.sleepstagetcpserver.tcpserver.retryTest;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.util.CharsetUtil;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
/**
 * @author yaozhenyang
 * @fileName NettyServer
 * @createTime 2024-07-08 15:06
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 * 为了实现消息的重发机制，我们可以在服务端为每个需要响应的消息设置一个重试次数的计数器。当服务端发送消息后，如果在指定时间内没有收到客户端的响应，服务端将记录下这次发送的消息，并且在一定时间后再次尝试发送该消息。如果达到最大重试次数仍然没有收到响应，服务端可以选择将消息丢弃或者进行其他处理。
 *
 * * 在这个例子中，我们为每个需要响应的消息创建了一个MessageInfo对象，该对象包含了消息ID、消息内容、通道、重试次数以及响应内容。我们使用了一个ScheduledExecutorService来调度重试任务。每当服务端发送一个需要响应的消息后，它都会在messageInfos中注册这个消息，并且启动一个定时任务来重试发送该消息，如果在指定时间内没有收到响应。
 *
 * 当客户端响应消息到达服务端时，服务端会从messageInfos中获取对应的MessageInfo对象，设置响应内容，并取消定时任务。如果在达到最大重试次数后，服务端还没有收到客户端的响应，它将从messageInfos中移除该消息信息，并且打印一条日志消息说明消息已被丢弃。
 *
 * 请注意，这个示例中的重试机制是基于定时任务实现的，实际应用中可能需要根据实际网络状况和业务需求调整重试策略。
 */
public class NettyServer {

    private final int port;
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private ConcurrentMap<String, Channel> channels = new ConcurrentHashMap<>();
    private ConcurrentMap<String, MessageInfo> messageInfos = new ConcurrentHashMap<>();
    private ScheduledExecutorService scheduler;

    public NettyServer(int port, ScheduledExecutorService scheduler) {
        this.port = port;
        this.scheduler = scheduler;
    }

    public void start() throws Exception {
        bossGroup = new NioEventLoopGroup();
        workerGroup = new NioEventLoopGroup();
        try {
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<Channel>() {
                        @Override
                        protected void initChannel(Channel ch) throws Exception {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast(new StringDecoder(CharsetUtil.UTF_8));
                            pipeline.addLast(new StringEncoder(CharsetUtil.UTF_8));
                            pipeline.addLast(new ServerHandler(channels));
                        }
                    });

            ChannelFuture f = b.bind(port).sync();
            f.channel().closeFuture().sync();
        } finally {
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
        }
    }

    public void sendMessageToClient(String clientId, String messageId, String message, boolean needResponse) {
        Channel channel = channels.get(clientId);
        if (channel != null) {
            if (needResponse) {
                MessageInfo messageInfo = new MessageInfo(messageId, message, channel, 0);
                messageInfos.put(messageId, messageInfo);
                scheduleResend(messageInfo);
            } else {
                channel.writeAndFlush(message);
            }
        }
    }

    private void scheduleResend(MessageInfo messageInfo) {
        int retryCount = messageInfo.getRetryCount();
        if (retryCount < 3) { // 假设我们设置的最大重试次数为3
            scheduler.schedule(() -> {
                Channel channel = messageInfo.getChannel();
                if (channel.isActive()) {
                    channel.writeAndFlush(messageInfo.getMessage());
                    messageInfo.setRetryCount(retryCount + 1);
                    scheduleResend(messageInfo); // 递归调用以进行重试
                } else {
                    messageInfos.remove(messageInfo.getMessageId());
                }
            }, retryCount * 10L, TimeUnit.SECONDS); // 每次重试间隔增加10秒
        } else {
            System.out.println("Message " + messageInfo.getMessageId() + " reached maximum retries, discarding.");
            messageInfos.remove(messageInfo.getMessageId());
        }
    }

    public static void main(String[] args) throws Exception {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4); // 创建一个定时任务执行器
        NettyServer server = new NettyServer(8000, scheduler);
        server.start();
    }

    private class ServerHandler extends SimpleChannelInboundHandler<String> {

        private ConcurrentMap<String, Channel> channels;

        public ServerHandler(ConcurrentMap<String, Channel> channels) {
            this.channels = channels;
        }

        @Override
        public void channelActive(ChannelHandlerContext ctx) throws Exception {
            String clientId = ctx.channel().remoteAddress().toString();
            channels.put(clientId, ctx.channel());
        }

        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
            String[] parts = msg.split(":");
            String clientId = ctx.channel().remoteAddress().toString();
            String[] messageId = parts;
            String response = parts[1];

            MessageInfo messageInfo = messageInfos.get(messageId);
            if (messageInfo != null) {
                messageInfo.setResponse(response);
                messageInfos.remove(messageId);
                // 取消重试任务
                scheduler.shutdown();
                // 处理响应
            }

            // 处理客户端的其他消息

            // 发送响应给客户端，如果需要的话
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
            cause.printStackTrace();
            ctx.close();
        }
    }

    private class MessageInfo {
        private String messageId;
        private String message;
        private Channel channel;
        private AtomicInteger retryCount = new AtomicInteger(0);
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
}
