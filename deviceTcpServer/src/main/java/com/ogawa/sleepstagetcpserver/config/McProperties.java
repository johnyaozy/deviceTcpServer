package com.ogawa.sleepstagetcpserver.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
/**
 * @author yaozhenyang
 * @fileName McProperties
 * @createTime 2024-06-29 15:39
 * @email yzy.tao@ogawatech.com.cn
 * @describe 自定义的配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "mianchong")
public class McProperties {
    private TcpserverProperties tcpserver;
    private RedisListenerProperties redisListener;

    @Data
    public static class TcpserverProperties {
        private String host;
        private int port;
    }

    @Data
    public static class RedisListenerProperties {
        private String listenTopic;
        private String offlineTopic;
        private String deviceCmd;
        private String channelEnv;
        private String redisEnv;
        private String redisHRB;
        private String deviceType14ToApp;
        private String channelDeviceCtrl;
        private String mcdevicestate;
    }
}
