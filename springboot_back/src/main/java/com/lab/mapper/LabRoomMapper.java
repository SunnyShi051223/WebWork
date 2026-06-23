package com.lab.mapper;

import com.lab.entity.LabRoom;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface LabRoomMapper {

    List<LabRoom> findAll();

    LabRoom findById(@Param("id") Long id);

    List<LabRoom> search(@Param("roomName") String roomName, @Param("status") Integer status);

    int insert(LabRoom room);

    int update(LabRoom room);

    int deleteById(@Param("id") Long id);
}
