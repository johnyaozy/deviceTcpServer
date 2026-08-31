package com.ogawa.sleepstagetcpserver.testtcpserver.test20240601;

import com.ogawa.sleepstagetcpserver.tcpserver.MessageDecoderHandler;
import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.util.CharsetUtil;

import java.util.concurrent.TimeUnit;

/**
 * @author yaozhenyang
 * @fileName NettyClientExample2
 * @createTime 2024-06-03 17:10
 * @email yzy.tao@ogawatech.com.cn
 * @describe 模拟无感设备连接服务器
 */
public class NettyClientExample {
    public static void main(String[] args) throws InterruptedException {
        // 创建EventLoopGroup，用于处理I/O操作
        EventLoopGroup group = new NioEventLoopGroup();

        try {
            // 创建Bootstrap对象，设置相关参数
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(group)
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline pipeline = ch.pipeline();
                            // 添加字符串解码器
                            pipeline.addLast(new MessageDecoderHandler());
                            // 添加字符串编码器
                            pipeline.addLast(new StringEncoder(CharsetUtil.UTF_8));
                            // 添加自定义的客户端处理器
                            pipeline.addLast(new ClientHandler());
                        }
                    });

            // 连接到服务器
            ChannelFuture connectFuture = bootstrap.connect("127.0.0.1", 8667).sync();
            //ChannelFuture connectFuture = bootstrap.connect("8.210.10.29", 8667).sync();
            Channel channel = connectFuture.channel();

            // 客户端输入消息
            //Scanner scanner = new Scanner(System.in);
//            while (scanner.hasNextLine()) {
//                String line = scanner.nextLine();
//                ByteBuf byteBuf = channel.alloc().buffer();
//                byteBuf.writeBytes(line.getBytes(CharsetUtil.UTF_8));
//                channel.writeAndFlush(byteBuf);
//            }


            //String msg = "7E020303011034B7DA29D6D2AF7E";
            String msg = "7E020304020324EC4A8766D28B568366010000F27E";

            int num = 0;
            while (num < 100) {
                // 这里可以添加逻辑以根据需要停止循环
                sentMesA(msg, channel);
                System.out.println("发送心跳包");
                //Thread.sleep(2000); // 参数是毫秒，所以1000毫秒等于1秒
                TimeUnit.SECONDS.sleep(2);
                num++;
                if (num % 4 == 0) {
                    String msg2 = "02 01 04 02 60 74 f0 fe 41 60 b8 7a 42 e0";
                    sentMesB(msg2, channel);
                    System.out.println("发送60包,env");
                }
//                if (num % 5 == 0) {
//                    String msg2 = "0201040250c164836667";
//                    sentMesB(msg2, channel);
//                    System.out.println("发送50包,snore");
//                }
            }


//            ByteBuf buf = Unpooled.buffer();
//            byte[] message = CheckSum8Util.hexString2Bytes(msg);
//            buf.writeBytes(message);//对接需要16进制转byte，写人ByteBuf
//            channel.writeAndFlush(buf);
//            System.out.println("发送");
            // 等待连接关闭
            channel.closeFuture().sync();
        } finally {
            // 优雅地关闭EventLoopGroup
            group.shutdownGracefully();
        }
    }

    static class ClientHandler extends SimpleChannelInboundHandler<ByteBuf> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
//            if(msg!=null){
//                CheckSum8Util.bytes2Str(msg);
//            }
            // 将接收到的ByteBuf转换为字符串并打印
            System.out.println("Server responded: ");


            String ms = "7E0302030111FFFFFFFF050005000507022E7E";
            ByteBuf buf = Unpooled.buffer();
            byte[] message = CheckSum8Util.hexString2Bytes(ms);
            buf.writeBytes(message);//对接需要16进制转byte，写人ByteBuf
            ctx.channel().writeAndFlush(buf);
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            // 打印异常并关闭连接
            cause.printStackTrace();
            ctx.close();
        }
    }

    static void sentMesA(String msg, Channel channel) {
        ByteBuf buf = Unpooled.buffer();
        byte[] message = CheckSum8Util.hexString2Bytes(msg);
        buf.writeBytes(message);//对接需要16进制转byte，写人ByteBuf
        channel.writeAndFlush(buf);
    }

    static void sentMesB(String msg, Channel channel) {
        ByteBuf buf = Unpooled.buffer();
        byte[] message = CheckSum8Util.hexString2Bytes(CheckSum8Util.getPackageMes(msg));
        buf.writeBytes(message);//对接需要16进制转byte，写人ByteBuf
        channel.writeAndFlush(buf);
    }
}
