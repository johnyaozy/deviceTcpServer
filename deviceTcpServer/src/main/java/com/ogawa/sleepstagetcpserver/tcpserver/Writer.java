package com.ogawa.sleepstagetcpserver.tcpserver;

//import com.ogawa.health.tcpserver.netty.SessionUtil;
//import com.ogawa.health.tcpserver.protocol.Escape;
//import com.ogawa.health.tcpserver.util.LogUtil;
import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class Writer {
    private final Charset charset = StandardCharsets.UTF_8;

    /**
     * 往设备socket发送数据
     *
     * @param channel 频道
     * @param b 消息
     */
    public void writeToDevice(Channel channel, byte[] b) {
        channel.writeAndFlush(b);
//        String address = SessionUtil.getAddress(channel);
//        log.info("对{}发出{}", address, Escape.addSpace(Escape.bytesToHexString(b)));
    }

    /**
     * 往app发送数据
     *
     * @param channel 频道
     * @param sn 设备号
     * @param result 结果
     */
    public void writeToApp(Channel channel, String sn, String result) {
        String msg = sn + ":response:" + result;
        msg += "\r\n";
        channel.writeAndFlush(msg.getBytes(charset));
        //String address = SessionUtil.getAddress(channel);
        //log.info("向客户端{}回应{}", address, msg);
    }
}
