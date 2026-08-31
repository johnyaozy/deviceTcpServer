package com.ogawa.sleepstagetcpserver.util;

import com.google.common.util.concurrent.SimpleTimeLimiter;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;
import java.util.concurrent.*;

/**
 * @author yaozhenyang
 * @fileName CheckSum8Util
 * @createTime 2023-08-18 14:43
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
public class CheckSum8Util {
    /**
     * 生成校验码
     * 错误：不包含头尾7E，未替换掉5E为5E5D和7E为5E7D的消息，累加取低八位
     * 使用未转义的消息计算
     */
    public static String getCheckSum(String src) {
        if (src != null && src.length() > 0 && src.length() % 2 == 0) {
            int sum = 0;
            int len = src.length() / 2;
            for (int i = 0; i < len; i++) {
                sum += Long.parseLong(src.substring(i * 2, i * 2 + 2), 16);
            }
            int low8Bits = sum & 0xFF;// 按位'与'运算符 & 来取得一个16进制数的低8位
            if (low8Bits < 16) {
                return "0" + Integer.toHexString(low8Bits).toUpperCase();
            }
            return Integer.toHexString(low8Bits).toUpperCase();
        }
        return null;
    }

    /**
     * 如果校验码、源地
     * 址、目标地址、命令类型以及用户数据字段中出现 0x7E，则用 0x5E 和 0x7D 表示，如果出
     * 现 0x5E，则用 0x5E 和 0x5D 表示。
     */
    public static StringBuffer doReplace(String src) {
        if (src != null && src.length() % 2 == 0 && src.length() > 2) {
            StringBuilder sb = new StringBuilder(src);
            StringBuffer NewSb = new StringBuffer();
            for (int i = 0; i < sb.length(); i = i + 2) {
                if (sb.substring(i, i + 2).equals("5E")) {
                    NewSb.append("5E5D");
                } else {
                    if (sb.substring(i, i + 2).equals("7E")) {
                        NewSb.append("5E7D");
                    } else {
                        NewSb.append(sb.substring(i, i + 2));
                    }
                }
            }
            return NewSb;
        } else {
            return null;
        }
    }

    public static byte[] hexString2Bytes(String src) {
        int le = src.length() / 2;
        byte[] ret = new byte[le];
        for (int i = 0; i < le; i++) {
            ret[i] = Integer.valueOf(src.substring(i * 2, i * 2 + 2), 16).byteValue();
        }
        return ret;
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
            System.out.println("接收字节数据并转为16进制字符串异常");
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

    public static String readFile(File file, Charset encoding) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] bytes = new byte[(int) file.length()];
            int offset = 0;
            while (offset < bytes.length) {
                int result = fis.read(bytes, offset, bytes.length - offset);
                if (result == -1) {
                    break;
                }
                offset += result;
            }
            return new String(bytes, encoding);
        }
    }

    /**
     * 数字转16进制字符串
     * num要转的数
     * resultSize结果的长度,一字节八位等于两位字符串
     * Big-endian，Little-endian大端小端
     * isUpperCase是否大写
     **/
    public static String IntToHexStr(int num, int resultSize, boolean isLittleEndian, boolean isUpperCase) {
        String result = Integer.toHexString(num);
        result = String.format("%" + (resultSize) + "s", result).replace(" ", "0");//左侧补充空格到resultSize位，空格替换为0
        if (isLittleEndian) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i * 2 < resultSize; i++) {
                s.append(result, resultSize - i * 2 - 2, resultSize - i * 2);
            }
            result = s.toString();
        }
        if (isUpperCase) {
            return result.toUpperCase();
        } else {
            return result.toLowerCase();
        }
    }

//    public static void timeOutReSendBin() {
//        ExecutorService executorService = Executors.newFixedThreadPool(1);
//        SimpleTimeLimiter stl = new SimpleTimeLimiter(executorService);
//        String result = null;
//        try {
//            result = stl.callWithTimeout(new Callable<String>() {
//                @Override
//                public String call() throws Exception {
//                    return null;
//                }
//            }, 5, TimeUnit.SECONDS, true);
//            System.out.println("正常：" + result);
//        } catch (Exception e) {
//            System.out.println("超时：" + result);
//        } finally {
//            executorService.shutdown();
//        }
//    }


    public static void testTimeTask(String sn) {
//        CustomThreadFactory c = new CustomThreadFactory();
//        Runnable task = () -> System.out.println("Task executed at " + System.currentTimeMillis());
//        ScheduledExecutorService executor = (ScheduledExecutorService) c.newThreadAndSetName(task, sn);
//        executor.schedule(task, 30, TimeUnit.SECONDS);

        ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);

//        Runnable task = new Runnable() {
//            public void run() {
//                System.out.println("Task executed at " + System.currentTimeMillis());
//            }
//        };
        Thread task = new Thread() {
            public void run() {
                System.out.println("Task executed at " + System.currentTimeMillis());
            }
        };

        executor.schedule(task, 20, TimeUnit.SECONDS);
        executor.shutdownNow();

        System.out.println("Task executed is " + executor);
        //ScheduledExecutorMap.addExecutor("yzy-test20230901",executor);
        //ScheduledExecutorMap.getScheduledExecutorMap().put("yzy-test20230901",executor);
        ScheduledExecutorMap.getRunnableMap().put("yzy-test20230901", task);

        System.out.println("Task is " + task);
    }

    public static void shutdownTestTimeTask() {
//        ScheduledExecutorMap.getExecutor("yzy-test20230901").shutdown();
        //ScheduledExecutorMap.getScheduledExecutorMap().get("yzy-test20230901").shutdown();
        ScheduledExecutorMap.getRunnableMap().get("yzy-test20230901").interrupt();
    }

    //在Java中，ScheduledExecutorService并没有提供直接命名和存取的接口。不过，您可以将其保存在一个静态变量中，并使用一个唯一的名称进行标识。例如：
    //使用上述代码，您可以为每个ScheduledExecutorService指定一个唯一的名称，并将其添加到Map中。然后，您可以使用该名称从Map中获取和删除ScheduledExecutorService。请注意，此示例中的Map仅用于存储和检索ScheduledExecutorService，并不提供任何线程安全措施。如果您需要在多线程环境中使用此代码，请考虑使用线程安全的Map实现，例如ConcurrentHashMap。

    /**
     * 解析消息，生成时间同步响应的消息
     **/
    public static String getTimeSyncReply(String sourceAddress, String targetAddress, String deviceType, String localCode) {
        String timeSyncReply = sourceAddress + targetAddress + deviceType + "23" + getDeviceLocalTime(localCode);
        //发送给设备的消息的校验码必须使用未转义掉7E的原消息计算校验和,最后再统一转义掉7E
        return "7E" + doReplace(timeSyncReply + getCheckSum(timeSyncReply)) + "7E";
    }

    /**
     * 向算法板查询版本号的命令
     **/
    public static String getCommandOfSUANFA(String deviceType) {
        String timeSyncReply = "03" + "02" + deviceType + "F1";
        String checkSum = getCheckSum(timeSyncReply);
        return "7E" + doReplace(timeSyncReply + checkSum) + "7E";
    }

    //获取设备当地时间的时间戳，小端模式
    public static String getDeviceLocalTime(String localCode) {

        String stampStr = "";
        ZoneId zoneId;
        if (localCode != null && !localCode.isEmpty()) {
            zoneId = ZoneId.of(localCode);
        } else {
            zoneId = ZoneId.systemDefault();
        }

        ZonedDateTime zdt = ZonedDateTime.now(zoneId);
        long timestampInSeconds = zdt.toEpochSecond();

        String stamp = Long.toHexString(timestampInSeconds);//十六进制

        String code0 = stamp.substring(0, 2);
        String code1 = stamp.substring(2, 4);
        String code2 = stamp.substring(4, 6);
        String code3 = stamp.substring(6, 8);

        stampStr = (code3 + code2 + code1 + code0).toUpperCase();

        return stampStr;
    }

    //时间戳，小端模式转LocalDateTime
    public static LocalDateTime geCreateTimeByStampStr(String stampStr) {
        if (stampStr != null && stampStr.length() == 8) {
            String code0 = stampStr.substring(0, 2);
            String code1 = stampStr.substring(2, 4);
            String code2 = stampStr.substring(4, 6);
            String code3 = stampStr.substring(6, 8);
            stampStr = (code3 + code2 + code1 + code0).toUpperCase();
            long stampLong = Long.parseLong(stampStr, 16);
            Instant instant = Instant.ofEpochSecond(stampLong);
            ZoneId zone = ZoneId.systemDefault();
            return LocalDateTime.ofInstant(instant, zone);
        } else {
            return null;
        }
    }

    //hexStringToAscii方法接受一个16进制的字符串，并返回一个ASCII字符串。它通过每次取两个字符（代表一个字节），将其转换为整数（使用Integer.parseInt(str, 16)），然后将其强制转换为char类型来工作的。这样，你就得到了相应的ASCII字符。
    //
    //注意：确保你的16进制字符串的长度是偶数，否则在解析时可能会遇到问题。此外，这个简单的示例没有处理任何可能的异常，如无效的16进制字符。在实际应用中，你可能需要添加适当的错误处理。
    public static String hexStringToAscii(String hex) {
        if (hex != null && hex.length() > 0 && hex.length() % 2 == 0) {
            StringBuilder output = new StringBuilder();
            for (int i = 0; i < hex.length(); i += 2) {
                String str = hex.substring(i, i + 2);
                try {
                    output.append((char) Integer.parseInt(str, 16));
                } catch (Exception e) {
                    return null;
                }
            }
            return output.toString();
        } else {
            return null;
        }
    }

    //根据时区代码获取对应的时间
    public static LocalDateTime getLocalDateTimeByLocalCode(String localCode) {
        ZoneId zoneId;
        if (localCode != null && !localCode.isEmpty()) {
            zoneId = ZoneId.of(localCode);
        } else {
            zoneId = ZoneId.systemDefault();
        }
        // 设置时区代码，例如 "Asia/Shanghai"
        // String timeZoneId = "Asia/Jayapura";
        //String timeZoneId = "Asia/Jakarta";

        // 获取当前系统时间并转换为指定时区的ZonedDateTime
        //ZonedDateTime zonedDateTime = ZonedDateTime.now().withZoneSameInstant(ZoneId.of(timeZoneId));
        ZonedDateTime zonedDateTime = ZonedDateTime.now().withZoneSameInstant(zoneId);

        // 如果你只需要日期和时间（不包括时区信息），可以转换为LocalDateTime
        //LocalDateTime localDateTime = zonedDateTime.toLocalDateTime();

        // 输出结果
//        System.out.println("指定时区的当前时间: " + ZonedDateTime.now());
//        System.out.println("转换为LocalDateTime: " + localDateTime);

        return zonedDateTime.toLocalDateTime();

    }

    //将原消息添加校验码后转义后添加7E头尾
    public static String getPackageMes(String str) {
        str = str.replace(" ", "").toUpperCase(Locale.ROOT);
        return "7E" + doReplace(str + getCheckSum(str)) + "7E";
    }

    /**
     * 将小端序的四个字节16进制字符串转换为浮点数。
     *
     * @param hexString 小端序的四个字节16进制字符串，不区分大小写
     * @return 对应的浮点数
     */
    public static float hexStringToFloatLittleEndian(String hexString) {
        if (hexString == null || hexString.length() != 8) {
            //System.out.println("输入的十六进制字符串必须为8个字符长");
            //throw new IllegalArgumentException("输入的十六进制字符串必须为8个字符长");
            return 0;
        } else {
            byte[] bytes = new byte[4];
            for (int i = 0; i < 4; i++) {
                // 每两位十六进制字符转换为一个字节
                int index = i * 2;
                int digit = Integer.parseInt(hexString.substring(index, index + 2), 16);
                bytes[i] = (byte) (digit & 0xFF);
            }
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            buffer.order(ByteOrder.LITTLE_ENDIAN); // 设置为小端序
            return buffer.getFloat(); // 从ByteBuffer中读取浮点数
        }
    }


}
