package com.lab.service;

import com.lab.entity.EquipmentType;
import java.util.List;

public interface EquipmentTypeService {

    /**
     * 查询实验室的所有设备种类
     */
    List<EquipmentType> getByRoom(Long roomId);

    /**
     * 根据ID查询设备种类
     */
    EquipmentType getById(Long id);

    /**
     * 创建设备种类（自动分配type_code）
     */
    void create(EquipmentType equipmentType);

    /**
     * 更新设备种类
     */
    void update(EquipmentType equipmentType);

    /**
     * 删除设备种类
     */
    void delete(Long id);

    /**
     * 生成下一个type_code（自动递增字母）
     * A → B → C ... → Z → AA → AB ...
     */
    String getNextTypeCode(Long roomId);
}
