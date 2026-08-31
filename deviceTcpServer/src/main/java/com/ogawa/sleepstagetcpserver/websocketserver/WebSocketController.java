package com.ogawa.sleepstagetcpserver.websocketserver;

import com.ogawa.sleepstagetcpserver.tcpserver.ChannelMap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.CharsetUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * @author yaozhenyang
 * @fileName WebSocketController
 * @createTime 2023-04-11 16:19
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/websocket")
public class WebSocketController {
    @Resource
    private WebSocketServer webSocketServer;


    /**
     * 连接数
     */
    @RequestMapping(value = "/getwssize", method = RequestMethod.GET)
    public String getwssize() {
        String s;
        try {
            s = webSocketServer.getwssize();
        } catch (Exception e) {
            e.printStackTrace();
            return "FAIL";
        }
        return s;
    }

    /**
     * 模拟数据发送
     */
    @RequestMapping(value = "/sendTestMessage", method = RequestMethod.GET)
    public String sendTestMessage(String message) {
        try {
            webSocketServer.sendAllMessage(message);
        } catch (Exception e) {
            e.printStackTrace();
            return "FAIL";
        }
        return "success";
    }

    /**
     * 模拟数据发送
     */
    @RequestMapping(value = "/sendTestMessageToOne", method = RequestMethod.GET)
    public String sendTestMessageToOne(String userId, String message) {
        try {
            webSocketServer.sendOneMessage(userId, message);
        } catch (Exception e) {
            e.printStackTrace();
            return "FAIL";
        }
        return "success";
    }


//    /**
//     * 模拟数据发送
//     */
//    @RequestMapping(value = "/sendMoreMessage", method = RequestMethod.GET)
//    public String sendMoreMessage(String userId, String message) {
//        try {
//            webSocketServer.sendMoreMessage(userId, message);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "FAIL";
//        }
//        return "success";
//    }

    /**
     * 两种发送模式：
     * 1.根据远程客户端ip端口发送消息
     * 2.根据用户id发送消息
     * <p>
     * 目前版本使用方式1比较完善，已经实现客户端断开连接从map中删除该连接，第2种方式还没实现断开连接删除；按照需求可以两种方式结合一下。
     */
    @RequestMapping(value = "/sendMessageToSleepDevice", method = RequestMethod.GET)
    public void sendMessageToSleepDevice(@RequestParam("msg") String msg, @RequestParam("sn") String sn) {
//        System.out.println(Server.remoteAddressMap.size());
//        System.out.println(Server.userIdMap.size());

        System.out.println("msg => " + msg);
        System.out.println("sn => " + sn);

        // 1.根据客户端ip地址发送，发送消息到“/192.168.52.1:59807”客户端
//        String address = "/127.0.0.1:64408";
//        if (Server.remoteAddressMap.containsKey(address)) {
//            Server.remoteAddressMap.get(address).writeAndFlush(msg);
//        }

        // 2.给用户id为1的客户端发送消息
        if (sn != null) {
            System.out.println("match => " + ChannelMap.getChannelMap().containsKey(sn));
            System.out.println("match => " + ChannelMap.getChannelMap());
            if (ChannelMap.getChannelMap().containsKey(sn)) {
                //ChannelMap.getChannel(sn).writeAndFlush(Unpooled.copiedBuffer(msg, CharsetUtil.UTF_8));
                ChannelMap.getChannel(sn).writeAndFlush(Unpooled.copiedBuffer(hexString2Bytes(msg)));
            }
        }
    }

    @RequestMapping(value = "/sendMessageChangeServer", method = RequestMethod.GET)
    public String sendMessageChangeServer(@RequestParam("domainName") String domain, @RequestParam("port") String port, @RequestParam("sn") String sn) {
        System.out.println("sn => " + sn);
        System.out.println("domain => " + domain);
        System.out.println("port => " + port);

        if (sn != null) {
            System.out.println("match => " + ChannelMap.getChannelMap().containsKey(sn));
            if (ChannelMap.getChannelMap().containsKey(sn)) {
                String mess = getChangeMsg(domain, port);
                System.out.println("send => " + mess);
                //String f1 = "7E010201012122696f742e6573707265737369662e636e222c38303030000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000AB7E";

                ByteBuf buf = Unpooled.buffer();//netty需要用ByteBuf传输
                buf.writeBytes(hexString2Bytes(mess));//对接需要16进制转byte，写人ByteBuf
                ChannelMap.getChannel(sn).writeAndFlush(buf);
                return "success";
            }
        }
        return "fail";
    }

    /**
     * 把16进制字符串转换成字节数组
     *
     * @param src src
     * @return byte[]
     */
    public byte[] hexString2Bytes(String src) {
        if (src != null) {
            int len = src.length() / 2;
            byte[] ret = new byte[len];
            for (int i = 0; i < len; i++) {
                ret[i] = Integer.valueOf(src.substring(i * 2, i * 2 + 2), 16).byteValue();
            }
            return ret;
        }
        return null;
    }

    //@Test
    public void test20230517() {
        //System.out.println(Arrays.toString(hexStringToByte("FF")));
//        int a = 255;
//        byte b = (byte) a; // 结果 b 的值为 -1；
//        int c = b;  // 结果 c 的值为 -1；
        //System.out.println(Byte.toUnsignedInt(b));
        String f1 = "7E010201012122696f742e6573707265737369662e636e222c38303030000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000AB7E";
        System.out.println(Arrays.toString(hexString2Bytes(f1)));
        System.out.println(Arrays.toString(hexString2Bytes("AB")));
        System.out.println(Arrays.toString(hexString2Bytes("80")));
    }


    /**
     * 字符串转换成为16进制字符串(⽆需Unicode编码)
     *
     * @param str String
     * @return String
     */
    public static String str2HexStr(String str) {
        char[] chars = "0123456789ABCDEF".toCharArray();
        StringBuilder sb = new StringBuilder();
        byte[] bs = str.getBytes();
        int bit;
        for (byte b : bs) {
            bit = (b & 0x0f0) >> 4;
            sb.append(chars[bit]);
            bit = b & 0x0f;
            sb.append(chars[bit]);
        }
        return sb.toString().trim();
    }

    //@Test
    public void test20230516() {
        String msg = "\"iot.espressif.cn\",8000";
        //String msg = "�";
    }

    //拼接出消息
    public String getChangeMsg(String domain, String port) {
        String result = "";

        domain = str2HexStr("\"" + domain + "\"," + port);
        String compensateStr = compensateStr(domain.length());
        domain = "0102010121" + domain;

        int ss = 0x00;
        for (int i = 0; i * 2 + 2 <= domain.length(); i++) {
            ss = ss + Integer.parseInt(domain.substring(i * 2, i * 2 + 2), 16);
        }
        BigInteger bigInteger = new BigInteger(Integer.toString(ss));
        String checksumFull = bigInteger.toString(16);
        String checksum = checksumFull.substring(checksumFull.length() - 2).toUpperCase();

        result = "7E" + domain + compensateStr + checksum + "7E";
        return result;
    }

    public String compensateStr(int length) {
        StringBuilder sb = new StringBuilder();
        while (length < 256) {
            sb.append("00");
            length = length + 2;
        }
        return sb.toString();
    }
}
