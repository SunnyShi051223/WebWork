package com.lab.mapper;

import com.lab.entity.EquipMaintenance;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface EquipMaintenanceMapper {

    /**
     * 多表联合查询报修记录（手写SQL，联合设备表+用户表+实验室表）
     */
    List<EquipMaintenance> searchWithDetail(@Param("equipId") Long equipId,
                                             @Param("reporterId") Long reporterId,
                                             @Param("status") Integer status);

    EquipMaintenance findById(@Param("id") Long id);

    int insert(EquipMaintenance maintenance);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("repairDesc") String repairDesc);
}
