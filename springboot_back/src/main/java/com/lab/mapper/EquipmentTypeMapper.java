package com.lab.mapper;

import com.lab.entity.EquipmentType;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface EquipmentTypeMapper {

    /**
     * 查询实验室的所有设备种类
     */
    List<EquipmentType> findByRoom(@Param("roomId") Long roomId);

    /**
     * 根据ID查询设备种类
     */
    EquipmentType findById(@Param("id") Long id);

    /**
     * 根据room_id和type_code查询
     */
    EquipmentType findByRoomAndCode(@Param("roomId") Long roomId, @Param("typeCode") String typeCode);

    /**
     * 查询某个实验室最新的type_code，用于生成下一个
     */
    String findMaxTypeCodeByRoom(@Param("roomId") Long roomId);

    /**
     * 插入新的设备种类
     */
    int insert(EquipmentType equipmentType);

    /**
     * 更新设备种类
     */
    int update(EquipmentType equipmentType);

    /**
     * 删除设备种类（级联删除实例）
     */
    int deleteById(@Param("id") Long id);
}
