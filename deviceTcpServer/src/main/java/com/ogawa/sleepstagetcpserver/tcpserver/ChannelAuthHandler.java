package com.ogawa.sleepstagetcpserver.tcpserver;

import com.ogawa.sleepstagetcpserver.config.McProperties;
import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

/**
 * @author yaozhenyang
 * @fileName ChannelAuthHandler
 * @createTime 2024-01-29 10:38
 * @email yzy.tao@ogawatech.com.cn
 * @describe 在第一次连接时进行鉴权, 鉴权成功建立连接，不成功断开连接。
 * 鉴权通过后，我们将连接可以保存起来，之后在对应连接channel的pipeline中移除掉鉴权的handler，这样就不是每一次消息过来都走到这个handler中，也优化性能。
 */
@Slf4j
public class ChannelAuthHandler extends ChannelInboundHandlerAdapter {
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        ByteBuf buf = (ByteBuf) msg;
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        String receiveStr = receiveHexToString(bytes);
        //身份验证代码
        if (receiveStr != null) {
            if (receiveStr.length() > 23) {
                //如果校验码、源地址、目标地址、命令类型以及用户数据字段中出现 0x7E，则用 0x5E 和 0x7D 表示，如果出现 0x5E，则用 0x5E 和 0x5D 表示。
                String replaceReceiveStr = receiveStr.replaceAll("5E7D", "7E").replaceAll("5E5D", "5E");
                String mac = replaceReceiveStr.substring(12, 24);
                //命令码
                String commandCode = replaceReceiveStr.substring(10, 12);
                log.info("commandCode:[{}]", commandCode);
                if (("23").equals(commandCode)) {
                    //响应时间同步请求，返回设备当地的时间的时间戳
                    //目标地址，消息的目标方，接收方
                    String targetAddress = replaceReceiveStr.substring(2, 4);
                    //源地址，消息来源方，发起方
                    String sourceAddress = replaceReceiveStr.substring(4, 6);
                    //产品型号
                    String deviceType = replaceReceiveStr.substring(6, 10);
                    String localCode = ChannelAuthHandler.DealData.dealData.getDeviceLocalCode(mac);
                    //获取通讯板版本号
                    if (replaceReceiveStr.length() > 123) {
                        try {
                            String theVersionOfTX = CheckSum8Util.hexStringToAscii(replaceReceiveStr.substring(24, 120).replace("00", ""));
                            if (theVersionOfTX != null) {
                                log.info("-theChannelMac-{} 通讯板版本号:{}  通讯版本上报mes：{}", mac, theVersionOfTX, replaceReceiveStr);
                                String version = theVersionOfTX.substring(theVersionOfTX.indexOf("-V") + 2, theVersionOfTX.indexOf("_"));
                                ChannelAuthHandler.DealData.dealData.updateVersionOfTX(mac, theVersionOfTX, version);
                            }
                        } catch (StringIndexOutOfBoundsException e) {
                            // 处理异常，例如记录错误或进行其他恢复操作
                            log.warn("-theChannelMac-{} 无法获取通讯板版本号: 通讯版本上报mes：{}", mac, replaceReceiveStr);
                        }
                    }
                    //响应消息
                    String timeSyncCmd = CheckSum8Util.getTimeSyncReply(sourceAddress, targetAddress, deviceType, localCode);
                    ByteBuf bufToDevice = Unpooled.buffer();
                    bufToDevice.writeBytes(CheckSum8Util.hexString2Bytes(timeSyncCmd));
                    log.info("-theChannelMac-{} 响应时间同步 cmd:{}", mac, timeSyncCmd);
                    ctx.channel().writeAndFlush(bufToDevice);

                    //接收到时间同步请求后，解析携带的通讯板版本号，并发送命令查询算法板的版本号，然后更新设备表中的版本号：通讯板版本号|算法板版本号
                    getVersionOfSUANFA(ctx, deviceType, mac);

                    //时间同步后，不单独更新通信板版本号，直接发F1查询，更新通信板算法板的版本号
                    sendCmdF1(ctx);

                    if (ChannelAuthHandler.DealData.dealData.deviceLogin(mac)) {
                        //完成时间同步视为注册成功
                        log.info(" ---  receive msg --- :mac-[{}],{},[{}]", mac, "无感模块-登录时间同步包", replaceReceiveStr);
                        addChToMap(ctx, mac);
                        ctx.pipeline().remove(this);
                    }
                }
                //心跳包的命令码是03（床垫），10（床架）
                if ("03".equals(commandCode) || "10".equals(commandCode)) {
                    //完成心跳上报也视为注册成功
                    if (ChannelAuthHandler.DealData.dealData.deviceLogin(mac)) {
                        log.info(" ---  receive msg --- :mac-[{}],{},[{}]", mac, "无感模块-登录心跳包", replaceReceiveStr);
                        sendCmdF1(ctx);
                        addChToMap(ctx, mac);
                        ctx.pipeline().remove(this);
                    } else {
                        log.info(" ---  receive msg --- :mac-[{}],{},[{}]", mac, "未录入模块-心跳包", replaceReceiveStr);
                    }
                } else {
                    log.info(" ---  receive msg --- :mac-[{}],{},[{}],commandCode[{}]", mac, "非03-10-包", replaceReceiveStr, commandCode);
                }
            } else {
                log.info(" ---  receive msg --- :登录失败,ip:[{}]", ctx.channel().remoteAddress().toString());
                ctx.close();
            }
        } else {
            log.info(" ---  receive msg --- :登录失败,ip:[{}]", ctx.channel().remoteAddress().toString());
            ctx.close();
        }
    }

    //下发一条F1查询设备当前的固件版本
    public void sendCmdF1(ChannelHandlerContext ctx) {
        String cmd = "7E03020201F1" + CheckSum8Util.getCheckSum("03020201F1") + "7E";
        ByteBuf bufToDevice = Unpooled.buffer();
        bufToDevice.writeBytes(CheckSum8Util.hexString2Bytes(cmd));
        ctx.channel().writeAndFlush(bufToDevice);
    }

    //设备注册
    private void addChToMap(ChannelHandlerContext ctx, String mac) {
        log.info(" ---  receive msg --- :mac-[{}],{},[{}]", mac, "无感模块-登录成功", ctx.channel().remoteAddress().toString());
        if (mac != null && !mac.isEmpty() && !ChannelMap.containsKey(mac)) {
            String sn = ChannelAuthHandler.DealData.dealData.getSnByMacFromDB(mac);
            ChannelMap.put(sn, ctx.channel());


            ChannelMap.put(mac, ctx.channel());
            //设置设备状态为在线
            ChannelAuthHandler.DealData.dealData.setByKV(mac + ChannelAuthHandler.DealData.dealData.mcProperties.getRedisListener().getMcdevicestate(), "1");

            //发送消息到话题，触发查询在线，返回给websocket的app端，设备的状态
            ChannelAuthHandler.DealData.dealData.publishDeviceType14ToAppToTopic(sn, "7E02040403707B0C0501070001043C0000D5277E");

            log.info(" ---  receive msg addChToMap --- mac:[{}], [{}], [{}]", mac, ChannelMap.getChannelSize(), ctx.channel().id().asLongText());
        }
    }


    @Component
    public static class DealData {
        private final McProperties mcProperties;

        @Autowired
        public DealData(McProperties mcProperties) {
            this.mcProperties = mcProperties;
        }

        private static ChannelAuthHandler.DealData dealData;

        @PostConstruct
        public void init() {
            dealData = this;
        }

        @Resource
        com.ogawa.sleepstagetcpserver.dao.testMapper testMapper;

        @Resource
        private RedisTemplate<String, Object> redisTemplate;

        //判断设备mac是否存在，存在即登录成功
        public Boolean deviceLogin(String mac) {
            Boolean login = testMapper.isLegalDeviceByMac(mac);
            log.info("mac:{},login:{}", mac, login);
            return login;
        }

        //根据设备mac，查询设备所在的国家地区代码
        public String getDeviceLocalCode(String mac) {
            return testMapper.getLocalCodeByMac(mac);
        }

        public void updateVersionOfTX(String mac, String theVersionOfTX, String version) {
            testMapper.updateVersionOfTX(mac, theVersionOfTX, version);
        }

        public void setByKV(String key, String value) {
            redisTemplate.opsForValue().set(key, value);
        }

        public String getSnByMacFromDB(String mac) {
            return testMapper.getSnByMacFromDB(mac);
        }

        public void publishDeviceType14ToAppToTopic(String sn, String mes) {
            //发布到redis话题
            redisTemplate.convertAndSend(mcProperties.getRedisListener().getDeviceType14ToApp(), sn + "-" + mes);
            redisTemplate.opsForValue().set("deviceType14_deviceInfo_" + sn, mes);
        }
    }

    public static String receiveHexToString(byte[] by) {
        try {
            String str = bytes2Str(by);
            if (str != null) {
                str = str.toUpperCase();
            }
            return str;
        } catch (Exception ex) {
            ex.printStackTrace();
            //System.out.println("接收字节数据并转为16进制字符串异常");
        }
        return null;
    }

    public static String bytes2Str(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder();
        if (src == null || src.length <= 0) {
            return null;
        }
        for (byte b : src) {
            int v = b & 0xFF;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }

    //查询算法板版本号
    private void getVersionOfSUANFA(ChannelHandlerContext ctx, String deviceType, String mac) {
        String CommandOfSUANFA = CheckSum8Util.getCommandOfSUANFA(deviceType);
        ByteBuf bufToDevice = Unpooled.buffer();
        bufToDevice.writeBytes(CheckSum8Util.hexString2Bytes(CommandOfSUANFA));
        log.info("-theChannelMac-{} 查询算法板版本号命令 cmd:{}", mac, CommandOfSUANFA);
        ctx.channel().writeAndFlush(bufToDevice);
    }


}
