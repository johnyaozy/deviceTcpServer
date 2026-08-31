package com.ogawa.sleepstagetcpserver.webconfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
/**
 * @author yaozhenyang
 * @fileName WebConfigBean
 * @createTime 2023-04-23 10:46
 * @email yzy.tao@ogawatech.com.cn
 * @describe 因为在 Spring Boot 1.3版本中，会默认提供一个RestTemplate的实例Bean，而在 Spring Boot 1.4以及以后的版本中，
 * 这个默认的bean不再提供了，需要在Application启动时，手动创建一个RestTemplate的配置。
 */
@Configuration
public class WebConfigBean {
    @Bean
    RestTemplate restTemplate(){
        return new RestTemplate();
    }
}
