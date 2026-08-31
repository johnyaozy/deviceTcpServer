package com.ogawa.sleepstagetcpserver.redisListener;

import com.ogawa.sleepstagetcpserver.config.McProperties;
import com.ogawa.sleepstagetcpserver.tcpserver.ChannelMap;
import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author yaozhenyang
 * @fileName SubChannelOne
 * @createTime 2024-01-26 16:16
 * @email yzy.tao@ogawatech.com.cn
 * @describe 监听redis主题，用来接收消息
 */
@Component // 生成一个Bean
@Slf4j
public class SubChannelOne implements MessageListener {
//    private final RetrySender retrySender = new RetrySender();
//    private final RetrySender2 retrySender2 = new RetrySender2();

    @Resource
    McProperties mcProperties;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        //log.info(" message {}, message.getChannel()={}, message.getBody()={}", message, message.getChannel(), message.getBody());
        String chl = new String(message.getChannel());
        String msg = new String(message.getBody());
//        String pStr = "NULL";
//        if (pattern != null) {
//            log.info("pattern.length={}", pattern.length);
//            pStr = new String(pattern);
//        }
        //log.info("SubChannelOne chl={}, msg={}, pStr={}", chl, msg, pStr);

        if (chl.equals(mcProperties.getRedisListener().getDeviceCmd())) {
            log.info("床架-SubChannelOne chl={}, msg={}", chl, msg);
            sendCmdToDevice(msg);
        }

        if (chl.equals(mcProperties.getRedisListener().getOfflineTopic())) {
            log.info("离线-SubChannelOne chl={}, msg={}", chl, msg);
            offlineDevice(msg);
        }

        if (chl.equals(mcProperties.getRedisListener().getChannelDeviceCtrl())) {
            log.info("气囊床垫-SubChannelOne chl={}, msg={}", chl, msg);
            sendCmdToDeviceType14(msg);
        }
    }


    /**
     * 根据消息中的sn发送命令给设备
     */
    public void sendCmdToDevice(String mes) {
        mes = mes.replace("\"", "");
        String[] result = mes.split("-");
        if (result.length > 1) {
            String sn = mes.split("-")[0];
            String cmd = mes.split("-")[1];
            Channel channel = ChannelMap.getChannelById(sn);
            if (channel != null) {
                cmd = doFormatCmd(cmd);
                if (cmd != null) {
                    log.info("sn: {} -sendCmdToDevice- cmd {}", sn, cmd);
                    // 带重发的消息，无法取消重发
                    //retrySender.sendMessageWithRetry(channel, CheckSum8Util.hexString2Bytes(cmd), mes);
                    // 带重发的消息，通过客户端响应实现取消重发
                    //retrySender2.sendMessageWithRetry(channel, CheckSum8Util.hexString2Bytes(cmd), mes, sn);
                    ByteBuf buf = Unpooled.buffer();//netty需要用ByteBuf传输
                    buf.writeBytes(CheckSum8Util.hexString2Bytes(cmd));//对接需要16进制转byte，写人ByteBuf
                    channel.writeAndFlush(buf);
                } else {
                    log.info(" -sendCmdToDevice-error cmd {}", mes);
                }
            } else {
                log.info("SubChannelOne-设备不在线-msg={}", mes);
            }
        }
//        if (GsonUtil.validate(mes)) {
//            cmdMes cm = GsonUtil.fromJson(mes, cmdMes.class);
//            if (cm != null && cm.getSn() != null) {
//                String sn = cm.getSn();
//                String cmd = cm.getCmd();
//                cmd = doFormatCmd(cmd);
//                Channel channel = ChannelMap.getChannelById(sn);
//                if (channel != null && cmd != null) {
//                    log.info("sn: {} -sendCmdToDevice- cmd {}", sn, cmd);
//                    ByteBuf buf = Unpooled.buffer();//netty需要用ByteBuf传输
//                    buf.writeBytes(CheckSum8Util.hexString2Bytes(cmd));//对接需要16进制转byte，写人ByteBuf
//                    channel.writeAndFlush(buf);
//                }
//            }
//        }
    }


    public String doFormatCmd(String cmd) {
        String checkSum = CheckSum8Util.getCheckSum(cmd);
        return "7E" + CheckSum8Util.doReplace(cmd + checkSum) + "7E";
    }

    //主动下线这设备
    public void offlineDevice(String mes) {
        mes = mes.replace("\"", "");
        String[] result = mes.split("-");
        if (result.length > 1) {
            String mac = mes.split("-")[0];
            if (ChannelMap.getChannelMap().containsKey(mac)) {
                ChannelMap.getChannelMap().remove(mac);
                log.info(" ---  active offline device --- ：[{}], {}", mac, ChannelMap.getChannelSize());
            }
        }
    }

    /**
     * 根据消息中的sn发送命令给设备
     */
    public void sendCmdToDeviceType14(String mes) {
        mes = mes.replace("\"", "");
        String[] result = mes.split("-");
        if (result.length > 1) {
            String sn = mes.split("-")[0];
            String cmd = mes.split("-")[1];
            String mac = sn.substring(0, sn.length() - 2);
            String target = sn.substring(sn.length() - 2);
            Channel channel = ChannelMap.getChannelById(mac);
            if (channel != null) {
                if (cmd != null) {
                    String newCmd = getCmdIfChange(cmd, target);
                    ByteBuf buf = Unpooled.buffer();//netty需要用ByteBuf传输
                    byte[] message = CheckSum8Util.hexString2Bytes(newCmd);
                    buf.writeBytes(message);//对接需要16进制转byte，写人ByteBuf
                    channel.writeAndFlush(buf);
                    log.info("sn: {} -sendCmdToDeviceType14- cmd {}", sn, cmd);
                    log.info("sn: {} -sendCmdToDeviceType14- new_cmd {}", sn, newCmd);
                    // 带重发的消息，无法取消重发
                    // retrySender.sendMessageWithRetry(channel, CheckSum8Util.hexString2Bytes(cmd), mes);
                    // 带重发的消息，通过客户端响应实现取消重发
                    // retrySender2.sendMessageWithRetry(channel, CheckSum8Util.hexString2Bytes(cmd), mes, sn);
                } else {
                    log.info(" -sendCmdToDeviceType14-error cmd {}", mes);
                }
            } else {
                log.info("sendCmdToDeviceType14-设备不在线-msg={}", mes);
            }
        }
    }

    //判断是左侧03还是右侧04
    public String getCmdIfChange(String cmd, String target) {

        if (target.equals(cmd.substring(2, 4))) {
            return cmd;
        } else {
            String cmdCode = cmd.substring(10, 12);
            String newCmd;
            String middleCmd = cmd.substring(4, cmd.length() - 4);
            if ("F6".equals(cmdCode)) {
                //F6升级命令,url后至少需要填充一个00
                newCmd = "01" + middleCmd + "00";
            } else {
                newCmd = target + middleCmd;
            }
            log.info("sendCmdToDeviceType14-newCmd={}", newCmd);
            return "7E" + CheckSum8Util.doReplace(newCmd + CheckSum8Util.getCheckSum(newCmd)) + "7E";
        }
    }
}
