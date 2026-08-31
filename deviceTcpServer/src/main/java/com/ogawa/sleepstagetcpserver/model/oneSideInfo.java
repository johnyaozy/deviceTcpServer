package com.ogawa.sleepstagetcpserver.model;

import lombok.Data;
import org.springframework.stereotype.Component;

/**
 * @author yaozhenyang
 * @fileName rightSideInfo
 * @createTime 2023-05-20 16:07
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@Component
@Data
public class oneSideInfo {
    /**
     * 当前心率，次/分
     */
    private Integer heart;

    /**
     * 当前呼吸率，次/分
     */
    private Integer breath;

    /**
     * 状态：1：离床 2：在床 3：体动
     */
    private Integer state;
}
