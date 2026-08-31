package com.ogawa.sleepstagetcpserver.tcpserver;

import com.ogawa.sleepstagetcpserver.config.McProperties;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.ipfilter.IpFilterRule;
import io.netty.handler.ipfilter.IpFilterRuleType;
import io.netty.handler.ipfilter.RuleBasedIpFilter;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.net.InetSocketAddress;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @author yaozhenyang
 * @fileName Server
 * @createTime 2022-06-23 9:52
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@Slf4j
@Component
public class Server {
    //获取配置
    private final McProperties mcProperties;

    public Server(McProperties mcProperties) {
        this.mcProperties = mcProperties;
    }


    //    /* 记录所有客户端连接, key=用户id, value=ChannelHandlerContext */
//    public static ConcurrentHashMap<String, ChannelHandlerContext> userIdMap = new ConcurrentHashMap();
//
//    /* 记录所有客户端连接, key=客户端地址和端口, value=ChannelHandlerContext */
//    public static ConcurrentHashMap<String, ChannelHandlerContext> remoteAddressMap = new ConcurrentHashMap();
//    private final EventLoopGroup boss = new NioEventLoopGroup();
//    private final EventLoopGroup worker = new NioEventLoopGroup();
    //private ChannelFuture bindFuture;

    public void startServer() {
        int port = mcProperties.getTcpserver().getPort();

        ServerBootstrap bootStrap = new ServerBootstrap();
        //worker和boss
        EventLoopGroup boss = new NioEventLoopGroup();
        EventLoopGroup worker = new NioEventLoopGroup();


//        final IpSubnetFilterRule ipSubnetFilterRule
//                = new IpSubnetFilterRule("127.0.0.1", 8, IpFilterRuleType.REJECT);
//        final RuleBasedIpFilter ruleBasedIpFilter = new RuleBasedIpFilter(ipSubnetFilterRule);

        IpFilterRule rejectFromRedis = new IpFilterRule() {
            @Override
            public boolean matches(InetSocketAddress remoteAddress) {
                String ip = remoteAddress.getAddress().getHostAddress();
                boolean isMatch = false;
                //验证ip是否在黑名单中
                //isMatch = Boolean.TRUE.equals(RedisUtil.redis.opsForSet().isMember("blacklist:ip", ip));
                System.out.printf("%nisMatch: %s; ip: %s; %tc%n", isMatch, ip, new Date());
                return isMatch;
            }

            @Override
            public IpFilterRuleType ruleType() {
                return IpFilterRuleType.REJECT;
            }
        };

        //RuleBasedIpFilter filter = new RuleBasedIpFilter(rejectFromRedis);
        RuleBasedIpFilter filter = new RuleBasedIpFilter();

        try {
            bootStrap.group(boss, worker);
            //创建socket工厂
            bootStrap.channel(NioServerSocketChannel.class);
            //设置管道工厂
            bootStrap.childHandler(new ChannelInitializer<Channel>() {
                @Override
                protected void initChannel(Channel channel) throws Exception {
                    // 1.定义分隔符
                    //ByteBuf delimiter = Unpooled.copiedBuffer("7E".getBytes());
                    // 2.添加分隔符解码器 单条消息最大长度1024，
                    // 当到达长度后仍然没有查找到分隔符，就抛TooLongFrameException
                    // 第二个参数是分隔符缓冲对象
                    //channel.pipeline().addLast(new DelimiterBasedFrameDecoder(1024, delimiter));


                    //解码器,指定解码器，因为接收的数据是ascii码，解码器无法完美解码，会乱码，故不使用
                    //channel.pipeline().addLast(new StringDecoder());
                    //channel.pipeline().addLast(new StringEncoder());//编码器

                    //channel.pipeline().addLast("ipFilter", ruleBasedIpFilter);

                    //channel.pipeline().addLast("ipFilter", filter);

                    //channel.pipeline().addLast(new IdleStateHandler(5, 5, 10, TimeUnit.SECONDS));


                    channel.pipeline().addLast(new MessageDecoderHandler());
                    //channel.pipeline().addLast(new DecoderHandler());
                    //channel.pipeline().addLast(new DelimiterBasedFrameDecoder(256, (new byte[]{0x7E}));

                    //channel.pipeline().addLast(new ServerHandler());

                    //身份验证，针对mac
                    channel.pipeline().addLast(new ChannelAuthHandler());

                    //心跳检测，秒读空闲 秒写空闲 秒读写空闲
                    channel.pipeline().addLast(new IdleStateHandler(12, 12, 12, TimeUnit.SECONDS));

                    channel.pipeline().addLast(new SleepStageHandler());
                    channel.pipeline().addLast(new RetrySenderHandler());
                    //channel.pipeline().addLast(new ServerHandler());

//                    //触发失去心跳操作，断开连接
//                    channel.pipeline().addLast(new MyIdleHandlerHandler());
                }
            });
            //设置参数,TCP参数包含了很多,这只是其中的一小部分
            //设置服务器的连接缓冲池大小
            bootStrap.option(ChannelOption.SO_BACKLOG, 2048);

            //bootStrap.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000);

            //socketChannel的设置,底层socket检查连接,可能会有超时关闭连接,清除一些死链接
            bootStrap.childOption(ChannelOption.SO_KEEPALIVE, true);

            //tcp的底层优化,关闭延迟发送的缓冲
            bootStrap.childOption(ChannelOption.TCP_NODELAY, true);

            //绑定端口
            ChannelFuture future = bootStrap.bind(port).sync();

            //System.out.println("---  SleepStageTcpServer tcpserver started Success port:" + port + "  ---");
            log.info(" ---  SleepStageTcpServer tcpserver started Success port:{} ---", port);

            //等待服务端关闭
            future.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            boss.shutdownGracefully();
            worker.shutdownGracefully();
        }
    }

//    public void shutdown() {
////        if (bindFuture != null) {
////            // 如果保存了bindFuture的引用，可以在这里调用它的channel().closeFuture().sync()来等待关闭完成
////            // 但在这个例子中，我们直接关闭EventLoopGroup
////        }
//        // 关闭所有的EventLoop以终止所有的线程
//        worker.shutdownGracefully();
//        boss.shutdownGracefully();
//    }

//    public static void main(String[] args) {
//        ServerBootstrap bootStrap = new ServerBootstrap();
//        //worker和boss
//        EventLoopGroup boss = new NioEventLoopGroup();
//        EventLoopGroup worker = new NioEventLoopGroup();
//
//        try {
//            bootStrap.group(boss, worker);
//            //创建socket工厂
//            bootStrap.channel(NioServerSocketChannel.class);
//            //设置管道工厂
//            bootStrap.childHandler(new ChannelInitializer<Channel>() {
//                @Override
//                protected void initChannel(Channel channel) throws Exception {
//                    channel.pipeline().addLast(new StringDecoder());
//                    channel.pipeline().addLast(new StringEncoder());
//                    channel.pipeline().addLast(new ServerHandler());
//                }
//            });
//            //设置参数,TCP参数包含了很多,这只是其中的一小部分
//            bootStrap.option(ChannelOption.SO_BACKLOG, 2048);//设置服务器的连接缓冲池大小
//            bootStrap.childOption(ChannelOption.SO_KEEPALIVE, true);//socketChannel的设置,底层socket检查连接,可能会有超时关闭连接,清除一些死链接
//            bootStrap.childOption(ChannelOption.TCP_NODELAY, true);//tcp的底层优化,关闭延迟发送的缓冲
//
//            //绑定端口
//            ChannelFuture future = bootStrap.bind(8666);
//            //等待服务端关闭
//            future.channel().closeFuture().sync();
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        } finally {
//            boss.shutdownGracefully();
//            worker.shutdownGracefully();
//        }
//    }
}
