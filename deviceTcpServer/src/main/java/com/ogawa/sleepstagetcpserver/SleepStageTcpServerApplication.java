package com.ogawa.sleepstagetcpserver;

import com.ogawa.sleepstagetcpserver.tcpserver.ChannelMap;
import com.ogawa.sleepstagetcpserver.tcpserver.Server;
import com.ogawa.sleepstagetcpserver.util.GsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;


@Slf4j
@RestController
@MapperScan(basePackages = {"com.ogawa.sleepstagetcpserver.dao"})
@SpringBootApplication
public class SleepStageTcpServerApplication {
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(SleepStageTcpServerApplication.class, args);
        log.info(" ---  SleepStageTcpServerApplication server started --- :{}", GsonUtil.toJson(new Date()));
        Server nettyServer = context.getBean(Server.class);
        nettyServer.startServer();

        //在Application类中，通过SpringApplication.run()启动Spring Boot应用。然后，我们从Spring容器中获取NettyServer Bean，并调用其start方法来启动Netty服务器。

//        SpringApplication.run(SleepStageTcpServerApplication.class, args);
//        log.info(" ---  SleepStageTcpServerApplication server started --- :{}", GsonUtil.toJson(new Date()));
//        new Server().startServer(8666);
    }

    @RequestMapping("/")
    String index() {
        return " ---  SleepStageTcpServerApplication server  ---" + new Date();
    }

    @RequestMapping("/onlineDevice")
    Object onlineDevice() {
        Map<String, Object> result = new HashMap<>();
        result.put("size", ChannelMap.getChannelMap().size());
        result.put("onlineDeviceList", "");
        if (ChannelMap.getChannelMap().size() > 0) {
            List<String> onlineDeviceList = new ArrayList<>(ChannelMap.getChannelMap().keySet());
            result.put("onlineDeviceList", onlineDeviceList);
        }
        log.info(" ---  onlineDeviceList --- :{}", result);
        return result;
    }

}
