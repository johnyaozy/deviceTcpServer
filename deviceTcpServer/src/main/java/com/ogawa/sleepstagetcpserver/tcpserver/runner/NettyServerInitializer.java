//package com.ogawa.sleepstagetcpserver.tcpserver.runner;
//
//import com.ogawa.sleepstagetcpserver.config.McProperties;
//import com.ogawa.sleepstagetcpserver.tcpserver.Server;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.PostConstruct;
//import javax.annotation.PreDestroy;
//
///**
// * @author yaozhenyang
// * @fileName NettyServerInitializer
// * @createTime 2024-07-01 16:36
// * @email yzy.tao@ogawatech.com.cn
// * @describe netty的启动器，读取配置启动netty,maven test 卡住，因为这个启动的netty无法在测试结束后正常关闭
// */
//@Component
//public class NettyServerInitializer {
//    // tcp服务器启用
//    private final Server server;
//    // 配置
//    private final McProperties mcProperties;
//
//    // 构造函数注入NettyServer与所需的配置
//    public NettyServerInitializer(Server server, McProperties mcProperties) {
//        this.server = server;
//        this.mcProperties = mcProperties;
//    }
//
////    @PostConstruct
////    public void startNettyServer() {
////        server.startServer(mcProperties.getTcpserver().getPort()); // 启动
////    }
////
////    @PreDestroy
////    public void stopNettyServer() {
////        server.shutdown();
////    }
//}
