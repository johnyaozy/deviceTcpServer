package com.ogawa.sleepstagetcpserver.dao;

import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

/**
 * @author yaozhenyang
 * @fileName testMapper
 * @createTime 2023-04-11 18:36
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
public interface testMapper {

    @Insert("INSERT INTO `db_temi`.`sleep_log`(`mac`, `sleep_state`,`mes`, `create_time`) VALUES (#{mac}, #{sleepState},#{mes}, #{createTime});")
    void addSleepLog(@Param("mac") String mac, @Param("sleepState") Integer sleepState, @Param("mes") String mes, @Param("createTime") LocalDateTime createTime);

    @Insert("INSERT INTO `db_temi`.`sleep_stress_log`(`mac`, `stress`, `create_time`) VALUES (#{mac}, #{stress}, #{createTime});")
    void addStressLog(@Param("mac") String mac, @Param("stress") Integer stress, @Param("createTime") LocalDateTime createTime);

    @Select("select count(*) from `mc_device` where mac=#{mac}")
    boolean isLegalDeviceByMac(@Param("mac") String mac);

    @Select("SELECT local_code FROM `mc_device` WHERE mac = #{mac} limit 1")
    String getLocalCodeByMac(@Param("mac") String mac);

    @Update("UPDATE `mc_device` SET `update_date` = NOW(),`tx_version` = #{theVersionOfTX},`version` = #{version}  WHERE `mac` = #{mac};")
    void updateVersionOfTX(@Param("mac") String mac, @Param("theVersionOfTX") String theVersionOfTX, @Param("version") String version);

    @Update("UPDATE `mc_device` SET `update_date` = NOW(),`sf_version` = #{theVersionOfSF},`version` = #{version}  WHERE `mac` = #{mac};")
    void updateVersionOfSFAndVersion(@Param("mac") String mac, @Param("theVersionOfSF") String theVersionOfSF, @Param("version") String version);

    @Select("SELECT `tx_version` FROM `mc_device` WHERE mac = #{mac} limit 1")
    String getVersionOfTX(@Param("mac") String mac);

    @Insert("INSERT INTO `mc_snoring_log`(`sn`, `mes`, `create_date`, `user_id`) VALUES (#{sn}, #{mes}, #{createTime}, #{userId});")
    void addSnoringLog(@Param("sn") String sn, @Param("mes") String mes, @Param("createTime") LocalDateTime createTime, @Param("userId") Long userId);

    @Select("SELECT a.user_id FROM `mc_user_devices` a LEFT JOIN `mc_device` b ON a.device_id = b.id WHERE b.sn = #{sn} AND a.`is_delete` = 0 AND a.`share` = 0 LIMIT 1;")
    Long getUserIdBySn(@Param("sn") String sn);

    @Select("SELECT `local_code` FROM `mc_device` WHERE `sn` = #{sn} LIMIT 1")
    String getLocalCodeBySn(String sn);

    @Insert("INSERT INTO `mc_env_monitor_log`(`user_id`,`sn`,`temperature`,`humidity`,`create_date`) " +
            " VALUES (#{userId},#{sn},#{temperature},#{humidity},#{createTime});")
    void addEnvLog(String sn, Float temperature, Float humidity, LocalDateTime createTime, Long userId);

    @Select("SELECT `type` FROM `mc_device` WHERE `mac` = #{mac} LIMIT 1")
    String getTypeByMac(String mac);

    @Select("SELECT `sn` FROM `mc_device` WHERE `mac` = #{mac} LIMIT 1")
    String getSnByMacFromDB(String mac);

    @Select("SELECT `sn` FROM `mc_device` WHERE `mac` = #{mac} LIMIT 1")
    String getTrueSnByMac(String mac);

    @Insert("INSERT INTO `db_temi`.`sleep_log_new`(`mac`, `sleep_state`, `mes`,`cmd_code`, `create_time`) VALUES (#{mac}, #{sleepState},#{mes},#{cmdCode}, #{now});")
    void add07log(@Param("mac") String mac, @Param("sleepState") Integer sleepState, @Param("mes") String mes, @Param("cmdCode") String cmdCode,
                  @Param("now") LocalDateTime now);
}

