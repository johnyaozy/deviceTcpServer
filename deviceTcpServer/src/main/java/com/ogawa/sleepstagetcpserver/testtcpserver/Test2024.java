//package com.ogawa.sleepstagetcpserver.testtcpserver;
//
//import com.ogawa.sleepstagetcpserver.tcpserver.SleepStageHandler;
//import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.jupiter.api.Test;
//
//import java.time.*;
//import java.time.format.DateTimeFormatter;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Set;
//
///**
// * @author yaozhenyang
// * @fileName Test2024
// * @createTime 2024-02-24 9:24
// * @email yzy.tao@ogawatech.com.cn
// * @describe
// */
//@Slf4j
//public class Test2024 {
//    @Test
//    public void test202402240924() {
//        long stampLong = 1708727232L;
//        log.info("06 mes stampLong 1 :{}", stampLong);
//        Instant instant = Instant.ofEpochSecond(stampLong);
//        ZoneId zone = ZoneId.systemDefault();
//        log.info("06 mes LocalDateTime 1 :{}", LocalDateTime.ofInstant(instant, zone));
//
//
////        long timestamp = System.currentTimeMillis(); // 获取当前的时间戳
////
////        Instant instant = Instant.ofEpochMilli(timestamp); // 创建Instant对象
////        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()); // 根据系统默认时区进行转换
////
////        System.out.println("Timestamp: " + timestamp);
////        System.out.println("Converted to LocalDateTime: " + localDateTime);
//    }
//
//
//    public void test202403141715() {
//        //String replaceReceiveStr = "TX-CJ-HW-V99.99.99_20240314|WGJC-V2.0.2_20240205";
////        String replaceReceiveStr = "TX-CJ-HW-V99.99.99_20240314";
////        String theVersionOfTX1 = replaceReceiveStr.substring(replaceReceiveStr.indexOf("-V") + 2, replaceReceiveStr.indexOf("_"));
////        String theVersionOfTX2 = "";
////        if (replaceReceiveStr.contains("|")) {
////            theVersionOfTX2 = "-" + replaceReceiveStr.substring(replaceReceiveStr.lastIndexOf("-V") + 2, replaceReceiveStr.lastIndexOf("_"));
////        }
////        System.out.println(theVersionOfTX1 + theVersionOfTX2);
//        //System.out.println(LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
//        //System.out.println(CheckSum8Util.hexStringToAscii("ni"));
//
//        String replaceReceiveStr = "7E02010000234831B786FA6E54582D434A2D48572D56312E312E355F50524F544F2D56312E352E355F323032343033313800000000000000000000004C7E";
////        System.out.println(replaceReceiveStr.length());
////        replaceReceiveStr=replaceReceiveStr.substring(24, 120).replace("00", "");
////        System.out.println(replaceReceiveStr);
////        System.out.println(CheckSum8Util.hexStringToAscii(replaceReceiveStr));
//
//        String theVersionOfTX = CheckSum8Util.hexStringToAscii(replaceReceiveStr.substring(24, 120).replace("00", ""));
//        Integer numVh = replaceReceiveStr.indexOf("-V");
//        Integer numVe = replaceReceiveStr.indexOf("_");
//        String version = theVersionOfTX.substring(numVh + 2, numVe);
//        System.out.println(version);
//    }
//
//    @Test
//    public void test202403190909() {
////        String replaceReceiveStr = "7E02030000F157474A432D56322E302E305F32303233313030350000000000000000000000007E7E";
////        String sfVersion = CheckSum8Util.hexStringToAscii(replaceReceiveStr.substring(12, replaceReceiveStr.length() - 4).replace("00", ""));
////        System.out.println(sfVersion);
////        String txVersion = "TX-CD-HW-V1.1.5_PROTO-V1.5.5_20240318";
////        int a = replaceReceiveStr.indexOf("-V") + 2;
////        System.out.println(a);
////        String version = txVersion.substring(txVersion.indexOf("-V") + 2, txVersion.indexOf("_"))
////                + "-" + sfVersion.substring(sfVersion.lastIndexOf("-V") + 2, sfVersion.lastIndexOf("_"));
////
////        System.out.println(version);
//        //log.info("{}", 10041L == 10041);
//        LocalDateTime localDateTime = LocalDateTime.now();
//        Set<String> availableZoneIds = ZoneId.getAvailableZoneIds();
//
//        for (String zoneId : availableZoneIds) {
//            ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.of(zoneId));
//            System.out.println(zoneId + ": " + zonedDateTime);
//        }
//    }
//
//    @Test
//    public void test202404191637() {
//        Map<String, Object> attributes = new HashMap<>();
//        Long userId = 1L;
//        String sn = "1";
//        attributes.put("uid", userId + "_" + sn);
//        attributes.put("uid", userId + "_" + sn);
//        System.out.println(attributes);
//        log.info("attributes:{}",attributes);
//    }
//
//    class ttt {
//        String a;
//    }
//    @Test
//    public void test202404201458() {
//        ttt t = null;
//        log.info("attributes:{}",t);
//        t = new ttt();
//        log.info("attributes:{}",t);
//    }
//}
