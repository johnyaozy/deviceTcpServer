//package com.ogawa.sleepstagetcpserver.tcpserver.runner;
//
//import com.ogawa.sleepstagetcpserver.config.McProperties;
//import com.ogawa.sleepstagetcpserver.tcpserver.Server;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
///**
// * @author yaozhenyang
// * @fileName NettyServerRunner
// * @createTime 2024-06-29 17:21
// * @email yzy.tao@ogawatech.com.cn
// * @describe  netty的启动器，读取配置启动netty,maven test 卡住，因为这个启动的netty无法在测试结束后正常关闭
// */
//@Component
//public class NettyServerRunner implements CommandLineRunner {
//    //tcp服务器启用
//    private final Server server;
//    //配置
//    private final McProperties mcProperties;
//
//    @Autowired
//    public NettyServerRunner(Server server, McProperties mcProperties) {
//        this.server = server;
//        this.mcProperties = mcProperties;
//    }
//
//    @Override
//    public void run(String... args) throws Exception {
//        server.startServer(mcProperties.getTcpserver().getPort());
//    }
//}
