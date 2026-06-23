package com.lab.mapper;

import com.lab.entity.LabEquipment;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface LabEquipmentMapper {

    /**
     * 查询设备实例列表，联合设备种类表
     */
    List<LabEquipment> searchWithType(@Param("equipName") String equipName,
                                      @Param("typeCode") String typeCode,
                                      @Param("roomId") Long roomId,
                                      @Param("status") Integer status);

    /**
     * 根据ID查询设备实例
     */
    LabEquipment findById(@Param("id") Long id);

    /**
     * 查询某个种类的所有实例
     */
    List<LabEquipment> findByTypeId(@Param("typeId") Long typeId);

    /**
     * 查询某个种类下最大的实例序号
     */
    Integer findMaxInstanceNo(@Param("typeId") Long typeId);

    /**
     * 插入单个设备实例
     */
    int insert(LabEquipment equipment);

    /**
     * 批量插入设备实例
     */
    int batchInsert(@Param("list") List<LabEquipment> list);

    /**
     * 更新设备实例状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 删除设备实例
     */
    int deleteById(@Param("id") Long id);

    /**
     * 统计各实验室设备使用情况
     */
    List<Map<String, Object>> statisticsByRoom(@Param("startTime") String startTime,
                                                @Param("endTime") String endTime);

    /**
     * 统计各设备月度使用时长
     */
    List<Map<String, Object>> statisticsUsageHours(@Param("month") String month);

    /**
     * 统计各实验室月度使用时长汇总
     */
    List<Map<String, Object>> statisticsRoomUsageHours(@Param("month") String month);
}

