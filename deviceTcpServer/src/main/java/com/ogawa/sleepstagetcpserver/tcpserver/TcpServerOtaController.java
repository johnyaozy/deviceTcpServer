package com.ogawa.sleepstagetcpserver.tcpserver;

import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author yaozhenyang
 * @fileName WebSocketController
 * @createTime 2023-04-11 16:19
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/ota")
public class TcpServerOtaController {
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    String theFileName = "stm32f411ccu6_heartrate_8MHz_R.bin";

    @RequestMapping(value = "/deviceVersion", method = RequestMethod.GET)
    public Object deviceVersion(@RequestParam("sn") String sn) {
        Map<String, Object> re = new HashMap<>();
        if (isDeviceOffline(sn)) {
            log.info("-theChannelMac-sn {} ,deviceVersion:离线", sn);
            re.put("status", 0);
            re.put("version", redisTemplate.opsForHash().get("SLEEP_DEVICE_VERSION", sn));
            return re;
        }
        int deviceOtaStatus = 0;
        if (redisTemplate.opsForHash().get(theFileName + "-deviceOtaStatus", sn) != null) {
            deviceOtaStatus = Integer.parseInt(String.valueOf(Objects.requireNonNull(redisTemplate.opsForHash().get(theFileName + "-deviceOtaStatus", sn))));
        }
        if (deviceOtaStatus == 2) {
            log.info("-theChannelMac-sn {} ,deviceVersion:升级中 {}", sn, redisTemplate.opsForValue().get(theFileName + "-upgradeTaskTimeOut-" + sn));
            if (redisTemplate.opsForValue().get(theFileName + "-upgradeTaskTimeOut-" + sn) != null) {
                re.put("status", 2);
            } else {
                re.put("status", 0);
                redisTemplate.opsForHash().put(theFileName + "-deviceOtaStatus", sn, "0");
            }
            re.put("version", redisTemplate.opsForHash().get("SLEEP_DEVICE_VERSION", sn));
            return re;
        }

        String result = sendToDevice(sn, "03020201F1");
        try {
            Thread.sleep(1000);
        } catch (Exception e) {
            e.printStackTrace();
        }
        log.info("-theChannelMac-sn {} ,deviceVersion:result {}", sn, result);
        if (result.equals("success")) {
            log.info("-theChannelMac-sn {} ,deviceVersion:在线", sn);
            if (redisTemplate.opsForHash().get(theFileName + "-deviceOtaStatus", sn) != null) {
                deviceOtaStatus = Integer.parseInt(String.valueOf(Objects.requireNonNull(redisTemplate.opsForHash().get(theFileName + "-deviceOtaStatus", sn))));
            }
        }
        re.put("status", deviceOtaStatus != 1 ? 0 : 1);
        re.put("version", redisTemplate.opsForHash().get("SLEEP_DEVICE_VERSION", sn));
        return re;
    }

    @RequestMapping(value = "/deviceStatus", method = RequestMethod.GET)
    public Object deviceOtaStatus(@RequestParam("sn") String sn) {
        Map<String, Object> re = new HashMap<>();
        if (isDeviceOffline(sn)) {
            log.info("-theChannelMac-sn {} ,deviceStatus:离线失败", sn);
            re.put("status", 4);
            return re;
        }

        if (IsKeyExist("upgradeTaskBefore-" + sn) && !IsKeyExist("upgradeTaskBeforeTimeOut-" + sn)) {
            log.info("-theChannelMac-sn {} ,deviceStatus:开始超时失败", sn);
            re.put("status", 4);
            return re;
        }

        int deviceOtaStatus = 0;
        if (redisTemplate.opsForHash().get(theFileName + "-deviceOtaStatus", sn) != null) {
            deviceOtaStatus = Integer.parseInt(String.valueOf(Objects.requireNonNull(redisTemplate.opsForHash().get(theFileName + "-deviceOtaStatus", sn))));
        }
        if (deviceOtaStatus == 2) {
            if (redisTemplate.opsForValue().get(theFileName + "-upgradeTaskTimeOut-" + sn) == null) {
                log.info("-theChannelMac-sn {} ,deviceStatus:超时失败", sn);
                re.put("status", 4);
                redisTemplate.opsForHash().put(theFileName + "-deviceOtaStatus", sn, "4");
            } else {
                re.put("status", 2);
            }
            return re;
        }
        re.put("status", (deviceOtaStatus == 3 || deviceOtaStatus == 4) ? deviceOtaStatus : 2);
//        if (redisTemplate.opsForHash().get(theFileName, "0") == null) {
//            String filePath = "E:\\weixinfile\\WeChat Files\\wxid_ba2acsq5mgkd21\\FileStorage\\File\\2023-08\\" + theFileName;
//            //String filePath = "/home/deploy/sleepstagetcpserver/sleepstagetcpserver5001/" + theFileName;
//            //字节数组
//            byte[] buf = new byte[128]; //一次读取128个字节
//            List<String> bufList = new ArrayList<>();
//            int readLen;
//            FileInputStream fileInputStream = null;
//            int lastBackLength = 0;
//            try {
//                //创建FileInputStream对象，用于读取文件
//                fileInputStream = new FileInputStream(filePath);
//                getFileSizeStr(fileInputStream.available(), theFileName);
//                //fileInputStream.read(byte[] b)方法
//                //从该输入流读取最多b.length字节的数据到字节数组中。此方法将阻塞，直到某些输入可用。
//                //如果返回-1,表示读取完毕
//                //如果读取正常，返回实际读取的字节数。
//                //如果最后一次读取的字节数，不够128个，则返回实际的字节数。如果够的话，每次最多只能读取128个
//                while ((readLen = fileInputStream.read(buf)) != -1) {
//                    //转16进制字符串
//                    String data = CheckSum8Util.receiveHexToString(buf);
//                    //只会有一包小于128，最后一包
//                    if (readLen < 128 && data != null && data.length() > readLen * 2) {
//                        data = data.substring(0, readLen * 2);
//                        data = String.format("%" + (-256) + "s", data).replace(" ", "0");//截取读取的部分，后续右侧补充空格，空格替换为0
//                        lastBackLength = readLen;
//                    }
//                    bufList.add(data);
//                }
//            } catch (IOException e) {
//                e.printStackTrace();
//            } finally {
//                //关闭文件流释放资源
//                try {
//                    if (fileInputStream != null) {
//                        fileInputStream.close();
//                    }
//                } catch (IOException e) {
//                    e.printStackTrace();
//                }
//            }
//            //记录bin包的总的包数
//            redisTemplate.opsForValue().set(theFileName + "-binNum", CheckSum8Util.IntToHexStr(bufList.size(), 4, true, true));
//            //每条信息包含的bin文件的包长度Uint16_t，即4位字符
//            String length = CheckSum8Util.IntToHexStr(128, 4, true, true);
//            int sum = 0;
//            String fileCheckSumStr;
//            for (int ii = 0; ii < bufList.size(); ii++) {
//                //计算文件校验和
//                String src = bufList.get(ii);
//
//                String index = CheckSum8Util.IntToHexStr(ii, 4, true, true);
//                if (ii == bufList.size() - 1) {
//                    length = CheckSum8Util.IntToHexStr(lastBackLength, 4, true, true);
//                }
//                String cmd = "03020201F3" + index + length + bufList.get(ii);
//                cmd = doFormatCmd(cmd);
//                log.info("-theChannelMac-sn {} ,cmd:{}", sn, cmd);
//                redisTemplate.opsForHash().put(theFileName, String.valueOf(ii), cmd);
//
//                for (int iii = 0; iii < src.length() / 2; iii++) {
//                    sum += Long.parseLong(src.substring(iii * 2, iii * 2 + 2), 16);
//                }
//                if (ii == bufList.size() - 1) {
//                    //计算文件校验和
//                    int low8Bits = sum & 0xFF;// 按位'与'运算符 & 来取得一个16进制数的低8位
//                    if (low8Bits < 16) {
//                        fileCheckSumStr = "0" + Integer.toHexString(low8Bits).toUpperCase();
//                    } else {
//                        fileCheckSumStr = Integer.toHexString(low8Bits).toUpperCase();
//                    }
//                    log.info("-theChannelMac-sn {} ,fileCheckSumStr:{}", sn, fileCheckSumStr);
//                    redisTemplate.opsForValue().set(theFileName + "-fileCheckSumStr", fileCheckSumStr);
//                }
//            }
//        }
        return re;
    }

    @Data
    static class DeviceUpgradeRequest {
        private String sn;
        private String theFileName;
    }

    @RequestMapping(value = "/deviceUpgrade", method = RequestMethod.POST)
    public String deviceUpgrade(@RequestBody DeviceUpgradeRequest req) {
        String sn = req.getSn();
        log.info("-theChannelMac-sn {} ,deviceUpgrade", sn);
        if (isDeviceOffline(sn)) {
            return "Device Null";
        }
        int deviceOtaStatus = 0;
        if (redisTemplate.opsForHash().get(req.getTheFileName() + "-deviceOtaStatus", sn) != null) {
            deviceOtaStatus = Integer.parseInt(String.valueOf(Objects.requireNonNull(redisTemplate.opsForHash().get(req.getTheFileName() + "-deviceOtaStatus", sn))));
        }
        if (deviceOtaStatus == 0) {
            return "Device Not Upgradeable";
        }
        if (deviceOtaStatus == 2) {
            return "Device Upgrading";
        }
        if (deviceOtaStatus == 3) {
            return "Device Upgrade succeeded";
        }
        if (deviceOtaStatus == 4) {
            return "Device Upgrade failed";
        }
        String result = "";
        if (deviceOtaStatus == 1) {
            String binNumHexStr = (String) redisTemplate.opsForValue().get(req.getTheFileName() + "-binNum");
            if (binNumHexStr != null && !binNumHexStr.isEmpty()) {
                result = sendToDevice(req.getSn(), "03020201F2" + binNumHexStr);
                redisTemplate.opsForValue().set("upgradeTaskBefore-" + req.getSn(), "1");
                redisTemplate.opsForValue().set("upgradeTaskBeforeTimeOut-" + req.getSn(), "1", 30, TimeUnit.SECONDS);
                try {
                    Thread.sleep(1000);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return result;
    }

    public Boolean IsKeyExist(String key) {
        return redisTemplate.hasKey(key);
    }

    public Boolean isDeviceOffline(String sn) {
        String deviceOnline = String.valueOf(redisTemplate.opsForHash().get("deviceOnline", sn));
        if (deviceOnline == null) {
            return Boolean.TRUE;
        } else {
            return "0".equals(deviceOnline);
        }
    }

    public String sendToDevice(String sn, String cmd) {
        cmd = doFormatCmd(cmd);
        Channel channel = ChannelMap.getChannelById(sn.substring(0, 12));
        log.info("-theChannelMac-sendToDevice sn {} ,channel:{}  channel != null: {}", sn, channel, channel != null);
        if (channel != null) {
            log.info("-theChannelMac- cmd {}", cmd);
            ByteBuf buf = Unpooled.buffer();//netty需要用ByteBuf传输
            buf.writeBytes(CheckSum8Util.hexString2Bytes(cmd));//对接需要16进制转byte，写人ByteBuf
            channel.writeAndFlush(buf);
            //ChannelMap.getChannel(sn).writeAndFlush(buf);
            return "success";
        } else {
            redisTemplate.opsForHash().put(theFileName + "-deviceOtaStatus", sn, "0");
            return "Device Null";
        }
    }

    public String doFormatCmd(String cmd) {
        String checkSum = CheckSum8Util.getCheckSum(cmd);
        return "7E" + CheckSum8Util.doReplace(cmd + checkSum) + "7E";
    }

    public void getFileSizeStr(int fileInputStreamSize, String fileName) {
        //bin文件字节数转16进制的字符串
        String fileSizeHexStr = CheckSum8Util.IntToHexStr(fileInputStreamSize, 8, true, true);
        redisTemplate.opsForValue().set(fileName + "-fileSizeHexStr", fileSizeHexStr);
    }

//    @Resource
//    private WebSocketServer webSocketServer;


//    /**
//     * 连接数
//     */
//    @RequestMapping(value = "/getwssize", method = RequestMethod.GET)
//    public String getwssize() {
//        String s = "";
//        try {
//            s = webSocketServer.getwssize();
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "FAIL";
//        }
//        return s;
//    }
//
//    /**
//     * 模拟数据发送
//     */
//    @RequestMapping(value = "/sendTestMessage", method = RequestMethod.GET)
//    public String sendTestMessage(String message) {
//        try {
//            webSocketServer.sendAllMessage(message);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "FAIL";
//        }
//        return "success";
//    }
//
//    /**
//     * 模拟数据发送
//     */
//    @RequestMapping(value = "/sendTestMessageToOne", method = RequestMethod.GET)
//    public String sendTestMessageToOne(String userId, String message) {
//        try {
//            webSocketServer.sendOneMessage(userId, message);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "FAIL";
//        }
//        return "success";
//    }
//
//
////    /**
////     * 模拟数据发送
////     */
////    @RequestMapping(value = "/sendMoreMessage", method = RequestMethod.GET)
////    public String sendMoreMessage(String userId, String message) {
////        try {
////            webSocketServer.sendMoreMessage(userId, message);
////        } catch (Exception e) {
////            e.printStackTrace();
////            return "FAIL";
////        }
////        return "success";
////    }
//
//    /**
//     * 两种发送模式：
//     * 1.根据远程客户端ip端口发送消息
//     * 2.根据用户id发送消息
//     * <p>
//     * 目前版本使用方式1比较完善，已经实现客户端断开连接从map中删除该连接，第2种方式还没实现断开连接删除；按照需求可以两种方式结合一下。
//     */
//    @RequestMapping(value = "/sendMessageToSleepDevice", method = RequestMethod.GET)
//    public void sendMessageToSleepDevice(@RequestParam("msg") String msg, @RequestParam("sn") String sn) {
////        System.out.println(Server.remoteAddressMap.size());
////        System.out.println(Server.userIdMap.size());
//
//        System.out.println("msg => " + msg);
//        System.out.println("sn => " + sn);
//
//        // 1.根据客户端ip地址发送，发送消息到“/192.168.52.1:59807”客户端
////        String address = "/127.0.0.1:64408";
////        if (Server.remoteAddressMap.containsKey(address)) {
////            Server.remoteAddressMap.get(address).writeAndFlush(msg);
////        }
//
//        // 2.给用户id为1的客户端发送消息
//        if (sn != null) {
//            System.out.println("match => " + ChannelMap.getChannelMap().containsKey(sn));
//            System.out.println("match => " + ChannelMap.getChannelMap());
//            if (ChannelMap.getChannelMap().containsKey(sn)) {
//                ChannelMap.getChannel(sn).writeAndFlush(Unpooled.copiedBuffer(msg, CharsetUtil.UTF_8));
//            }
//        }
//    }
//
//    @RequestMapping(value = "/sendMessageChangeServer", method = RequestMethod.GET)
//    public String sendMessageChangeServer(@RequestParam("domainName") String domain, @RequestParam("port") String port, @RequestParam("sn") String sn) {
//        System.out.println("sn => " + sn);
//        System.out.println("domain => " + domain);
//        System.out.println("port => " + port);
//
//        if (sn != null) {
//            System.out.println("match => " + ChannelMap.getChannelMap().containsKey(sn));
//            if (ChannelMap.getChannelMap().containsKey(sn)) {
//                String mess = getChangeMsg(domain, port);
//                System.out.println("send => " + mess);
//                //String f1 = "7E010201012122696f742e6573707265737369662e636e222c38303030000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000AB7E";
//
//                ByteBuf buf = Unpooled.buffer();//netty需要用ByteBuf传输
//                buf.writeBytes(hexString2Bytes(mess));//对接需要16进制转byte，写人ByteBuf
//                ChannelMap.getChannel(sn).writeAndFlush(buf);
//                return "success";
//            }
//        }
//        return "fail";
//    }
//
//    /**
//     * 把16进制字符串转换成字节数组
//     *
//     * @param src src
//     * @return byte[]
//     */
//    public byte[] hexString2Bytes(String src) {
//        if (src != null) {
//            int len = src.length() / 2;
//            byte[] ret = new byte[len];
//            for (int i = 0; i < len; i++) {
//                ret[i] = Integer.valueOf(src.substring(i * 2, i * 2 + 2), 16).byteValue();
//            }
//            return ret;
//        }
//        return null;
//    }
//
//    //@Test
//    public void test20230517() {
//        //System.out.println(Arrays.toString(hexStringToByte("FF")));
////        int a = 255;
////        byte b = (byte) a; // 结果 b 的值为 -1；
////        int c = b;  // 结果 c 的值为 -1；
//        //System.out.println(Byte.toUnsignedInt(b));
//        String f1 = "7E010201012122696f742e6573707265737369662e636e222c38303030000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000AB7E";
//        System.out.println(Arrays.toString(hexString2Bytes(f1)));
//        System.out.println(Arrays.toString(hexString2Bytes("AB")));
//        System.out.println(Arrays.toString(hexString2Bytes("80")));
//    }
//
//
//    /**
//     * 字符串转换成为16进制字符串(⽆需Unicode编码)
//     *
//     * @param str String
//     * @return String
//     */
//    public static String str2HexStr(String str) {
//        char[] chars = "0123456789ABCDEF".toCharArray();
//        StringBuilder sb = new StringBuilder();
//        byte[] bs = str.getBytes();
//        int bit;
//        for (byte b : bs) {
//            bit = (b & 0x0f0) >> 4;
//            sb.append(chars[bit]);
//            bit = b & 0x0f;
//            sb.append(chars[bit]);
//        }
//        return sb.toString().trim();
//    }
//
//    //@Test
//    public void test20230516() {
//        String msg = "\"iot.espressif.cn\",8000";
//        //String msg = "�";
//    }
//
//    //拼接出消息
//    public String getChangeMsg(String domain, String port) {
//        String result = "";
//
//        domain = str2HexStr("\"" + domain + "\"," + port);
//        String compensateStr = compensateStr(domain.length());
//        domain = "0102010121" + domain;
//
//        int ss = 0x00;
//        for (int i = 0; i * 2 + 2 <= domain.length(); i++) {
//            ss = ss + Integer.parseInt(domain.substring(i * 2, i * 2 + 2), 16);
//        }
//        BigInteger bigInteger = new BigInteger(Integer.toString(ss));
//        String checksumFull = bigInteger.toString(16);
//        String checksum = checksumFull.substring(checksumFull.length() - 2).toUpperCase();
//
//        result = "7E" + domain + compensateStr + checksum + "7E";
//        return result;
//    }
//
//    public String compensateStr(int length) {
//        StringBuilder sb = new StringBuilder();
//        while (length < 256) {
//            sb.append("00");
//            length = length + 2;
//        }
//        return sb.toString();
//    }

    //    @RequestMapping(value = "/testTimeTask", method = RequestMethod.GET)
//    public Object testTimeTask(@RequestParam("sn") String sn) {
//        if ("haha1".equals(sn)) {
//            CheckSum8Util.testTimeTask("ss");
//            return "1";
//        }
//        if ("haha2".equals(sn)) {
//            CheckSum8Util.shutdownTestTimeTask();
//            return "2";
//        }
//        return "0";
//    }


//    @RequestMapping(value = "/testHash", method = RequestMethod.GET)
//    public Object testTimeTask(@RequestParam("sn") String sn) {
//        return "0".equals(redisTemplate.opsForHash().get("deviceOnline", sn));
//    }


    //刷新bin包的命令
    @RequestMapping(value = "/flushBinCmd", method = RequestMethod.GET)
    public String flushBinCmd(@RequestParam("sn") String sn, @RequestParam("theFileName") String theFileName, @RequestParam("filePath") String filePath) throws IOException {
        if ("ogawaFlush".equals(sn)) {
            //String filePath = "E:\\weixinfile\\WeChat Files\\wxid_ba2acsq5mgkd21\\FileStorage\\File\\2023-08\\" + theFileName;
            if (filePath == null || filePath.isEmpty()) {
                filePath = "/home/deploy/sleepstagetcpserver/sleepstagetcpserver5001/" + theFileName;
            } else {
                filePath = filePath + theFileName;
            }
            //log.info("flushBinCmd: filePath:{},theFileName:{}", filePath, theFileName);
            //字节数组
            byte[] buf = new byte[128]; //一次读取128个字节
            List<String> bufList = new ArrayList<>();
            int readLen;
            FileInputStream fileInputStream = null;
            int lastBackLength = 0;
            try {
                //创建FileInputStream对象，用于读取文件
                fileInputStream = new FileInputStream(filePath);
                getFileSizeStr(fileInputStream.available(), theFileName);
                //fileInputStream.read(byte[] b)方法
                //从该输入流读取最多b.length字节的数据到字节数组中。此方法将阻塞，直到某些输入可用。
                //如果返回-1,表示读取完毕
                //如果读取正常，返回实际读取的字节数。
                //如果最后一次读取的字节数，不够128个，则返回实际的字节数。如果够的话，每次最多只能读取128个
                while ((readLen = fileInputStream.read(buf)) != -1) {
                    //转16进制字符串
                    String data = CheckSum8Util.receiveHexToString(buf);
                    //只会有一包小于128，最后一包
                    if (readLen < 128 && data != null && data.length() > readLen * 2) {
                        data = data.substring(0, readLen * 2);
                        data = String.format("%" + (-256) + "s", data).replace(" ", "0");//截取读取的部分，后续右侧补充空格，空格替换为0
                        lastBackLength = readLen;
                    }
                    bufList.add(data);
                }
            } catch (IOException e) {
                throw e;
                //e.printStackTrace();
            } finally {
                //关闭文件流释放资源
                try {
                    if (fileInputStream != null) {
                        fileInputStream.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            //记录bin包的总的包数
            redisTemplate.opsForValue().set(theFileName + "-binNum", CheckSum8Util.IntToHexStr(bufList.size(), 4, true, true));
            //每条信息包含的bin文件的包长度Uint16_t，即4位字符
            String length = CheckSum8Util.IntToHexStr(128, 4, true, true);
            int sum = 0;
            String fileCheckSumStr;
            for (int ii = 0; ii < bufList.size(); ii++) {
                //计算文件校验和
                String src = bufList.get(ii);

                String index = CheckSum8Util.IntToHexStr(ii, 4, true, true);
                if (ii == bufList.size() - 1) {
                    length = CheckSum8Util.IntToHexStr(lastBackLength, 4, true, true);
                }
                String cmd = "03020201F3" + index + length + bufList.get(ii);
                cmd = doFormatCmd(cmd);
                log.info("-theChannelMac- ,cmd:{}", cmd);
                redisTemplate.opsForHash().put(theFileName, String.valueOf(ii), cmd);

                for (int iii = 0; iii < src.length() / 2; iii++) {
                    sum += Long.parseLong(src.substring(iii * 2, iii * 2 + 2), 16);
                }
                if (ii == bufList.size() - 1) {
                    //计算文件校验和
                    int low8Bits = sum & 0xFF;// 按位'与'运算符 & 来取得一个16进制数的低8位
                    if (low8Bits < 16) {
                        fileCheckSumStr = "0" + Integer.toHexString(low8Bits).toUpperCase();
                    } else {
                        fileCheckSumStr = Integer.toHexString(low8Bits).toUpperCase();
                    }
                    log.info("-theChannelMac-,fileCheckSumStr:{}", fileCheckSumStr);
                    redisTemplate.opsForValue().set(theFileName + "-fileCheckSumStr", fileCheckSumStr);
                }
            }
        }
        return "";
    }


//    @RequestMapping(value = "/deviceUpgradeTest", method = RequestMethod.POST)
//    public String deviceUpgradeTest(@RequestBody DeviceUpgradeRequest req) {
//        String binNumHexStr = (String) redisTemplate.opsForValue().get(theFileName + "-binNum");
//        String result = "";
//        if (binNumHexStr != null && !binNumHexStr.isEmpty()) {
//            result = sendToDevice(req.getSn(), "03020201F2" + binNumHexStr);
//            log.info("-theChannelMac-sn {} ,deviceStatus:升级过程中再发送升级命令", req.getSn());
//            try {
//                Thread.sleep(1000);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//        return result;
//    }
//
//    @RequestMapping(value = "/deviceVersionTest", method = RequestMethod.GET)
//    public Object deviceVersionTest(@RequestParam("sn") String sn) {
//        Map<String, Object> re = new HashMap<>();
//        String result = sendToDevice(sn, "03020201F1");
//        try {
//            Thread.sleep(1000);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        log.info("-theChannelMac-sn {} ,升级中重新查询-deviceVersion:result {}", sn, result);
//
//        re.put("status",1);
//        re.put("version", redisTemplate.opsForHash().get("SLEEP_DEVICE_VERSION", sn));
//        return re;
//    }
}
