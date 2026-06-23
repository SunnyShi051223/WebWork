package com.lab.mapper;

import com.lab.entity.LabEquipment;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface LabEquipmentMapper {

    /**
     * 多表联合查询设备列表（手写SQL，联合设备表+实验室表）
     */
    List<LabEquipment> searchWithRoom(@Param("equipName") String equipName,
                                       @Param("equipNo") String equipNo,
                                       @Param("roomId") Long roomId,
                                       @Param("status") Integer status);

    LabEquipment findById(@Param("id") Long id);

    LabEquipment findByEquipNo(@Param("equipNo") String equipNo);

    /**
     * 查询同基础编号的设备列表
     */
    List<LabEquipment> findByBaseNo(@Param("baseNo") String baseNo);

    /**
     * 查询同基础编号的最大实例序号
     */
    Integer findMaxInstanceNo(@Param("baseNo") String baseNo);

    int insert(LabEquipment equipment);

    /**
     * 批量插入设备实例
     */
    int batchInsert(@Param("list") List<LabEquipment> list);

    int update(LabEquipment equipment);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);

    /**
     * 统计各实验室设备使用率（手写SQL聚合统计）
     */
    List<Map<String, Object>> statisticsByRoom(@Param("startTime") String startTime,
                                                @Param("endTime") String endTime);

    /**
     * 统计各设备月度使用时长（手写SQL聚合统计）
     */
    List<Map<String, Object>> statisticsUsageHours(@Param("month") String month);

    /**
     * 统计各实验室月度使用时长汇总（手写SQL聚合统计）
     */
    List<Map<String, Object>> statisticsRoomUsageHours(@Param("month") String month);
}
