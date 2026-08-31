package com.ogawa.sleepstagetcpserver.tcpserver;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.ogawa.sleepstagetcpserver.config.McProperties;
import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
import com.ogawa.sleepstagetcpserver.util.GsonUtil;
import com.ogawa.sleepstagetcpserver.websocketserver.WebSocketServer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleStateEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @author yaozhenyang
 * @fileName SleepHandler
 * @createTime 2023-06-01 18:26
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@ChannelHandler.Sharable
public class SleepStageHandler extends ChannelInboundHandlerAdapter {
    private static final Logger logger = LoggerFactory.getLogger(SleepStageHandler.class);
    private static final Map<String, Integer> deviceStateMap = new ConcurrentHashMap<>();

    //private final Set<Channel> connectedChannels = ConcurrentHashMap.newKeySet();

    // group 就是充当业务线程池，可以将任务提交到该线程池
    // 创建了 16 个线程
    //static final EventExecutorGroup group = new DefaultEventExecutorGroup(16);


//    class SendOtaMessage {
//        public String id;
//        public int times;
//        // 每次要发送的数据
//        public Object data;
//        public long sendMesTimeMillis;
//    }

    // 这里面缓存已发送的ota消息
    //private Map<String, SendOtaMessage> otaMesMap = new HashMap<>();
    //private static volatile ConcurrentHashMap<String, SendOtaMessage> otaMesMap = null;

    //channelActive方法在一个pipeline建立的时候只会调用一次
//    @Override
//    public void channelActive(ChannelHandlerContext ctx) throws Exception {
//        logger.info("channelActive：[{}]", ctx.channel().id().asLongText());
//        Map<String, SendOtaMessage> newMap = new HashMap<>();
//        // 每隔三秒重发一次消息,启动一个定时任务
//        ctx.executor().scheduleAtFixedRate(() -> {
//            if (otaMesMap.size() > 0) {
//                otaMesMap.forEach((k, v) -> {
//                    if (System.currentTimeMillis() - v.sendMesTimeMillis > 3000) {
//                        logger.info("-theChannelMac-{}-F3 消息重发;", getKeyByCtx(ctx));
//                        ctx.writeAndFlush(v.data);
//                        v.times = v.times + 1;
//                        if (v.times < 3) {
//                            // 保留未发送三次的。
//                            newMap.put(v.id, v);
//                        } else {
//                            SleepStageHandler.DealData.dealData.setMapByKV("stm32f411ccu6_heartrate_8MHz_R.bin" + "-deviceOtaStatus", getKeyByCtx(ctx), "4");
//                        }
//                    }
//                });
//            }
//            otaMesMap = newMap;
//        }, 3, 3, TimeUnit.SECONDS);
//        super.channelActive(ctx);
//    }

//    @Override
//    public void channelActive(ChannelHandlerContext ctx) throws Exception {
//        logger.info("channelActive：[{}]", ctx.channel().id().asLongText());
//        ConcurrentHashMap<String, SendOtaMessage> newMap = new ConcurrentHashMap<>();
//        // 每隔三秒重发一次消息,启动一个定时任务
//        ctx.executor().scheduleAtFixedRate(() -> {
//            if (otaMesMap.size() > 0) {
//                otaMesMap.forEach((k, v) -> {
//                    if (System.currentTimeMillis() - v.sendMesTimeMillis > 3000) {
//                        logger.info("-theChannelMac-{}-F3 消息重发;", getKeyByCtx(ctx));
//                        ctx.writeAndFlush(v.data);
//                        v.times = v.times + 1;
//                        if (v.times < 3) {
//                            // 保留未发送三次的。
//                            newMap.put(v.id, v);
//                        } else {
//                            SleepStageHandler.DealData.dealData.setMapByKV("stm32f411ccu6_heartrate_8MHz_R.bin" + "-deviceOtaStatus", getKeyByCtx(ctx), "4");
//                        }
//                    }
//                });
//            }
//            otaMesMap = newMap;
//        }, 3, 3, TimeUnit.SECONDS);
//        super.channelActive(ctx);
//    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        System.out.println("channel InActive \n");
        // 当连接关闭时，从记录中删除
        sendOfflineMes(ctx, null);
        super.channelInactive(ctx);
    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) {
        logger.info("有新的连接：[{}]", ctx.channel().id().asLongText());

        String id = ctx.channel().id().asLongText();
        if (!ChannelMap.getChannelMap().containsKey(id)) {
            //ChannelMap.getChannelMap().put(id, ctx.channel());
            logger.info("新的连接加入了：[{}]", id);

            // 将客户端ID作为自定义属性加入到channel中，方便随时channel中获取用户ID
            //AttributeKey<String> key = AttributeKey.valueOf("id");
            //ctx.channel().attr(key).setIfAbsent(id);
        }
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) {
        sendOfflineMes(ctx, null);
    }

    private void sendOfflineMes(ChannelHandlerContext ctx, String key) {
        if (key == null) {
            key = getKeyByCtx(ctx);
        }
        if (!key.isEmpty()) {
            String type = DealData.dealData.getTypeByMacFromDB(key);
            String sn = DealData.dealData.getSnByMacFromDB(key);
            DealData.dealData.setMapByKV("deviceOnline", key, "0");
            DealData.dealData.setMapByKV("stm32f411ccu6_heartrate_8MHz_R.bin-deviceOtaStatus", key, "4");
            //state:4 离线
            DealData.dealData.sendLeftMessage(key, 0, 0, 4, "03");
            DealData.dealData.publishToTopic(key, 0, 0, 4, "03", type);
            DealData.dealData.sendRightMessage(key, 0, 0, 4, "04");
            DealData.dealData.publishToTopic(key, 0, 0, 4, "04", type);

            //设置设备状态为离线
            DealData.dealData.setByKV(key + DealData.dealData.mcProperties.getRedisListener().getMcdevicestate(), "4");

            //发送消息到话题，触发查询在线，返回给websocket的app端，设备的状态
            SleepStageHandler.DealData.dealData.publishDeviceType14ToAppToTopic(sn, "7E02040403707B0C0501070001043C0000D5277E");

            logger.info("设备下线了mac:[{}];IP:[{}];ChannelSize:[{}]", key, ctx.channel().remoteAddress().toString(), ChannelMap.getChannelSize());

            //设备下线后，向redis话题里发送一条消息，转发给app


            //map中移除channel
            removeCtx(key);
        }
        ctx.close();//超时关闭连接
    }

    private String getKeyByCtx(ChannelHandlerContext ctx) {
//        return ChannelMap.getIdByChannel(ctx);
        return ChannelMap.getMacByChannel(ctx);
    }

    private void removeCtx(String key) {
        if (key != null && !key.isEmpty()) {
            logger.info("踢出：{}", key);
            ChannelMap.getChannelMap().remove(key);
            //DealData.dealData.setByKVTimeout(key + "_mc_device_state", "0", 10, TimeUnit.SECONDS);
        }
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        ctx.channel().eventLoop().execute(() -> {
            try {
                ByteBuf buf = (ByteBuf) msg;
                byte[] bytes = new byte[buf.readableBytes()];

                buf.readBytes(bytes);
                //将接收到的数据转为字符串，此字符串就是客户端发送的字符串
                String receiveStr = receiveHexToString(bytes);
                String theChannelMac = getKeyByCtx(ctx);
                logger.info(" --- 1st receive - mac:[{}] - msg:[{}]", theChannelMac, receiveStr);
                String replaceReceiveStr;
                String sn;
                String cmdCode;
                //产品型号
                String type;
                if (theChannelMac.isEmpty() && receiveStr != null && receiveStr.length() > 12 && receiveStr.startsWith("7E") && receiveStr.endsWith("7E")) {
                    heartLogin(receiveStr, ctx);
                }
                if (!theChannelMac.isEmpty() && receiveStr != null && receiveStr.length() > 12 && receiveStr.startsWith("7E") && receiveStr.endsWith("7E")) {
                    replaceReceiveStr = doMesStr(receiveStr);
                    String deviceNum = replaceReceiveStr.substring(4, 6);
                    sn = theChannelMac + deviceNum;
                    type = replaceReceiveStr.substring(6, 10);
                    cmdCode = replaceReceiveStr.substring(10, 12);
                    logger.info("first-mac-{}-cmdCode:{}", theChannelMac, cmdCode);
                    if (replaceReceiveStr.startsWith("10", 10)) {
                        logger.info(" --- 床架 receive - mac:[{}]", theChannelMac);
                    } else if (replaceReceiveStr.startsWith("03", 10)) {
                        //设置设备状态为在线
                        DealData.dealData.setByKV(theChannelMac + DealData.dealData.mcProperties.getRedisListener().getMcdevicestate(), "1");

                        String state = replaceReceiveStr.substring(32, 34);
                        bodyMoveDeal(sn, state);
                        Integer heartStr = Integer.parseInt(replaceReceiveStr.substring(34, 36), 16);
                        Integer breathStr = Integer.parseInt(replaceReceiveStr.substring(36, 38), 16);
                        if (state.equals("01")) {
                            deviceStateMap.put(theChannelMac + deviceNum, 4);
                            logger.info(" ---  receive msg --- :{},{},{},{},{}", theChannelMac + deviceNum, "离床", heartStr, breathStr, ctx.channel().remoteAddress().toString());
                            if (deviceNum.equals("03")) {
                                DealData.dealData.sendLeftMessage(theChannelMac, heartStr, breathStr, 1, deviceNum);
                                DealData.dealData.publishToTopic(theChannelMac, heartStr, breathStr, 1, deviceNum, type);
                            } else {
                                if (deviceNum.equals("04")) {
                                    DealData.dealData.sendRightMessage(theChannelMac, heartStr, breathStr, 1, deviceNum);
                                    DealData.dealData.publishToTopic(theChannelMac, heartStr, breathStr, 1, deviceNum, type);
                                }
                            }
                        }
                        if (state.equals("02")) {
                            deviceStateMap.put(theChannelMac + deviceNum, 1);
                            logger.info(" ---  receive msg --- :{},{},{},{},{}", theChannelMac + deviceNum, "在床", heartStr, breathStr, ctx.channel().remoteAddress().toString());
                            if (deviceNum.equals("03")) {
                                DealData.dealData.sendLeftMessage(theChannelMac, heartStr, breathStr, 2, deviceNum);
                                DealData.dealData.publishToTopic(theChannelMac, heartStr, breathStr, 2, deviceNum, type);
                            }
                            if (deviceNum.equals("04")) {
                                DealData.dealData.sendRightMessage(theChannelMac, heartStr, breathStr, 2, deviceNum);
                                DealData.dealData.publishToTopic(theChannelMac, heartStr, breathStr, 2, deviceNum, type);
                            }
                        }
                        if (state.equals("03")) {
                            deviceStateMap.put(theChannelMac + deviceNum, 5);
                            logger.info(" ---  receive msg --- :{},{},{},{},{}", theChannelMac + deviceNum, "体动", heartStr, breathStr, ctx.channel().remoteAddress().toString());
                            if (deviceNum.equals("03")) {
                                DealData.dealData.sendLeftMessage(theChannelMac, heartStr, breathStr, 3, deviceNum);
                                DealData.dealData.publishToTopic(theChannelMac, heartStr, breathStr, 3, deviceNum, type);
                            }
                            if (deviceNum.equals("04")) {
                                DealData.dealData.sendRightMessage(theChannelMac, heartStr, breathStr, 3, deviceNum);
                                DealData.dealData.publishToTopic(theChannelMac, heartStr, breathStr, 3, deviceNum, type);
                            }
                        }
                    }
                    if (replaceReceiveStr.startsWith("04", 10)) {
                        LocalDateTime cTime = LocalDateTime.now();
                        if (deviceStateMap.get(sn) == null || deviceStateMap.get(sn) == 1) {
                            String sleepStageResult = "";
                            int stage = 99;
                            try {
                                sleepStageResult = (String) DealData.dealData.getSleepStageResult(receiveStr);
                            } catch (Exception e) {
                                logger.info(" ---  sleepStageResult --- :请求失败");
                            }
                            logger.info(" ---  sleepStageResult --- :{}", sleepStageResult);
                            if (!sleepStageResult.isEmpty()) {
                                JsonElement sleepStageJsonElement = GsonUtil.getAsJsonObject(sleepStageResult).get("sleepstage");
                                if (sleepStageJsonElement != null) {
                                    stage = sleepStageJsonElement.getAsInt();
                                }
                            }
                            DealData.dealData.addSleepLog(theChannelMac + deviceNum, stage, receiveStr, cTime);
                        }
                        if (deviceStateMap.get(theChannelMac + deviceNum) != null && deviceStateMap.get(theChannelMac + deviceNum) == 4) {
                            DealData.dealData.addSleepLog(theChannelMac + deviceNum, 4, receiveStr, cTime);
                        }
                        if (deviceStateMap.get(theChannelMac + deviceNum) != null && deviceStateMap.get(theChannelMac + deviceNum) == 5) {
                            DealData.dealData.addSleepLog(theChannelMac + deviceNum, 5, receiveStr, cTime);
                        }
                    }
                    if (replaceReceiveStr.startsWith("06", 10)) {
                        logger.info("06 mes mac :{}", sn);
                        LocalDateTime cTime = CheckSum8Util.geCreateTimeByStampStr(replaceReceiveStr.substring(24, 32));
                        DealData.dealData.addSleepLog(sn, 98, receiveStr, cTime);
                    }
                    if (replaceReceiveStr.startsWith("05", 10)) {
                        logger.info(" ---  receive msg --- :{}", replaceReceiveStr);
                        String mac = replaceReceiveStr.substring(12, 24);
                        deviceNum = replaceReceiveStr.substring(4, 6);
                        //精神压力0~100
                        int stressNum = Integer.parseInt(replaceReceiveStr.substring(32, 34), 16);
                        logger.info(" ---  receive msg --- :{},{},{},{}", mac + deviceNum, "压力指数", stressNum, ctx.channel().remoteAddress().toString());
                        if (-1 < stressNum && stressNum < 101) {
                            DealData.dealData.addStressLog(sn, stressNum);
                        }
                    }
                    if (replaceReceiveStr.startsWith("F1", 10)) {
                        //根据设备上报的算法板版本，更新
                        logger.info(" ---  receive msg --- F1上报:mac {},mes {}", theChannelMac, replaceReceiveStr);
                        if (replaceReceiveStr.length() > 15) {
                            String sfVersion = CheckSum8Util.hexStringToAscii(replaceReceiveStr.substring(12, replaceReceiveStr.length() - 4).replace("00", ""));
                            String txVersion = SleepStageHandler.DealData.dealData.getVersionOfTX(theChannelMac);
                            String version = txVersion.substring(txVersion.indexOf("-V") + 2, txVersion.indexOf("_"))
                                    + "-" + sfVersion.substring(sfVersion.lastIndexOf("-V") + 2, sfVersion.lastIndexOf("_"));
                            SleepStageHandler.DealData.dealData.updateVersionOfSFAndVersion(theChannelMac, sfVersion, version);
                            logger.info(" ---  receive msg --- F1上报:mac {},sfVersion {},txVersion {},version {}", theChannelMac, sfVersion, txVersion, version);
                        }
                    }
                    //String theFileName = "stm32f411ccu6_heartrate_8MHz_R.bin";
                    //String theFileName = "WGJC-V2.1.x_20250919(WGJC-V1.4.4).bin";
                    //当前要升级的算法板目标版本的文件名
                    String theFileName = String.valueOf(SleepStageHandler.DealData.dealData.getByK(sn + "_current_sf_the_file_name")).replace("\"", "");

                    //如设备已经上报过mac
//                        if (replaceReceiveStr.startsWith("F1", 10)) {
//                            String nowVersion = hexToAscii(replaceReceiveStr.substring(12, replaceReceiveStr.length() - 4));
//                            logger.info("-theChannelMac-{}-F1 nowVersion:{};", theChannelMac, nowVersion);
//                            SleepStageHandler.DealData.dealData.setMapByKV("SLEEP_DEVICE_VERSION", theChannelMac, nowVersion);
//                            logger.info("-theChannelMac-{}-F1 nowVersion:{};is 2 :{},deviceOtaStatus:{}", theChannelMac, nowVersion, "2".equals(SleepStageHandler.DealData.dealData.getMapByKV(theFileName + "-deviceOtaStatus", theChannelMac)), SleepStageHandler.DealData.dealData.getMapByKV(theFileName + "-deviceOtaStatus", theChannelMac));
//                            if (!"2".equals(SleepStageHandler.DealData.dealData.getMapByKV(theFileName + "-deviceOtaStatus", theChannelMac))) {
//                                SleepStageHandler.DealData.dealData.setMapByKV(theFileName + "-deviceOtaStatus", theChannelMac, "1");
//                            }
////                            if (SleepStageHandler.DealData.dealData.getByK(theChannelMac + "-upgradeStatus") != null) {
////                                SleepStageHandler.DealData.dealData.setMapByKV(theFileName + "-deviceOtaStatus", theChannelMac, "3");
////                                logger.info("-theChannelMac-{}-F1 upgradeStatus2:{};", theChannelMac, SleepStageHandler.DealData.dealData.getByK(theChannelMac + "-upgradeStatus"));
////                            }
//                        }
                    if ("F2".equals(cmdCode)) {
                        logger.info("-theChannelMac-{}-cmdCode:{}-Status:{}-msg:{}", theChannelMac, cmdCode, receiveStr.substring(12, 16), replaceReceiveStr);

                        if (replaceReceiveStr.startsWith("FFFF", 12)) {
                            logger.info("-theChannelMac-{}-擦除失败-cmdCode:F2", theChannelMac);
                            //擦除成功：应答 bin 包的个数
                            //擦除失败：应答 0xFFFF
                            SleepStageHandler.DealData.dealData.setByKVTimeout(theChannelMac + "-wipeFail", "1", 20, TimeUnit.SECONDS);
                        } else {
                            String cmd = SleepStageHandler.DealData.dealData.getMapByKV(theFileName, "0");
                            logger.info("-theChannelMac-{}-发送第一条-cmdCode:F3 cmd:{}", theChannelMac, cmd);
                            if (cmd != null && !cmd.isEmpty()) {
                                ByteBuf bufToDevice = Unpooled.buffer();//netty需要用ByteBuf传输
                                bufToDevice.writeBytes(CheckSum8Util.hexString2Bytes(cmd));
                                ctx.channel().writeAndFlush(bufToDevice);
                            }
                        }
                        //转发F2应答到app
                        SleepStageHandler.DealData.dealData.publishDeviceType14ToAppToTopicGetSn(theChannelMac, replaceReceiveStr);
                    }
                    if ("F3".equals(cmdCode)) {
                        logger.info("-theChannelMac-{}-cmdCode:{}-msg:{}", theChannelMac, cmdCode, replaceReceiveStr);
                        //转发F3的上报
                        SleepStageHandler.DealData.dealData.publishDeviceType14ToAppToTopicGetSn(theChannelMac, replaceReceiveStr);

                        String nowStatus = SleepStageHandler.DealData.dealData.getMapByKV(theFileName + "-deviceOtaStatus", theChannelMac);
                        //一旦超时失败，则不会继续发送bin包
                        if (!"4".equals(nowStatus)) {
                            logger.info("-theChannelMac-{}-F3 index{} Status:{}", theChannelMac, replaceReceiveStr.substring(12, 16), replaceReceiveStr.substring(16, 18));
                            int indexBin = Integer.parseInt(replaceReceiveStr.substring(14, 16) + replaceReceiveStr.substring(12, 14), 16);
                            if (replaceReceiveStr.startsWith("FF", 16)) {
                                logger.info("-theChannelMac-{}-F3 失败 index{} Status:{}", theChannelMac, replaceReceiveStr.substring(12, 16), replaceReceiveStr.substring(16, 18));
                            } else {
                                if (indexBin == 0) {
                                    //收到第一包bin数据的响应，状态设为2，升级中
                                    logger.info("-theChannelMac-{}-F3 index{} Status:{} 第一包，升级开始", theChannelMac, replaceReceiveStr.substring(12, 16), replaceReceiveStr.substring(16, 18));
                                    SleepStageHandler.DealData.dealData.setMapByKV(theFileName + "-deviceOtaStatus", theChannelMac, "2");
                                    //收到第一包响应，删除任务开始前的等待标志，任务已经正式开始
                                    SleepStageHandler.DealData.dealData.delKey("upgradeTaskBefore-" + theChannelMac);
                                }
                                //收到第一包响应后，每包设置超时的时间，作为当前升级任务是否超时的判断
                                SleepStageHandler.DealData.dealData.setByKVTimeout(theFileName + "-upgradeTaskTimeOut-" + theChannelMac, "1", 30, TimeUnit.SECONDS);
                                String binNumHexStr = String.valueOf(SleepStageHandler.DealData.dealData.getByK(theFileName + "-binNum"));
                                int binNumFromHex = Integer.parseInt(binNumHexStr.substring(2, 4) + binNumHexStr.substring(0, 2), 16);
                                if (indexBin < binNumFromHex - 1) {
                                    //传输bin文件
                                    String cmd = SleepStageHandler.DealData.dealData.getMapByKV(theFileName, String.valueOf(indexBin + 1));
                                    ByteBuf bufToDevice = Unpooled.buffer();
                                    bufToDevice.writeBytes(CheckSum8Util.hexString2Bytes(cmd));
                                    ctx.channel().writeAndFlush(bufToDevice);
                                } else {
                                    //启动更新
                                    String fileSizeHexStr = String.valueOf(SleepStageHandler.DealData.dealData.getByK(theFileName + "-fileSizeHexStr"));
                                    String fileCheckSumStr = String.valueOf(SleepStageHandler.DealData.dealData.getByK(theFileName + "-fileCheckSumStr"));
                                    String cmd = "03020201F4AA" + fileSizeHexStr + fileCheckSumStr;
                                    String checkSum = CheckSum8Util.getCheckSum(cmd);
                                    cmd = "7E" + CheckSum8Util.doReplace(cmd + checkSum) + "7E";
                                    ByteBuf bufToDevice = Unpooled.buffer();
                                    bufToDevice.writeBytes(CheckSum8Util.hexString2Bytes(cmd));
                                    logger.info("-theChannelMac-{}-F4 start cmd:{}", theChannelMac, cmd);
                                    ctx.channel().writeAndFlush(bufToDevice);
                                }
                            }
                        }
                    }
                    if ("F4".equals(cmdCode)) {
                        //logger.info("-theChannelMac-{}-F4 Status:{}", theChannelMac, replaceReceiveStr.substring(12, 14));
                        logger.info("-theChannelMac-{}-cmdCode:{}-msg:{}", theChannelMac, cmdCode, replaceReceiveStr);
                        //SleepStageHandler.DealData.dealData.setByKVTimeout(theChannelMac + "-upgradeStatus", replaceReceiveStr.substring(12, 14), 20, TimeUnit.SECONDS);
                        if ("5A".equals(replaceReceiveStr.substring(12, 14))) {
                            SleepStageHandler.DealData.dealData.setMapByKV(theFileName + "-deviceOtaStatus", theChannelMac, "3");
                            SleepStageHandler.DealData.dealData.delKey(theFileName + "-upgradeTaskTimeOut-" + theChannelMac);
                        }
                        //转发F4的上报到app
                        SleepStageHandler.DealData.dealData.publishDeviceType14ToAppToTopicGetSn(theChannelMac, replaceReceiveStr);
                    }
                    if (replaceReceiveStr.startsWith("23", 10)) {
                        //响应时间同步请求，返回设备当地的时间的时间戳
                        //目标地址，消息的目标方，接收方
                        String targetAddress = receiveStr.substring(2, 4);
                        //源地址，消息来源方，发起方
                        String sourceAddress = receiveStr.substring(4, 6);
                        //产品型号
                        String deviceType = receiveStr.substring(6, 10);
                        String localCode = SleepStageHandler.DealData.dealData.getDeviceLocalCode(replaceReceiveStr.substring(12, 24));

                        //响应消息
                        String timeSyncCmd = CheckSum8Util.getTimeSyncReply(sourceAddress, targetAddress, deviceType, localCode);

                        ByteBuf bufToDevice = Unpooled.buffer();
                        bufToDevice.writeBytes(CheckSum8Util.hexString2Bytes(timeSyncCmd));
                        logger.info("-theChannelMac-{} 断连后的响应时间同步 cmd:{}", replaceReceiveStr.substring(12, 24), timeSyncCmd);
                        ctx.channel().writeAndFlush(bufToDevice);
                    }

                    logger.info("-theChannelMac-{}-cmdCode:{}-msg:{}", theChannelMac, cmdCode, replaceReceiveStr);


                    //WIFI模块OTA 启动更新 请求/应答（命令码：F6H）
                    if ("F6".equals(cmdCode)) {
                        SleepStageHandler.DealData.dealData.publishDeviceType14ToAppToTopicGetSn(theChannelMac, replaceReceiveStr);
                        logger.info("OTA 升级任务上报 -theChannelMac-{}-cmdCode:{}", theChannelMac, cmdCode);
                    }

                    //WIFI模块OTA  升级结果上报（命令码：F7H）
                    if ("F7".equals(cmdCode)) {
                        SleepStageHandler.DealData.dealData.publishDeviceType14ToAppToTopicGetSn(theChannelMac, replaceReceiveStr);
                        logger.info("OTA 升级结果上报 -theChannelMac-{}-cmdCode:{}", theChannelMac, cmdCode);
                    }

                    if ("07".equals(cmdCode)) {
                        //R峰序列与心肺参数上报（命令码：07H）以心跳包形式上报1min，上报每分钟的心率呼吸和R峰序列，存在`db_temi`.`sleep_log_new`表中
                        //SleepStageHandler.DealData.dealData.add07log(theChannelMac + deviceNum, 98, receiveStr, cmdCode);
                        DealData.dealData.addSleepLog(theChannelMac + deviceNum, 98, receiveStr, LocalDateTime.now());
                    }

                    if ("11".equals(cmdCode)) {
                        // 将数据传递给下一个Handler
                        // 收到响应取消重发
                        logger.info("-theChannelMac-{}-11 控制mes:{}", theChannelMac, replaceReceiveStr);
                        ctx.fireChannelRead(theChannelMac + "-" + replaceReceiveStr.substring(2, replaceReceiveStr.length() - 4));
                    }
                    //检测到鼾声上报
                    if ("50".equals(cmdCode)) {
                        //将鼾声记录到数据库以及redis
                        SleepStageHandler.DealData.dealData.addSnoringLog(theChannelMac, replaceReceiveStr);
                        logger.info("-theChannelMac-{}-50 鼾声mes:{}", theChannelMac, replaceReceiveStr);
                    }
                    //温湿度上报
                    if ("60".equals(cmdCode)) {
                        Float temperature = CheckSum8Util.hexStringToFloatLittleEndian(replaceReceiveStr.substring(12, 20));
                        Float humidity = CheckSum8Util.hexStringToFloatLittleEndian(replaceReceiveStr.substring(20, 28));
                        SleepStageHandler.DealData.dealData.addEnvLog(sn, temperature, humidity);
                        SleepStageHandler.DealData.dealData.publishEnvToTopic(theChannelMac, temperature, humidity);
                        logger.info("-theChannelMac-{}-60 温湿度:temperature:[{}],humidity:[{}],mes:[{}]", theChannelMac, temperature, humidity, replaceReceiveStr);
                    }
                    //气垫按摩床垫状态主动上报
                    if ("71".equals(cmdCode)) {
                        SleepStageHandler.DealData.dealData.publishDeviceType14ToAppToTopicGetSn(theChannelMac, replaceReceiveStr);
                        logger.info("-theChannelMac-{}-71 mes:[{}]", theChannelMac, replaceReceiveStr);
                    }
                    //气垫按摩床垫状态上报
                    if ("70".equals(cmdCode)) {
                        SleepStageHandler.DealData.dealData.publishDeviceType14ToAppToTopicGetSn(theChannelMac, replaceReceiveStr);
                        logger.info("-theChannelMac-{}-70 mes:[{}]", theChannelMac, replaceReceiveStr);
                    }
                }
                //Netty ByteBuf中的release方法和clear方法的区别如下：
                //release方法：释放ByteBuf的所有资源，包括内存和其他资源。调用该方法后，ByteBuf不能再被使用。
                //clear方法：将ByteBuf的读写索引重置为0，但并不会释放ByteBuf的内存和其他资源。调用该方法后，ByteBuf可以继续被使用。
                if (buf.refCnt() > 0) {
                    buf.release();
                }
                //buf.retain()解决refCnt异常;ctx.fireChannelRead传给下一个handler
//                buf.retain();
//                ctx.fireChannelRead(buf);
            } catch (Exception ex) {
                System.out.println("发生异常" + ex.getMessage());
            }
        });


//        System.out.println("EchoServerHandler 的线程是：" + Thread.currentThread().getName());
//
//        /*ctx.channel().eventLoop().execute(new Runnable() {
//            @Override
//            public void run() {
//                try {
//                    Thread.sleep(5 * 1000);
//                    // 输出线程名
//                    System.out.println("EchoServerHandler execute 的线程是：" + Thread.currentThread().getName());
//                    ctx.writeAndFlush(Unpooled.copiedBuffer("hello，客户端~ 喵2", CharsetUtil.UTF_8));
//                } catch (InterruptedException e) {
//                    System.out.println("发生异常 " + e.getMessage());
//                    e.printStackTrace();
//                }
//            }
//        });*/
//
//        // 将任务提交到 group 线程池
//        /*group.submit(new Callable<Object>() {
//            @Override
//            public Object call() throws Exception {
//                // 接收客户端信息
//                ByteBuf buf = (ByteBuf) msg;
//                byte[] bytes = new byte[buf.readableBytes()];
//                buf.readBytes(bytes);
//                String body = new String(bytes, Charset.forName("utf-8"));
//                // 休眠10秒
//                Thread.sleep(10 * 1000);
//                System.out.println("group.submit 的 call 线程是" + Thread.currentThread().getName());
//                ctx.writeAndFlush(Unpooled.copiedBuffer("hello，客户端~ 2喵喵喵喵", CharsetUtil.UTF_8));
//                return null;
//            }
//        });*/
//
//        // 普通方式
//        // 接收客户端信息
//        ByteBuf buf = (ByteBuf) msg;
//        byte[] bytes = new byte[buf.readableBytes()];
//        buf.readBytes(bytes);
//        String body = new String(bytes, StandardCharsets.UTF_8);
//        // 休眠10秒
//        Thread.sleep(10 * 1000);
//        System.out.println("普通调用方式的线程是" + Thread.currentThread().getName());
//
//        ctx.writeAndFlush(Unpooled.copiedBuffer("hello，客户端~ 2喵喵喵喵", CharsetUtil.UTF_8));
//
//        System.out.println("go on.....");

    }

    @Override
    public void channelReadComplete(ChannelHandlerContext ctx) {
        ctx.flush();
    }

    /**
     * 16进制转Ascii
     *
     * @param hexStr 待转字符串
     * @return 去除空格后
     */
    public static String hexToAscii(String hexStr) {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < hexStr.length(); i += 2) {
            String str = hexStr.substring(i, i + 2);
            if (!str.equals("00")) {
                output.append((char) Integer.parseInt(str, 16));
            }
        }
        return output.toString();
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
            logger.info("接收字节数据并转为16进制字符串异常");
        }
        return null;
    }

    public static String bytes2Str(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder("");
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

    public void bodyMoveDeal(String sn, String bodyState) {
        bodyState = bodyState.substring(1, 2);
        if (bodyState.equals("1")) {
            SleepStageHandler.DealData.dealData.setByKV(sn + "-isSleep", "F");
        } else {
            String bodyMove = (String) SleepStageHandler.DealData.dealData.getByK(sn + "-bodyMove");
            logger.info("bodyMoveRds：[{}]", bodyMove);
            if (bodyMove == null) {
                bodyMove = bodyState;
            } else {
                if (bodyMove.length() < 60) {
                    bodyMove = bodyMove + bodyState;
                } else {
                    bodyMove = bodyMove.substring(1) + bodyState;
                }
            }
            SleepStageHandler.DealData.dealData.setByKV(sn + "-bodyMove", bodyMove);
            if (countStr(bodyMove, "3") > 40) {
                SleepStageHandler.DealData.dealData.setByKV(sn + "-isSleep", "F");
            }
        }
    }

    @Component
    public static class DealData {
        private final McProperties mcProperties;

        @Autowired
        public DealData(McProperties mcProperties) {
            this.mcProperties = mcProperties;
        }


        private static SleepStageHandler.DealData dealData;
        @Resource
        private WebSocketServer webSocketServer;

        @PostConstruct
        public void init() {
            dealData = this;
        }

        @Resource
        com.ogawa.sleepstagetcpserver.dao.testMapper testMapper;

        @Resource
        com.ogawa.sleepstagetcpserver.model.monitorInfo monitorInfo;

        @Resource
        com.ogawa.sleepstagetcpserver.model.oneSideInfo oneSideInfo;

        //判断设备mac是否存在，存在即登录成功
        public Boolean deviceLogin(String mac) {
            return testMapper.isLegalDeviceByMac(mac);
        }

        public void addSleepLog(String mac, Integer sleepState, String mes, LocalDateTime createTime) {
            //LocalDateTime转Date
            //Instant instant = createTime.atZone(ZoneId.systemDefault()).toInstant();
            //Date date = Date.from(instant);
            testMapper.addSleepLog(mac, sleepState, mes, createTime);
        }

        public void addStressLog(String mac, Integer stress) {
            LocalDateTime.now();
            testMapper.addStressLog(mac, stress, LocalDateTime.now());
        }

        //新的上报包，命令是07，存在`db_temi`.`sleep_log_new`
        public void add07log(String mac, Integer sleepState, String mes, String cmdCode) {
            testMapper.add07log(mac, sleepState, mes, cmdCode, LocalDateTime.now());
        }

        //从数据库查询设备类型
        public String getTypeByMacFromDB(String mac) {
            return testMapper.getTypeByMac(mac);
        }

        public String getSnByMacFromDB(String mac) {
            return testMapper.getSnByMacFromDB(mac);
        }

        public void sendLeftMessage(String id, Integer heart, Integer breath, Integer state, String deviceNum) {
            monitorInfo.setId(id);
            if (deviceNum.equals("03")) {
                oneSideInfo.setHeart(heart);
                oneSideInfo.setBreath(breath);
                oneSideInfo.setState(state);
                monitorInfo.setLeftInfo(oneSideInfo);
                monitorInfo.setRightInfo(null);
            }
            String mes = GsonUtil.bean2Json2(monitorInfo);
            logger.info("sendOneMessage :{}", mes);
            webSocketServer.sendOneMessage(id, mes);
        }

        public void sendRightMessage(String id, Integer heart, Integer breath, Integer state, String deviceNum) {
            monitorInfo.setId(id);
            if (deviceNum.equals("04")) {
                oneSideInfo.setHeart(heart);
                oneSideInfo.setBreath(breath);
                oneSideInfo.setState(state);
                monitorInfo.setRightInfo(oneSideInfo);
                monitorInfo.setLeftInfo(null);
            }
            String mes = GsonUtil.bean2Json2(monitorInfo);
            logger.info("sendOneMessage :{}", mes);
            webSocketServer.sendOneMessage(id, mes);
        }

        public void addSnoringLog(String theChannelMac, String mes) {
            //获取真实的sn
            String sn = testMapper.getTrueSnByMac(theChannelMac);

            //数据来自通讯板类型是01，默认替换为03
//            if (sn != null && sn.length() == 14 && "01".equals(sn.substring(sn.length() - 2))) {
//                sn = sn.substring(0, sn.length() - 2) + "03";
//            }

            //获取设备当前绑定的用户id
            Long userId = testMapper.getUserIdBySn(sn);
            String localCode = testMapper.getLocalCodeBySn(sn);
            LocalDateTime createTime = CheckSum8Util.getLocalDateTimeByLocalCode(localCode);
            testMapper.addSnoringLog(sn, mes, createTime, userId);
            //设备检测到鼾声到redis
            SleepStageHandler.DealData.dealData.setByKVTimeout(sn + "-mianchuang-snoring-success", "1", 10, TimeUnit.SECONDS);
            //必须使用SleepStageHandler.DealData.dealData.否则调用失败
            logger.info(" ---  receive msg --- 50鼾声上报:sn {},userId:{}", sn, userId);
        }

        public void addEnvLog(String sn, Float temperature, Float humidity) {
            //数据来自通讯板类型是01，默认替换为03
            if (sn != null && sn.length() == 14 && "01".equals(sn.substring(sn.length() - 2))) {
                sn = sn.substring(0, sn.length() - 2) + "03";
            }
            //获取设备当前绑定的用户id
            Long userId = testMapper.getUserIdBySn(sn);
            String localCode = testMapper.getLocalCodeBySn(sn);
            LocalDateTime createTime = CheckSum8Util.getLocalDateTimeByLocalCode(localCode);
            testMapper.addEnvLog(sn, temperature, humidity, createTime, userId);
            logger.info(" ---  receive msg --- 60温湿度上报:sn {},userId:{}", sn, userId);
        }


        @Resource
        private RestTemplate restTemplate;

        public Object getSleepStageResult(String data) {
            String url = "http://127.0.0.1:5000/predict";
            HttpHeaders headers = new HttpHeaders();
            MediaType type = MediaType.parseMediaType("application/json; charset=UTF-8");
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setContentType(type);
            headers.add("Accept", MediaType.APPLICATION_JSON.toString());
            Map<String, String> param = new HashMap<>();
            param.put("rrdata", data);
            HttpEntity<String> formEntity = new HttpEntity<>(new Gson().toJson(param), headers);
            return restTemplate.postForObject(url, formEntity, String.class);
        }

        @Resource
        private RedisTemplate<String, Object> redisTemplate;

        public Object getByK(String key) {
            return key == null ? null : redisTemplate.opsForValue().get(key);
        }

        public void setByKV(String key, String value) {
            redisTemplate.opsForValue().set(key, value);
        }

        public void setByKVTimeout(String key, String value, long timeout, TimeUnit unit) {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        }

        public void delKey(String key) {
            redisTemplate.delete(key);
        }

        public void setMapByKV(String key, String field, String value) {
            redisTemplate.opsForHash().put(key, field, value);
        }

        public String getMapByKV(String key, String field) {
            return String.valueOf(redisTemplate.opsForHash().get(key, field));
        }

        public Map<String, String> getMapAllByK(String key) {
            HashOperations<String, String, String> hashOps = redisTemplate.opsForHash();
            Map<String, String> hash = hashOps.entries(key); // 获取整个hash
            return hash;
        }


//        public void publishToTopicLeft(String id, Integer heart, Integer breath, Integer state, String deviceNum) {
//            monitorInfo.setId(id);
//            if (deviceNum.equals("03")) {
//                oneSideInfo.setHeart(heart);
//                oneSideInfo.setBreath(breath);
//                oneSideInfo.setState(state);
//                monitorInfo.setRightInfo(oneSideInfo);
//                monitorInfo.setLeftInfo(null);
//            }
//            String mes = GsonUtil.bean2Json2(monitorInfo);
//            redisTemplate.convertAndSend(mianchongTopic, mes);
//        }
//
//        public void publishToTopicRight(String id, Integer heart, Integer breath, Integer state, String deviceNum) {
//            monitorInfo.setId(id);
//            if (deviceNum.equals("04")) {
//                oneSideInfo.setHeart(heart);
//                oneSideInfo.setBreath(breath);
//                oneSideInfo.setState(state);
//                monitorInfo.setRightInfo(oneSideInfo);
//                monitorInfo.setLeftInfo(null);
//            }
//            String mes = GsonUtil.bean2Json2(monitorInfo);
//            redisTemplate.convertAndSend(mianchongTopic, mes);
//        }

        public void publishToTopic(String id, Integer heart, Integer breath, Integer state, String deviceNum, String type) {
            Map<String, Object> mesMap = new HashMap<>();
            mesMap.put("sn", id + deviceNum);
            mesMap.put("mac", id);
            mesMap.put("heart", heart);
            mesMap.put("breath", breath);
            mesMap.put("state", state);
            mesMap.put("type", type);
            String mes = GsonUtil.bean2Json2(mesMap);
            redisTemplate.convertAndSend(mcProperties.getRedisListener().getListenTopic(), mes);
            redisTemplate.opsForHash().putAll(id + deviceNum + mcProperties.getRedisListener().getRedisHRB(), mesMap);
        }

        public String getDeviceLocalCode(String mac) {
            return testMapper.getLocalCodeByMac(mac);
        }

        public void updateVersionOfSFAndVersion(String mac, String theVersionOfSF, String version) {
            testMapper.updateVersionOfSFAndVersion(mac, theVersionOfSF, version);
        }

        public String getVersionOfTX(String mac) {
            return testMapper.getVersionOfTX(mac);
        }

        public void publishEnvToTopic(String mac, Float temperature, Float humidity) {
            Map<String, Object> envResult = new HashMap<>();
            envResult.put("sn", mac + "03");
            envResult.put("temperature", temperature);
            envResult.put("humidity", humidity);
            //发布到redis话题
//            String mes = GsonUtil.bean2Json2(envResult);
//            redisTemplate.convertAndSend(mcProperties.getRedisListener().getChannelEnv(), mes);

            //温湿度写入缓存
            redisTemplate.opsForHash().putAll(mac + "03" + mcProperties.getRedisListener().getRedisEnv(), envResult);
            //设置缓存过期时间
            redisTemplate.expire(mac + "03" + mcProperties.getRedisListener().getRedisEnv(), 65, TimeUnit.SECONDS);
        }

        public void publishDeviceType14ToAppToTopic(String sn, String mes) {
            //发布到redis话题
            redisTemplate.convertAndSend(mcProperties.getRedisListener().getDeviceType14ToApp(), sn + "-" + mes);
            redisTemplate.opsForValue().set("deviceType14_deviceInfo_" + sn, mes);
        }

        public void publishDeviceType14ToAppToTopicGetSn(String mac, String mes) {
            //从redis缓存里取mac对应的真sn
            String sn = "";
            if (getByK("the_true_sn_" + mac) != null) {
                sn = String.valueOf(getByK("the_true_sn_" + mac)).toUpperCase(Locale.ROOT);
            } else {
                //设置sn
                sn = DealData.dealData.getSnByMacFromDB(mac);
                redisTemplate.opsForValue().set("the_true_sn_" + mac, sn.toUpperCase(Locale.ROOT), 60, TimeUnit.SECONDS);
            }
            if (!sn.isEmpty()) {
                //发布到redis话题
                redisTemplate.convertAndSend(mcProperties.getRedisListener().getDeviceType14ToApp(), sn + "-" + mes);
                redisTemplate.opsForValue().set("deviceType14_deviceInfo_" + sn, mes);
            }
        }
    }

    public static int countStr(String longStr, String shortStr) {
//        如果确定传入的字符串不为空，可以把下面这个判断去掉
//        if(longStr == null || mixStr == null || "".equals(longStr.trim()) || "".equals(mixStr.trim()) ){
//             return 0;
//        }
        int count = 0;
        int index = 0;
        while ((index = longStr.indexOf(shortStr, index)) != -1) {
            index = index + shortStr.length();
            count++;
        }
        return count;
    }

    /**
     * 处理异常
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        logger.info("{} ! IP: {}", cause.getMessage(), ctx.channel().remoteAddress().toString());
        // 发送设备已离线的消息
        // sendOfflineMes(ctx);
        // ctx.close();
    }

    /**
     * @param ctx 上下文
     * @param evt 事件
     * @throws Exception 异常
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            // 将 evt 向下转型
            IdleStateEvent event = (IdleStateEvent) evt;
            String eventType = null;
            switch (event.state()) {
                case READER_IDLE:
                    eventType = "读空闲";
                    break;
                case WRITER_IDLE:
                    eventType = "写空闲";
                    break;
                case ALL_IDLE:
                    eventType = "读写空闲";
                    break;
            }
            String theChannelMac = getKeyByCtx(ctx);
            //logger.info("eventType :{}  mac: {}", eventType, theChannelMac);
            if (eventType.equals("读空闲")) {
                if (!theChannelMac.isEmpty()) {
                    logger.info("eventType:{}  超时的mac:[{}]", eventType, theChannelMac);
                    sendOfflineMes(ctx, theChannelMac);
                } else {
                    logger.info("eventType:{}  超时的IP:[{}]", eventType, ctx.channel().remoteAddress().toString());
                    //超时关闭连接
                    ctx.close();
                }
            }
//            System.out.println(ctx.channel().remoteAddress() + "--超时事件发生-->" + eventType);
//            System.out.println("服务器做相应处理......");
        } else {
            // 事件不是一个 IdleStateEvent 的话，就将它传递给下一个处理程序
            super.userEventTriggered(ctx, evt);
        }
    }

    //处理消息
    private String doMesStr(String receiveStr) {
        //如果校验码、源地址、目标地址、命令类型以及用户数据字段中出现 0x7E，则用 0x5E 和 0x7D 表示，如果出现 0x5E，则用 0x5E 和 0x5D 表示。
        String replaceReceiveStr = receiveStr.replaceAll("5E7D", "7E").replaceAll("5E5D", "5E");
        if (replaceReceiveStr.startsWith("10", 10)) {
            String mac = replaceReceiveStr.substring(12, 24);
            String type = replaceReceiveStr.substring(6, 10);
            DealData.dealData.publishToTopic(mac, 0, 0, 1, "", type);
        }
        return replaceReceiveStr;
    }

    //心跳包登录，不走登录AuthHandler
    private void heartLogin(String receiveStr, ChannelHandlerContext ctx) {
        String replaceReceiveStr = receiveStr.replaceAll("5E7D", "7E").replaceAll("5E5D", "5E");
        String mac = replaceReceiveStr.substring(12, 24);
        //心跳包的命令码是03（床垫），10（床架）
        if (replaceReceiveStr.startsWith("10", 10) || replaceReceiveStr.startsWith("03", 10)) {
            if (!ChannelMap.getChannelMap().containsKey(mac)) {
                if (SleepStageHandler.DealData.dealData.deviceLogin(mac)) {
                    sendCmdF1(ctx);
                    ChannelMap.put(mac, ctx.channel());
                    SleepStageHandler.DealData.dealData.setMapByKV("deviceOnline", mac, "1");

                    //设置设备状态为在线
                    DealData.dealData.setByKV(mac + DealData.dealData.mcProperties.getRedisListener().getMcdevicestate(), "1");
                    String sn = DealData.dealData.getSnByMacFromDB(mac);
                    //发送消息到话题，触发查询在线，返回给websocket的app端，设备的状态
                    SleepStageHandler.DealData.dealData.publishDeviceType14ToAppToTopic(sn, "7E02040403707B0C0501070001043C0000D5277E");

                    logger.info("重连的设备心跳连接：[{}], {}, {}", mac, ChannelMap.getChannelSize(), ctx.channel().id().asLongText());
                }
            }
        }
    }

    //下发一条F1查询设备当前的算法板固件版本
    public void sendCmdF1(ChannelHandlerContext ctx) {
        String cmd = "7E03020201F1" + CheckSum8Util.getCheckSum("03020201F1") + "7E";
        ByteBuf bufToDevice = Unpooled.buffer();
        bufToDevice.writeBytes(CheckSum8Util.hexString2Bytes(cmd));
        ctx.channel().writeAndFlush(bufToDevice);
    }
}
