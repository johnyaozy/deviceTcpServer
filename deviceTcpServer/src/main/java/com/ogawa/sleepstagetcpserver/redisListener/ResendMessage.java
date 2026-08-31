package com.ogawa.sleepstagetcpserver.redisListener;

import io.netty.channel.Channel;
import lombok.Data;

import java.io.Serializable;

/**
 * @author yaozhenyang
 * @fileName ResendMessage
 * @createTime 2024-06-04 10:32
 * @email yzy.tao@ogawatech.com.cn
 * @describe 需要重发消息的实体类
 */
@Data
public class ResendMessage implements Serializable {

    private static final long serialVersionUID = 610633890747696854L;

    /**
     * 通讯通道
     */
    private Channel channel;

    /**
     * 终端设备 sn
     */
    private String sn;

    /**
     * 消息 ID：mes
     */
    private String mesId;

    /**
     * 需要重发的消息
     */
    private byte[] message;

    /**
     * 已重发的次数
     */
    private Integer retry = 0;

    public ResendMessage(Channel channel, String sn, byte[] message,String mesId) {
        this.channel = channel;
        this.sn = sn;
        this.message = message;
        this.mesId = mesId;
    }
}
