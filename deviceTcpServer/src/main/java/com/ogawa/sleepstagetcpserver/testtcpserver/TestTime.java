//package com.ogawa.sleepstagetcpserver.testtcpserver;
//
//import com.ogawa.sleepstagetcpserver.model.cmdMes;
//import com.ogawa.sleepstagetcpserver.tcpserver.ChannelAuthHandler;
//import com.ogawa.sleepstagetcpserver.tcpserver.ChannelMap;
//import com.ogawa.sleepstagetcpserver.tcpserver.SleepStageHandler;
//import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
//import com.ogawa.sleepstagetcpserver.util.GsonUtil;
//import io.netty.buffer.ByteBuf;
//import io.netty.buffer.Unpooled;
//import io.netty.channel.Channel;
//import io.netty.channel.ChannelHandlerContext;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.jupiter.api.Test;
//
//import java.time.*;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//import java.util.stream.Collectors;
//
///**
// * @author yaozhenyang
// * @fileName TestTime
// * @createTime 2023-10-21 16:10
// * @email yzy.tao@ogawatech.com.cn
// * @describe
// */
//@Slf4j
//public class TestTime {
//    private static Map<String, List<TimeDTO>> segmentTime(List<TimeDTO> list, int segment) {
//
//        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH");
//        return list.stream()
//                .collect(Collectors.groupingBy(r -> r.getCreateTime().withMinute(r.getCreateTime().getMinute() / segment).format(dtf)));
//    }
//
//
//    public static void main(String[] args) {
//        //String mes = "{\"sn\":\"4831B786FA6E\",\"cmd\":\"0302030111FFFFFFFF0500050008C6C7\"}";
////        String mes = "4831B786FA6E-0302030111FFFFFFFF0500050008C6C7";
////
////        String sn = mes.split("-")[0];
////        String cmd = mes.split("-")[1];
////        log.info("sn: {} -sendCmdToDevice- cmd {}", sn, cmd);
////        log.info("sn: {} -sendCmdToDevice- mes {}", sn, mes);
//
//
////        System.out.println(ZoneId.getAvailableZoneIds());
////        System.out.println(ZoneId.getAvailableZoneIds().size());
////
////        Set<String> zoneIds = ZoneId.getAvailableZoneIds(); // 获取所有时区ID列表
////
////
////            ZonedDateTime zdt = ZonedDateTime.now().withZoneSameInstant(ZoneId.of("Asia/Jayapura")); // 将日期时间转换到指定时区
////
////            System.out.println(zdt); // 打印转换后的日期时间
////            System.out.println(ZonedDateTime.now().withZoneSameInstant(ZoneId.of("Asia/Pontianak")));
////            System.out.println();
//
//
////        LocalDateTime localDateTime1 = LocalDateTime.parse("2019-09-26 04:00:35", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
////        LocalDateTime localDateTime2 = LocalDateTime.parse("2023-07-12 19:21:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
////        System.out.println(localDateTime1);
////        System.out.println(localDateTime2);
//
//        String localCode = "Asia/Jayapura";
//        LocalDateTime createTime = LocalDateTime.now();
//        if (localCode != null && !localCode.isEmpty()) {
//            try {
//                ZonedDateTime zdt = ZonedDateTime.now().withZoneSameInstant(ZoneId.of(localCode));
//                if (zdt != null) {
//                    createTime = zdt.toLocalDateTime();
//                }
//            } catch (Exception e) {
//
//            }
//        }
//        //Date date = Date.from(createTime.toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
//
//        //LocalDateTime localDateTime = LocalDateTime.parse("2019-11-15T13:15:30");
//        Instant instant = createTime.atZone(ZoneId.systemDefault()).toInstant();
//        Date date = Date.from(instant);
//
//
//        System.out.println(createTime);
//        System.out.println(date);
//
////        LocalDateTime start = LocalDateTime.of(2023, 7, 1, 0, 0); // 输入开始日期
////        LocalDateTime end = LocalDateTime.of(2023, 7, 2, 0, 0); // 输入结束日期
////        int a = 1;
////        for (LocalDateTime dateTime = start; dateTime.isBefore(end); dateTime = dateTime.plusMinutes(30)) {
////            System.out.println(dateTime);
////            System.out.println(a++);
////        }
//
////        ArrayList<TimeDTO> dtos = new ArrayList<>();
////        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
////        DateTimeFormatter dtf1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH");
////        dtos.add(new TimeDTO(1, LocalDateTime.now()));
////        dtos.add(new TimeDTO(2, LocalDateTime.parse("2023-01-01 01:01:01",dtf)));
////        dtos.add(new TimeDTO(3, LocalDateTime.parse("2023-01-01 02:01:01",dtf)));
////        dtos.add(new TimeDTO(4, LocalDateTime.parse("2023-01-01 02:10:01",dtf)));
////        dtos.add(new TimeDTO(5, LocalDateTime.parse("2023-01-05 02:10:01",dtf)));
////
////        Map<String,List<TimeDTO>> map = segmentTime(dtos,30);
////        for (Map.Entry<String, List<TimeDTO>> entry : map.entrySet()) {
////            List<TimeDTO> value = entry.getValue();
////            String time = entry.getKey();
////            LocalDateTime parse = LocalDateTime.parse(time, dtf1);
////            LocalDateTime start = parse.withHour(parse.getHour() * 2);
////            String ids = value.stream().map(TimeDTO::getId).map(String::valueOf).collect(Collectors.joining(","));
////            System.out.println("时间段:"+start+"至"+start.plusHours(2)+"；2小时内数据："+ids);
////        }
////        String ymd = "2023-07-11 14:40:35";
////        System.out.println(ymd.replace("-", "").substring(0, 8));
////
////        String str = "7e0203030110d4f98d1effd2627e";
////        String mac = str.substring(12, 24);
////        System.out.println(mac);
//
//        //String receiveStr = "7e0203030110d4f98d1effd2627e";
////        String receiveStr = "7e020303";
////        if (receiveStr != null) {
////            if (receiveStr.length() > 23) {
////                String mac = receiveStr.substring(12, 24);
////                log.info(" ---  receive msg --- :{},{},{}", mac, "无感模块-登录心跳包", receiveStr);
////                log.info(" ---  receive msg --- :{},{},{}", mac, "无感模块-登录成功", "yyy");
////            }else {
////                log.info(" ---  receive msg --- :登录失败,ip:{}", "xxx1");
////            }
////        } else {
////            log.info(" ---  receive msg --- :登录失败,ip:{}", "xxx2");
////        }
//    }
//
//
//    @Test
//    public void createMes() {
//        String str = "02030301234831B786FA6E";
//        StringBuffer s = CheckSum8Util.doReplace(str);
//        String checkSum = CheckSum8Util.getCheckSum(s.toString());
//        System.out.println("7E" + s + checkSum + "7E");
//    }
//
//    @Test
//    public void test202402221546() {
////        String localCode = "Asia/Jayapura";
////        LocalDateTime createTime = LocalDateTime.now();
////        try {
////            ZonedDateTime zdt = ZonedDateTime.now().withZoneSameInstant(ZoneId.of(localCode));
////            createTime = zdt.toLocalDateTime();
////        } catch (Exception ignored) {
////        }
////        createTime.toEpochSecond();
//
//
//        // 设置时区为东京
//        String zoneIdStr = "Asia/Tokyo";
//        ZoneId zoneId = ZoneId.of(zoneIdStr);
//        ZonedDateTime zdt = ZonedDateTime.now(zoneId);
//        long timestampInSeconds = zdt.toEpochSecond();
//        String s = String.valueOf(timestampInSeconds);
//
//
//        System.out.println(s);
//
//
//        long timestampInMillis = zdt.toInstant().toEpochMilli();
//        System.out.println("在时区 " + zoneIdStr + " 中的时间戳（秒）：" + timestampInSeconds);
//        System.out.println("在时区 " + zoneIdStr + " 中的时间戳（毫秒）：" + timestampInMillis);
//
//
//        String stamp = Long.toHexString(timestampInSeconds);//十六进制
//        System.out.println("16进制字符串：" + stamp);
//
//        String code0 = stamp.substring(0, 2);
//        String code1 = stamp.substring(2, 4);
//        String code2 = stamp.substring(4, 6);
//        String code3 = stamp.substring(6, 8);
//
//        System.out.println("小端 16进制字符串：" + (code3 + code2 + code1 + code0).toUpperCase());
//    }
//
//    @Test
//    public void test202403230927() {
////        String localCode = "";
////        ZoneId zoneId;
////        try {
////            zoneId = ZoneId.of(localCode);
////        } catch (Exception e) {
////            zoneId = ZoneId.systemDefault();
////        }
////        ZonedDateTime zdt = ZonedDateTime.now(zoneId);
////        log.info("zdt.toLocalDateTime :{}", zdt.toLocalDateTime());
////        log.info("LocalDateTime.now().toLocalDate() :{}", LocalDateTime.now().toLocalDate());
////        Instant now = Instant.now();
////        System.out.println("当前的UTC时间为: " + now);
////        // 设置时区，例如东京时区
////        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
////
////        // 将Instant与时区结合起来
////        ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(now, zoneId);
////
////        // 输出结果
////        System.out.println("Instant with timezone: " + zonedDateTime);
//
//        // 创建一个代表当前时间的Instant
//        Instant now = Instant.now();
//
//        // 设置24时区
//        ZoneId zoneId = ZoneId.of("Etc/UTC");
//
//        // 将Instant与时区结合，得到ZonedDateTime
//        ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(now, zoneId);
//
//        // 输出结果
//        System.out.println("ZonedDateTime: " + zonedDateTime);
//        System.out.println("ZonedDateTime: " + LocalDateTime.now().toString());
//
//    }
//
//
//    private String deviceHeartbeat(String receiveStr, ChannelHandlerContext ctx) {
//        //如果校验码、源地址、目标地址、命令类型以及用户数据字段中出现 0x7E，则用 0x5E 和 0x7D 表示，如果出现 0x5E，则用 0x5E 和 0x5D 表示。
//        String replaceReceiveStr = receiveStr.replaceAll("5E7D", "7E").replaceAll("5E5D", "5E");
//        String mac = replaceReceiveStr.substring(12, 24);
//        if (replaceReceiveStr.startsWith("10", 10)) {
//            log.info("xxxxx1:{}", mac);
//        }
//        //心跳包的命令码是03（床垫），10（床架）
//        if (replaceReceiveStr.startsWith("10", 10) || replaceReceiveStr.startsWith("03", 10)) {
//            if (!ChannelMap.getChannelMap().containsKey(mac)) {
//                if (true) {
//                    log.info("xxxxx2:{}", mac);
//                    //ChannelMap.getChannelMap().put(mac, ctx.channel());
//                    //SleepStageHandler.DealData.dealData.setMapByKV("deviceOnline", mac, "1");
//                    //logger.info("新的设备心跳连接：[{}], {}, {}", mac, ChannelMap.getChannelSize(), ctx.channel().id().asLongText());
//                }
//            }
//        }
//        return replaceReceiveStr;
//    }
//
//    @Test
//    public void test20245311417() {
//        String s = "7E0203040203ECDA3BBF0232FA6A5966010000267E";
//        deviceHeartbeat(s,null);
//    }
//}
//
