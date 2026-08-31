package com.ogawa.sleepstagetcpserver.model;

import lombok.Data;

/**
 * @author yaozhenyang
 * @fileName deviceInfo
 * @createTime 2024-08-13 18:08
 * @email yzy.tao@ogawatech.com.cn
 * @describe 设备状态信息
 */
@Data
public class deviceInfo {
    //设备序列号
    //private String sn;
    //是否在线
    private String online;
    //工作状态:
    //0：待机
    //1：开机
    //2：复位（把所有气囊放平）
    //3：AI智能检测（通过支撑气囊检测智能推荐床垫软硬）
    private String workStatus;

    //床垫软硬:
    //bit3-bit0:主软硬气囊档位：1-10，0：未配置
    //bit7-bit4:副软硬气囊档位：1-10，0：未配置
    private String hardness;

    //按摩模式:
    //0：OFF
    //1：晨起舒活
    //2：舒缓助眠
    //3：律动解压
    //4：牵引拉伸
    private String massageMode;

    //剩余按摩时间:0-30分钟
    private String remainingMassageTime;

    //支撑气囊剩余时间
    //0-180分钟
    //特殊的：=199表示不定时
    private String remainingAirbagTime;

    //加热：0：OFF，1：弱，2：中，3：强
    private String heat;

}
