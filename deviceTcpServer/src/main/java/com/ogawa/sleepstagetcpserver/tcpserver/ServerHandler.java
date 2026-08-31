//package com.ogawa.sleepstagetcpserver.tcpserver;
//
//import com.google.gson.Gson;
//import com.google.gson.JsonElement;
//import com.ogawa.sleepstagetcpserver.util.GsonUtil;
//import com.ogawa.sleepstagetcpserver.websocketserver.WebSocketServer;
//import io.netty.buffer.ByteBuf;
//import io.netty.channel.Channel;
//import io.netty.channel.ChannelHandlerContext;
//import io.netty.channel.SimpleChannelInboundHandler;
//import io.netty.handler.timeout.IdleState;
//import io.netty.handler.timeout.IdleStateEvent;
//import io.netty.util.AttributeKey;
//import lombok.extern.slf4j.Slf4j;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Component;
//import org.springframework.web.client.RestTemplate;
//
//import javax.annotation.PostConstruct;
//import javax.annotation.Resource;
//import java.net.InetSocketAddress;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//
///**
// * @author yaozhenyang
// * @fileName ServerHandler
// * @createTime 2023-04-14 16:51
// * @email yzy.tao@ogawatech.com.cn
// * @describe
// */
//@Slf4j
//public class ServerHandler extends SimpleChannelInboundHandler<Object> {
//    private static final Logger logger = LoggerFactory.getLogger(ServerHandler.class);
//
//    //private static final ConcurrentHashMap<String, ChannelHandlerContext> CHANNEL_MAP = new ConcurrentHashMap<>();
//    //private static final Map<String, Map<String, Channel>> channelMap = new ConcurrentHashMap<>();
//    private static final Map<String, Integer> deviceStateMap = new ConcurrentHashMap<>();
//
////    public static boolean isNotBlank(String str) {
////        return !isBlank(str);
////    }
//
////    public static boolean isBlank(String str) {
////        int strLen;
////        if (str != null && (strLen = str.length()) != 0) {
////            for (int i = 0; i < strLen; ++i) {
////                if (!Character.isWhitespace(str.charAt(i))) {
////                    return false;
////                }
////            }
////            return true;
////        } else {
////            return true;
////        }
////    }
//
////    public static boolean equals(String str1, String str2) {
////        return Objects.equals(str1, str2);
////    }
//
//    @Override
//    protected void channelRead0(ChannelHandlerContext ctx, Object msg) {
//
//
//        //System.out.println("channel read");
////        Channel channel = ctx.channel();
////        String channelId = channel.id().asLongText();
////        Map<String, Channel> uidMap = new ConcurrentHashMap<>();
//
//        try {
//            ByteBuf buf = (ByteBuf) msg;
//            byte[] bytes = new byte[buf.readableBytes()];
//            buf.readBytes(bytes);
//
//            //将接收到的数据转为字符串，此字符串就是客户端发送的字符串
//            String receiveStr = receiveHexToString(bytes);
//            logger.info(" ---xxx 1st receive msg --- :{}", receiveStr);
////            if (receiveStr != null && receiveStr.startsWith("7E") && receiveStr.endsWith("7E")) {
////                //如果校验码、源地址、目标地址、命令类型以及用户数据字段中出现 0x7E，则用 0x5E 和 0x7D 表示，如果出现 0x5E，则用 0x5E 和 0x5D 表示。
////                String replaceReceiveStr = receiveStr.replaceAll("5E7D", "7E").replaceAll("5E5D", "5E");
////                if (replaceReceiveStr.startsWith("03", 10)) {
////                    String mac = replaceReceiveStr.substring(12, 24);
////                    String deviceNum = replaceReceiveStr.substring(4, 6);
////
////                    if (!ChannelMap.getChannelMap().containsKey(mac)) {
////                        ChannelMap.getChannelMap().put(mac, ctx.channel());
////                        log.info("新的设备连接：[{}], {}, {}", mac, ChannelMap.getChannelSize(), ctx.channel().id().asLongText());
////                    }
////
////                    String state = replaceReceiveStr.substring(32, 34);
////                    bodyMoveDeal(mac + deviceNum, state);
////
////                    Integer heartStr = Integer.parseInt(replaceReceiveStr.substring(34, 36), 16);
////                    Integer breathStr = Integer.parseInt(replaceReceiveStr.substring(36, 38), 16);
////
////                    if (state.equals("01")) {
////                        deviceStateMap.put(mac + deviceNum, 4);
////                        logger.info(" ---  receive msg --- :{},{},{},{}", mac + deviceNum, "离床", heartStr, breathStr);
////                        if (deviceNum.equals("03")) {
////                            DealData.dealData.sendLeftMessage(mac, heartStr, breathStr, 1, deviceNum);
////                        }
////                        if (deviceNum.equals("04")) {
////                            DealData.dealData.sendRightMessage(mac, heartStr, breathStr, 1, deviceNum);
////                        }
////                    }
////                    if (state.equals("02")) {
////                        deviceStateMap.put(mac + deviceNum, 1);
////                        logger.info(" ---  receive msg --- :{},{},{},{}", mac + deviceNum, "在床", heartStr, breathStr);
////                        if (deviceNum.equals("03")) {
////                            DealData.dealData.sendLeftMessage(mac, heartStr, breathStr, 2, deviceNum);
////                        }
////                        if (deviceNum.equals("04")) {
////                            DealData.dealData.sendRightMessage(mac, heartStr, breathStr, 2, deviceNum);
////                        }
////                    }
////                    if (state.equals("03")) {
////                        deviceStateMap.put(mac + deviceNum, 5);
////                        logger.info(" ---  receive msg --- :{},{},{},{}", mac + deviceNum, "体动", heartStr, breathStr);
////                        if (deviceNum.equals("03")) {
////                            DealData.dealData.sendLeftMessage(mac, heartStr, breathStr, 3, deviceNum);
////                        }
////                        if (deviceNum.equals("04")) {
////                            DealData.dealData.sendRightMessage(mac, heartStr, breathStr, 3, deviceNum);
////                        }
////                    }
////                }
////                if (replaceReceiveStr.startsWith("04", 10)) {
////                    String mac = receiveStr.substring(12, 24);
////                    String deviceNum = replaceReceiveStr.substring(4, 6);
////                    if (deviceStateMap.get(mac + deviceNum) != null && deviceStateMap.get(mac + deviceNum) == 1) {
////                        String sleepStageResult = "";
////                        int stage = 99;
////                        try {
////                            sleepStageResult = (String) DealData.dealData.getSleepStageResult(receiveStr);
////                        } catch (Exception e) {
////                            logger.info(" ---  sleepStageResult --- :请求失败");
////                        }
////                        logger.info(" ---  sleepStageResult --- :{}", sleepStageResult);
////                        if (!sleepStageResult.isEmpty()) {
////                            JsonElement sleepStageJsonElement = GsonUtil.getAsJsonObject(sleepStageResult).get("sleepstage");
////                            if (sleepStageJsonElement != null) {
////                                stage = sleepStageJsonElement.getAsInt();
////                            }
////                        }
////                        DealData.dealData.addSleepLog(mac + deviceNum, stage, receiveStr);
////                    }
////                    if (deviceStateMap.get(mac + deviceNum) != null && deviceStateMap.get(mac + deviceNum) == 4) {
////                        DealData.dealData.addSleepLog(mac + deviceNum, 4, receiveStr);
////                    }
////                    if (deviceStateMap.get(mac + deviceNum) != null && deviceStateMap.get(mac + deviceNum) == 5) {
////                        DealData.dealData.addSleepLog(mac + deviceNum, 5, receiveStr);
////                    }
////                }
//////                if (receiveStr.startsWith("09", 10)) {
//////                    while (ChannelMap.getChannelSize() > 0) {
//////                        logger.info("CHANNEL_MAP.size: {}", CHANNEL_MAP.size());
//////                        ctx.writeAndFlush(Unpooled.copiedBuffer(id, CharsetUtil.UTF_8));
//////                        ctx.channel().writeAndFlush(Unpooled.copiedBuffer(id, CharsetUtil.UTF_8));
//////                        for (String k : ChannelMap.getChannelMap().keySet()) {
//////                            logger.info("k: {}", k);
//////                            push("hahah", k);
//////                        }
//////                        Thread.sleep(5000);
//////                    }
//////                }
////            }
//
//            //ByteBuf不释放可能出现的泄漏问题
//            if (buf.refCnt() > 0) {
//                buf.release();
//            }
//
////            if (receiveStr != null && receiveStr.contains("8E")) {
////                ctx.writeAndFlush(Unpooled.copiedBuffer(ctx.channel().remoteAddress().toString(), CharsetUtil.UTF_8));
////                DealData.dealData.sendMes();
////            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            logger.error("异常", e);
//        }
//
//        //将数据发到远程客户端那边
//        //ctx.writeAndFlush(Unpooled.copiedBuffer("hi", CharsetUtil.UTF_8));
//    }
//
//    @Component
//    public static class DealData {
//        private static DealData dealData;
//        @Resource
//        private WebSocketServer webSocketServer;
//
//        @PostConstruct
//        public void init() {
//            dealData = this;
//        }
//
//        @Resource
//        com.ogawa.sleepstagetcpserver.dao.testMapper testMapper;
//
//        @Resource
//        com.ogawa.sleepstagetcpserver.model.monitorInfo monitorInfo;
//
//        @Resource
//        com.ogawa.sleepstagetcpserver.model.oneSideInfo oneSideInfo;
//
//        public void addSleepLog(String mac, Integer sleepState, String mes) {
//            testMapper.addSleepLog(mac, sleepState, mes);
//        }
//
//        public void sendLeftMessage(String id, Integer heart, Integer breath, Integer state, String deviceNum) {
//            monitorInfo.setId(id);
//            if (deviceNum.equals("03")) {
//                oneSideInfo.setHeart(heart);
//                oneSideInfo.setBreath(breath);
//                oneSideInfo.setState(state);
//                monitorInfo.setLeftInfo(oneSideInfo);
//                monitorInfo.setRightInfo(null);
//            }
//            String mes = GsonUtil.bean2Json2(monitorInfo);
//            log.info("sendOneMessage :{}", mes);
//            webSocketServer.sendOneMessage(id, mes);
//        }
//
//        public void sendRightMessage(String id, Integer heart, Integer breath, Integer state, String deviceNum) {
//            monitorInfo.setId(id);
//            if (deviceNum.equals("04")) {
//                oneSideInfo.setHeart(heart);
//                oneSideInfo.setBreath(breath);
//                oneSideInfo.setState(state);
//                monitorInfo.setRightInfo(oneSideInfo);
//                monitorInfo.setLeftInfo(null);
//            }
//            String mes = GsonUtil.bean2Json2(monitorInfo);
//            log.info("sendOneMessage :{}", mes);
//            webSocketServer.sendOneMessage(id, mes);
//        }
//
//        @Resource
//        private RestTemplate restTemplate;
//
//        public Object getSleepStageResult(String data) {
//            String url = "http://127.0.0.1:5000/predict";
//            HttpHeaders headers = new HttpHeaders();
//            MediaType type = MediaType.parseMediaType("application/json; charset=UTF-8");
//            headers.setContentType(MediaType.APPLICATION_JSON);
//            headers.setContentType(type);
//            headers.add("Accept", MediaType.APPLICATION_JSON.toString());
//            Map<String, String> param = new HashMap<>();
//            param.put("rrdata", data);
//            HttpEntity<String> formEntity = new HttpEntity<>(new Gson().toJson(param), headers);
//            return restTemplate.postForObject(url, formEntity, String.class);
//        }
//
//        @Resource
//        private RedisTemplate<String, Object> redisTemplate;
//
//        public Object getByK(String key) {
//            return key == null ? null : redisTemplate.opsForValue().get(key);
//        }
//
//        public void setByKV(String key, String value) {
//            redisTemplate.opsForValue().set(key, value);
//        }
//    }
//
//    @Override
//    public void channelActive(ChannelHandlerContext ctx) throws Exception {
//        System.out.println("channel active");
//        logger.info("客户端ip地址：{}", ipAndPortGet(ctx));
//
//        //InetSocketAddress insocket = (InetSocketAddress) ctx.channel().remoteAddress();
//        //String channelId = ctx.channel().id().asLongText();
////        if (!CHANNEL_MAP.containsKey(channelId)) {
////            CHANNEL_MAP.put(channelId, ctx);
////            log.info("新的连接加入了：[{}]", channelId);
////        }
////        String id = ctx.channel().id().asLongText();
////        if (!ChannelMap.getChannelMap().containsKey(id)) {
////            ChannelMap.getChannelMap().put(id, ctx.channel());
////            log.info("新的连接加入了：[{}]", id);
////        }
//        super.channelActive(ctx);
//    }
//
//    @Override
//    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
//        System.out.println("channel InActive \n");
//
//        //String channelId = ctx.channel().id().asLongText();
////        if (CHANNEL_MAP.containsKey(channelId)) {
////            //删除连接
////            CHANNEL_MAP.remove(channelId);
////            log.info("连接已断开：[{}]", channelId);
////            //log.info("xxxxxxx：[{}]", CHANNEL_MAP);
////        }
//        removeCtx(ctx);
//        super.channelInactive(ctx);
//    }
//
//    /**
//     * 设备接入连接时处理
//     *
//     * @param ctx
//     */
//    @Override
//    public void handlerAdded(ChannelHandlerContext ctx) {
//        log.info("有新的连接：[{}]", ctx.channel().id().asLongText());
//
//        String id = ctx.channel().id().asLongText();
//        if (!ChannelMap.getChannelMap().containsKey(id)) {
//            //ChannelMap.getChannelMap().put(id, ctx.channel());
//            log.info("新的连接加入了：[{}]", id);
//
//            // 将客户端ID作为自定义属性加入到channel中，方便随时channel中获取用户ID
//            //AttributeKey<String> key = AttributeKey.valueOf("id");
//            //ctx.channel().attr(key).setIfAbsent(id);
//        }
//    }
//
//    public String ipGet(ChannelHandlerContext ctx) {
//        InetSocketAddress ipSocket = (InetSocketAddress) ctx.channel().remoteAddress();
//        return ipSocket.getAddress().getHostAddress();
//    }
//
//    public String ipAndPortGet(ChannelHandlerContext ctx) {
//        return ctx.channel().remoteAddress().toString();
//    }
//
//    /**
//     * 设备下线处理
//     *
//     * @param ctx
//     */
//    @Override
//    public void handlerRemoved(ChannelHandlerContext ctx) {
//        // map中移除channel
//        removeCtx(ctx);
//        log.info("设备下线了:{} ChannelSize: {}", ctx.channel().id().asLongText(), ChannelMap.getChannelSize());
//    }
//
//    private void removeId(ChannelHandlerContext ctx) {
//        AttributeKey<String> key = AttributeKey.valueOf("id");
//        // 获取channel中id
//        String id = ctx.channel().attr(key).get();
//        // map移除channel
//        ChannelMap.getChannelMap().remove(id);
//    }
//
//    private void removeCtx(ChannelHandlerContext ctx) {
//        for (String key : ChannelMap.getChannelMap().keySet()) {
//            if (ChannelMap.getChannelMap().get(key).equals(ctx.channel())) {
//                ChannelMap.getChannelMap().remove(key);
//                log.info("设备下线 key : {}", key);
//            }
//        }
//    }
//
//    public void pushMsg(String msg, String id) {
//        // 客户端ID
//        Channel channel = ChannelMap.getChannel(id);
//        if (null == channel) {
//            throw new RuntimeException("客户端已离线");
//        }
//        channel.writeAndFlush(msg);
//    }
//
////    /**
////     * 消息是否是16进制的字符串
////     */
////    public boolean isByteStr(String str) {
////        boolean isMatch = false;
////        if (isBlank(str)) {
////            System.out.println(String.format("消息是否是16进制的字符串: %s", false));
////        } else {
////            isMatch = str.matches("-?[0-9a-fA-F]+");
////            System.out.println(String.format("消息是否是16进制的字符串: %s", isMatch));
////        }
////        return isMatch;
////    }
//
//    /**
//     * TYPE_NB的设备识别码，是ascii码转字符串的
//     * 设备识别码为 35 个字节，移动设备识别码15 个字节加SIM卡 ID20 个字节
//     */
////    public String getDeviceNumber(String str) {
////        StringBuilder result = new StringBuilder();
////        for (int index = 0; index < str.length(); index += 2) {
////            int a = Integer.valueOf(str.substring(index, index + 2), 16);
////            result.append((char) (a));
////        }
////        return result.toString();
////    }
//    public static String receiveHexToString(byte[] by) {
//        try {
//            String str = bytes2Str(by);
//            if (str != null) {
//                str = str.toUpperCase();
//            }
//            return str;
//        } catch (Exception ex) {
//            ex.printStackTrace();
//            System.out.println("接收字节数据并转为16进制字符串异常");
//        }
//        return null;
//    }
//
//    public static String bytes2Str(byte[] src) {
//        StringBuilder stringBuilder = new StringBuilder("");
//        if (src == null || src.length <= 0) {
//            return null;
//        }
//        for (byte b : src) {
//            int v = b & 0xFF;
//            String hv = Integer.toHexString(v);
//            if (hv.length() < 2) {
//                stringBuilder.append(0);
//            }
//            stringBuilder.append(hv);
//        }
//        return stringBuilder.toString();
//    }
//
//    /**
//     * 累加帧头 0xFF 0xFF 后至校验位前的所有数据,然后取反加一
//     * 例：现有数据 0x06 0x07 0x01，累加等于0x0E
//     * 0000 1110 按位取反 1111 0001 加一 1111 0010 等于 0xF2
//     * 其检验码值为0xF2
//     * 发送数据帧为 0xFF 0xFF 0x06 0x07 0x01 0xF2
//     */
////    public boolean checkData(String msg) {
////        boolean checkDataResult = false;
////        if (msg != null && msg.length() > 6) {
////            String doMsg = msg.substring(4, msg.length() - 2);
////            String checkMsg = msg.substring(msg.length() - 2);
////            int total = 0;
////            for (int index = 0; index < doMsg.length(); index += 2) {
////                int a = Integer.valueOf(doMsg.substring(index, index + 2), 16);
////                total += a;
////            }
////
////            if (total > 0) {
////                String d = Integer.toBinaryString(total);
////                if (total > 255) {
////                    //取最低8位
////                    total = Integer.parseInt(d.substring(d.length() - 8), 2);
////                }
////                checkDataResult = Integer.parseInt(bitwiseNegationBinaryString(fixLength(Integer.toBinaryString(total))), 2) + 1 == Integer.valueOf(checkMsg, 16);
////            }
////        }
////        System.out.println(String.format("checkDataResult: %s", checkDataResult));
////        return checkDataResult;
////    }
//
//    /**
//     * 对二进制原码字符串按位取反
//     */
////    public String bitwiseNegationBinaryString(String binaryStr) {
////        StringBuilder result = new StringBuilder();
////        for (int i = 0; i < binaryStr.length(); i++) {
////            if ("0".equals(binaryStr.substring(i, i + 1))) {
////                result.append("1");
////            } else {
////                result.append("0");
////            }
////        }
////        return result.toString();
////    }
//
//    /**
//     * 补齐除了符号位之外的位数,8位
//     */
////    public String fixLength(String binary) {
////        int max = 8;
////        int length = binary.length();
////        if (length < max) {
////            StringBuilder binaryBuilder = new StringBuilder(binary);
////            for (; length < max; length++) {
////                binaryBuilder.insert(0, 0);
////            }
////            binary = binaryBuilder.toString();
////        }
////        return binary;
////    }
//
//    private static final ConcurrentHashMap<String, Long> concurrentHashMap = new ConcurrentHashMap<>();
//
//    @Override
//    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
////        if (evt instanceof IdleStateEvent) {
////            IdleStateEvent event = (IdleStateEvent) evt;
////            if (event.state().equals(IdleState.READER_IDLE)) {
////                // String channelId = ctx.channel().id().asLongText();
////                // CHANNEL_MAP.remove(channelId);
////                // 心跳包丢失，10秒没有收到客户端心跳 (断开连接)
////                ctx.channel().close().sync();
////                removeId(ctx);
////                System.out.println("已与 " + ctx.channel().remoteAddress() + " 断开连接");
////            }
////        }
//
//        // 判断事件是否是IdleStateEvent
//        if (evt instanceof IdleStateEvent) {
//            IdleStateEvent idleStateHandler = (IdleStateEvent) evt;
//            IdleState state = idleStateHandler.state();
//            String evtState = null;
//            String key = ctx.channel().id().asLongText();
//            Long count = concurrentHashMap.getOrDefault(key, 0L);
//            switch (state) {
//                case READER_IDLE:
//                    evtState = "读空闲";
//                    break;
//                case WRITER_IDLE:
//                    evtState = "写空闲";
//                    break;
//                case ALL_IDLE:
//                    evtState = "读写空闲";
//                    count++;
//                    break;
//                default:
//                    break;
//            }
//
//            // 空闲计数达1次, 不进行测试连接是否正常，直接断开
////            if (count > 0L) {
////                logger.info("evtState:{} count:{}", evtState, count);
//////                ctx.writeAndFlush("测试客户端是否能接收信息")
//////                        // 发送失败时关闭通道, 在或者可以在达到空闲多少次后, 进行关闭通道
//////                        .addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
////                concurrentHashMap.remove(key);
////                String ip = ipGet(ctx);
////                //验证ip是否在白名单中,只连接不发消息的，都加入黑名单
////                boolean isMatch = Boolean.TRUE.equals(RedisUtil.redis.opsForSet().isMember("whitelist:ip", ip));
////                if (!isMatch) {
////                    RedisUtil.redis.opsForSet().add("blacklist:ip", ipGet(ctx));
////                }
////                ctx.close();
////                return;
////            }
////            concurrentHashMap.put(key, count);
//        } else {
//            // 事件不是一个 IdleStateEvent 的话，就将它传递给下一个处理程序
//            super.userEventTriggered(ctx, evt);
//        }
//    }
//
//    /**
//     * 处理异常
//     */
//    @Override
//    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
//        logger.info("{} ! IP: {}", cause.getMessage(), ipGet(ctx));
//        // map中移除channel
//        removeCtx(ctx);
//        ctx.close();
//    }
//
////    public String decryptMsg(String decryptedStr) {
////        //解密，将除起始数据(0xFF 0xFF)外的每一个字节与 0x69 进行异或运算
////        StringBuilder result = new StringBuilder();
////        decryptedStr = formatMsg(decryptedStr);
////        //log.info("待解密msg: {}", decryptedStr);
////        if ((decryptedStr.length() & 1) == 0) {
////            result.append("FFFF");
////            //跳过FFFF标志位,两位两位即每一个字节地解密
////            for (int index = 4; index < decryptedStr.length(); index += 2) {
////                int a = Integer.valueOf(decryptedStr.substring(index, index + 2), 16);
////                result.append(org.apache.commons.lang3.StringUtils.leftPad(Integer.toHexString(a ^ 0X69).toUpperCase(), 2, '0'));
////            }
////            //result,解密结果
////            logger.info("已解密msg: {}", result);
////        }
////        return result.toString();
////    }
//
//    //格式化msg
////    public String formatMsg(String msg) {
////        //去除空格
////        msg = org.apache.commons.lang3.StringUtils.remove(msg, " ");
////        //去除换行
////        msg = org.apache.commons.lang3.StringUtils.remove(msg, "\n");
////        //去除0x
////        msg = org.apache.commons.lang3.StringUtils.remove(msg, "0x");
////        return msg;
////    }
//
//    /**
//     * M_M	数据类型：八位十六进制（低5位为BCD码格式）
//     * 数值说明：记忆数据-月（含扩展数据，用第7、6、5位表示）
//     * 第7位：心律不齐标志位（0：无  1：有）
//     * 第6位：同步标志位（0：本次测量数据 1：同步记忆数据）
//     * 第5位：用户组（0：用户一  1：用户二）
//     * 例：该次记忆测量时间为7月，有心律不齐，为同步数据，用户为二，则该值0xA7
//     * IHB 心律不齐(Irregular Heart Beat)
//     */
////    public BodyTempLog dealMm(String mm, BodyTempLog req) {
////        String dealMm = hexStr2BinaryStr(mm);
////        req.setIHB("1".equals(dealMm.substring(0, 1)));
////        req.setSync("1".equals(dealMm.substring(1, 2)));
////        req.setUserGroup("1".equals(dealMm.substring(2, 3)));
////        req.setMM(Integer.parseInt(dealMm.substring(3, 8), 2));
////        return req;
////    }
//    public String hexStr2BinaryStr(String hexString) {
//        if (hexString == null || "".equals(hexString)) {
//            return null;
//        }
//        StringBuilder sb = new StringBuilder();
//        for (int i = 0; i < hexString.length(); i++) {
//            String indexStr = hexString.substring(i, i + 1);
//            StringBuilder binaryStr = new StringBuilder(Integer.toBinaryString(Integer.parseInt(indexStr, 16)));
//            while (binaryStr.length() < 4) {
//                binaryStr.insert(0, "0");
//            }
//            sb.append(binaryStr);
//        }
//        return sb.toString();
//    }
//
//    /**
//     * @param longStr  长字符串
//     * @param shortStr 子字符串
//     * @return 判断str1中包含str2的包含个数
//     */
//    public static int countStr(String longStr, String shortStr) {
////        如果确定传入的字符串不为空，可以把下面这个判断去掉，提高执行效率
////        if(longStr == null || mixStr == null || "".equals(longStr.trim()) || "".equals(mixStr.trim()) ){
////             return 0;
////        }
//        int count = 0;
//        int index = 0;
//        while ((index = longStr.indexOf(shortStr, index)) != -1) {
//            index = index + shortStr.length();
//            count++;
//        }
//        return count;
//    }
//
//    /**
//     * bodyState:1离床、2在床、3体动
//     */
//    public void bodyMoveDeal(String sn, String bodyState) {
//        bodyState = bodyState.substring(1, 2);
//        if (bodyState.equals("1")) {
//            DealData.dealData.setByKV(sn + "-isSleep", "F");
//        } else {
//            String bodyMove = (String) DealData.dealData.getByK(sn + "-bodyMove");
//            log.info("bodyMoveRds：[{}]", bodyMove);
//            if (bodyMove == null) {
//                bodyMove = bodyState;
//            } else {
//                if (bodyMove.length() < 60) {
//                    bodyMove = bodyMove + bodyState;
//                } else {
//                    bodyMove = bodyMove.substring(1) + bodyState;
//                }
//            }
//            DealData.dealData.setByKV(sn + "-bodyMove", bodyMove);
//            if (countStr(bodyMove, "3") > 40) {
//                DealData.dealData.setByKV(sn + "-isSleep", "F");
//            }
//        }
//    }
//}
