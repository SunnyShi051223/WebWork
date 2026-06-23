package com.lab.service.impl;

import com.lab.entity.EquipmentType;
import com.lab.mapper.EquipmentTypeMapper;
import com.lab.service.EquipmentTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentTypeServiceImpl implements EquipmentTypeService {

    @Autowired
    private EquipmentTypeMapper equipmentTypeMapper;

    @Override
    public List<EquipmentType> getByRoom(Long roomId) {
        return equipmentTypeMapper.findByRoom(roomId);
    }

    @Override
    public EquipmentType getById(Long id) {
        return equipmentTypeMapper.findById(id);
    }

    @Override
    @Transactional
    public void create(EquipmentType equipmentType) {
        if (equipmentType.getTypeCode() == null || equipmentType.getTypeCode().isEmpty()) {
            String nextCode = getNextTypeCode(equipmentType.getRoomId());
            equipmentType.setTypeCode(nextCode);
        }
        equipmentTypeMapper.insert(equipmentType);
    }

    @Override
    public void update(EquipmentType equipmentType) {
        equipmentTypeMapper.update(equipmentType);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        equipmentTypeMapper.deleteById(id);
    }

    @Override
    public String getNextTypeCode(Long roomId) {
        String maxCode = equipmentTypeMapper.findMaxTypeCodeByRoom(roomId);
        return incrementTypeCode(maxCode);
    }

    /**
     * 字母序列递增逻辑
     * A → B → C ... → Z → AA → AB → ... → AZ → BA → ... → ZZ → AAA ...
     */
    private String incrementTypeCode(String currentCode) {
        if (currentCode == null || currentCode.isEmpty()) {
            return "A";
        }

        char[] chars = currentCode.toCharArray();
        int carry = 1;

        for (int i = chars.length - 1; i >= 0 && carry > 0; i--) {
            int charValue = chars[i] - 'A';
            charValue += carry;
            if (charValue > 25) {
                chars[i] = 'A';
                carry = 1;
            } else {
                chars[i] = (char) ('A' + charValue);
                carry = 0;
            }
        }

        if (carry > 0) {
            return "A" + new String(chars);
        } else {
            return new String(chars);
        }
    }
}
