//package com.ogawa.sleepstagetcpserver.tcpserver;
//
//import com.ogawa.sleepstagetcpserver.config.McProperties;
//import io.netty.bootstrap.ServerBootstrap;
//import io.netty.channel.*;
//import io.netty.channel.nio.NioEventLoopGroup;
//import io.netty.channel.socket.nio.NioServerSocketChannel;
//import io.netty.handler.ipfilter.IpFilterRule;
//import io.netty.handler.ipfilter.IpFilterRuleType;
//import io.netty.handler.ipfilter.RuleBasedIpFilter;
//import io.netty.handler.timeout.IdleStateHandler;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.net.InetSocketAddress;
//import java.util.Date;
//import java.util.concurrent.TimeUnit;
//
///**
// * @author yaozhenyang
// * @fileName TcpServer
// * @createTime 2024-06-29 11:12
// * @email yzy.tao@ogawatech.com.cn
// * @describe
// */
//@Component
//public class TcpServer {
//    private final McProperties mcProperties;
//
//    @Autowired
//    public TcpServer(McProperties mcProperties) {
//        this.mcProperties = mcProperties;
//    }
//
//    public void start() throws Exception {
//        int port = mcProperties.getTcpserver().getPort();
//
//        //public void startServer() {
//        ServerBootstrap bootStrap = new ServerBootstrap();
//        //worker和boss
//        EventLoopGroup boss = new NioEventLoopGroup();
//        EventLoopGroup worker = new NioEventLoopGroup();
//
////        final IpSubnetFilterRule ipSubnetFilterRule
////                = new IpSubnetFilterRule("127.0.0.1", 8, IpFilterRuleType.REJECT);
////        final RuleBasedIpFilter ruleBasedIpFilter = new RuleBasedIpFilter(ipSubnetFilterRule);
//
//        IpFilterRule rejectFromRedis = new IpFilterRule() {
//            @Override
//            public boolean matches(InetSocketAddress remoteAddress) {
//                String ip = remoteAddress.getAddress().getHostAddress();
//                boolean isMatch = false;
//                //验证ip是否在黑名单中
//                //isMatch = Boolean.TRUE.equals(RedisUtil.redis.opsForSet().isMember("blacklist:ip", ip));
//                System.out.printf("%nisMatch: %s; ip: %s; %tc%n", isMatch, ip, new Date());
//                return isMatch;
//            }
//
//            @Override
//            public IpFilterRuleType ruleType() {
//                return IpFilterRuleType.REJECT;
//            }
//        };
//
//        //RuleBasedIpFilter filter = new RuleBasedIpFilter(rejectFromRedis);
//        RuleBasedIpFilter filter = new RuleBasedIpFilter();
//
//        try {
//            bootStrap.group(boss, worker);
//            //创建socket工厂
//            bootStrap.channel(NioServerSocketChannel.class);
//            //设置管道工厂
//            bootStrap.childHandler(new ChannelInitializer<Channel>() {
//                @Override
//                protected void initChannel(Channel channel) throws Exception {
//                    // 1.定义分隔符
//                    //ByteBuf delimiter = Unpooled.copiedBuffer("7E".getBytes());
//                    // 2.添加分隔符解码器 单条消息最大长度1024，
//                    // 当到达长度后仍然没有查找到分隔符，就抛TooLongFrameException
//                    // 第二个参数是分隔符缓冲对象
//                    //channel.pipeline().addLast(new DelimiterBasedFrameDecoder(1024, delimiter));
//
//
//                    //解码器,指定解码器，因为接收的数据是ascii码，解码器无法完美解码，会乱码，故不使用
//                    //channel.pipeline().addLast(new StringDecoder());
//                    //channel.pipeline().addLast(new StringEncoder());//编码器
//
//                    //channel.pipeline().addLast("ipFilter", ruleBasedIpFilter);
//
//                    //channel.pipeline().addLast("ipFilter", filter);
//
//                    //channel.pipeline().addLast(new IdleStateHandler(5, 5, 10, TimeUnit.SECONDS));
//
//
//                    channel.pipeline().addLast(new MessageDecoderHandler());
//                    //channel.pipeline().addLast(new DecoderHandler());
//                    //channel.pipeline().addLast(new DelimiterBasedFrameDecoder(256, (new byte[]{0x7E}));
//
//                    //channel.pipeline().addLast(new ServerHandler());
//
//                    //身份验证，针对mac
//                    channel.pipeline().addLast(new ChannelAuthHandler());
//
//                    //心跳检测，秒读空闲 秒写空闲 秒读写空闲
//                    channel.pipeline().addLast(new IdleStateHandler(12, 12, 12, TimeUnit.SECONDS));
//
//                    channel.pipeline().addLast(new SleepStageHandler());
//                    channel.pipeline().addLast(new RetrySenderHandler());
//                    //channel.pipeline().addLast(new ServerHandler());
//
////                    //触发失去心跳操作，断开连接
////                    channel.pipeline().addLast(new MyIdleHandlerHandler());
//                }
//            });
//            //设置参数,TCP参数包含了很多,这只是其中的一小部分
//            //设置服务器的连接缓冲池大小
//            bootStrap.option(ChannelOption.SO_BACKLOG, 2048);
//
//            //bootStrap.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000);
//
//            //socketChannel的设置,底层socket检查连接,可能会有超时关闭连接,清除一些死链接
//            bootStrap.childOption(ChannelOption.SO_KEEPALIVE, true);
//
//            //tcp的底层优化,关闭延迟发送的缓冲
//            bootStrap.childOption(ChannelOption.TCP_NODELAY, true);
//
//            //绑定端口
//            ChannelFuture future = bootStrap.bind(port).sync();
//
//            System.out.println("---  SleepStageTcpServer tcpserver started port:" + port);
//
//            //等待服务端关闭
//            future.channel().closeFuture().sync();
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        } finally {
//            boss.shutdownGracefully();
//            worker.shutdownGracefully();
//        }
//    }
//}
