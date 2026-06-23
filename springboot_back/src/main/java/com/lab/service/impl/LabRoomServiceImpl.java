package com.lab.service.impl;

import com.lab.entity.LabRoom;
import com.lab.mapper.LabRoomMapper;
import com.lab.service.LabRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LabRoomServiceImpl implements LabRoomService {

    @Autowired
    private LabRoomMapper labRoomMapper;

    @Override
    public List<LabRoom> listAll() {
        return labRoomMapper.findAll();
    }

    @Override
    public LabRoom getById(Long id) {
        return labRoomMapper.findById(id);
    }

    @Override
    public List<LabRoom> search(String roomName, Integer status) {
        return labRoomMapper.search(roomName, status);
    }

    @Override
    public void create(LabRoom room) {
        labRoomMapper.insert(room);
    }

    @Override
    public void update(LabRoom room) {
        labRoomMapper.update(room);
    }

    @Override
    public void delete(Long id) {
        labRoomMapper.deleteById(id);
    }
}
