//package com.ogawa.sleepstagetcpserver.testtcpserver;
//
//import io.netty.bootstrap.Bootstrap;
//import io.netty.channel.Channel;
//import io.netty.channel.EventLoopGroup;
//import io.netty.channel.nio.NioEventLoopGroup;
//import io.netty.channel.socket.nio.NioSocketChannel;
//
//import java.io.BufferedReader;
//import java.io.InputStreamReader;
//import java.nio.ByteBuffer;
//
///**
// * @author yaozhenyang
// * @fileName SimpleChatClient
// * @createTime 2023-08-18 10:55
// * @email yzy.tao@ogawatech.com.cn
// * @describe
// */
//public class SimpleChatClient {
//    public static void main(String[] args) throws Exception{
//        new SimpleChatClient("localhost", 8666).run();
//    }
//    private final String host;
//    private final int port;
//    public SimpleChatClient(String host, int port){
//        this.host = host;
//        this.port = port;
//    }
//    public void run() throws Exception {
//        EventLoopGroup group = new NioEventLoopGroup();
//        try {
//            Bootstrap bootstrap = new Bootstrap()
//                    .group(group)
//                    .channel(NioSocketChannel.class)
//                    .handler(new SimpleChatClientInitializer());
//            //这里使用connect instead of bind
//            Channel channel = bootstrap.connect(host, port).sync().channel();
//            //从控制台读取数据
//            //BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
//            String msg = "7E020304020334B7DAD5398ED3CD5A66020000D17E";
//            //循环将读取的数据发送
//            while (true) {
//                //channel.writeAndFlush(hexString2Bytes(in.readLine()));
//                //channel.writeAndFlush(in.readLine() + "\r\n");
//                channel.writeAndFlush(ByteBuffer.wrap(hexString2Bytes(msg)));
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            group.shutdownGracefully();
//        }
//    }
//    public static byte[] hexString2Bytes(String src) {
//        int l = src.length() / 2;
//        byte[] ret = new byte[l];
//        for (int i = 0; i < l; i++) {
//            ret[i] = Integer.valueOf(src.substring(i * 2, i * 2 + 2), 16).byteValue();
//        }
//        return ret;
//    }
//}
