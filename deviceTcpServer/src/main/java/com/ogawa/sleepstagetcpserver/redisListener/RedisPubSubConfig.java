package com.ogawa.sleepstagetcpserver.redisListener;

import com.ogawa.sleepstagetcpserver.config.McProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import javax.annotation.Resource;

/**
 * @author yaozhenyang
 * @fileName RedisPubSubConfig
 * @createTime 2024-01-26 16:22
 * @email yzy.tao@ogawatech.com.cn
 * @describe Redis订阅发布配置
 */
@Configuration
@Slf4j
public class RedisPubSubConfig {
    private final McProperties mcProperties;

    @Autowired
    public RedisPubSubConfig(McProperties mcProperties) {
        this.mcProperties = mcProperties;
    }


//    //监听话题，转发命令到设备
//    public static final String CHANNEL_ONE = "mc_device_cmd_test";
//
//    //主动踢掉设备
//    public static final String CHANNEL_OFFLINE_DEVICE  = "mc_device_offline_test";


    @Resource
    private RedisConnectionFactory factory;

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(SubChannelOne subChannelOne) {
        log.info("RedisPubSubConfig factory={}, subChannelOne={}", factory, subChannelOne);

        RedisMessageListenerContainer container = new RedisMessageListenerContainer();

        container.setConnectionFactory(factory);

        //container.addMessageListener(subChannelOne, ChannelTopic.of(CHANNEL_ONE));

        //container.addMessageListener(subChannelOne, ChannelTopic.of(CHANNEL_OFFLINE_DEVICE));

        //监听话题，转发命令到设备
        container.addMessageListener(subChannelOne, ChannelTopic.of(mcProperties.getRedisListener().getDeviceCmd()));

        //主动踢掉设备
        container.addMessageListener(subChannelOne, ChannelTopic.of(mcProperties.getRedisListener().getOfflineTopic()));


        container.addMessageListener(subChannelOne, ChannelTopic.of(mcProperties.getRedisListener().getChannelDeviceCtrl()));

        return container;
    }
}
