package com.lab.service;

import com.lab.entity.LabRoom;
import java.util.List;

public interface LabRoomService {

    List<LabRoom> listAll();

    LabRoom getById(Long id);

    List<LabRoom> search(String roomName, Integer status);

    void create(LabRoom room);

    void update(LabRoom room);

    void delete(Long id);
}
