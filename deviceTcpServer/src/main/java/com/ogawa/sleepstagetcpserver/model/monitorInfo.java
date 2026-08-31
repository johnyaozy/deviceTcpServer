package com.ogawa.sleepstagetcpserver.model;

import lombok.Data;
import org.springframework.stereotype.Component;

/**
 * @author yaozhenyang
 * @fileName monitorInfo
 * @createTime 2023-05-12 16:04
 * @email yzy.tao@ogawatech.com.cn
 * @describe 无感监测信息
 */
@Component
@Data
public class monitorInfo {
    /**
     * 识别标志，mac（大写）+03（代表左设备）/04（代表右设备）
     */
    private String id;
    private oneSideInfo leftInfo;
    private oneSideInfo rightInfo;
}
