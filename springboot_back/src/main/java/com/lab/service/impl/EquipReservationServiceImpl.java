package com.lab.service.impl;

import com.lab.dto.ReservationDTO;
import com.lab.entity.EquipReservation;
import com.lab.entity.LabEquipment;
import com.lab.mapper.EquipReservationMapper;
import com.lab.mapper.LabEquipmentMapper;
import com.lab.service.EquipReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EquipReservationServiceImpl implements EquipReservationService {

    @Autowired
    private EquipReservationMapper reservationMapper;

    @Autowired
    private LabEquipmentMapper equipmentMapper;

    @Override
    @Transactional
    public void createReservation(Long userId, ReservationDTO dto) {
        // 1. 校验设备是否存在且可用
        LabEquipment equipment = equipmentMapper.findById(dto.getEquipId());
        if (equipment == null) {
            throw new RuntimeException("设备不存在");
        }
        if (equipment.getStatus() != 0) {
            throw new RuntimeException("设备当前不可预约");
        }

        // 2. 校验时间合法性
        if (dto.getStartTime().isAfter(dto.getEndTime())) {
            throw new RuntimeException("开始时间不能晚于结束时间");
        }
        if (dto.getStartTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("不能预约过去的时间");
        }

        // 3. 核心难点：时间段冲突校验（手写SQL）
        int conflictCount = reservationMapper.checkTimeConflict(
                dto.getEquipId(), dto.getStartTime(), dto.getEndTime(), null);
        if (conflictCount > 0) {
            throw new RuntimeException("该时间段已被预约，请选择其他时间");
        }

        // 4. 创建预约记录
        EquipReservation reservation = new EquipReservation();
        reservation.setUserId(userId);
        reservation.setEquipId(dto.getEquipId());
        reservation.setStartTime(dto.getStartTime());
        reservation.setEndTime(dto.getEndTime());
        reservation.setPurpose(dto.getPurpose());
        reservation.setStatus(0); // 待审核
        reservationMapper.insert(reservation);
    }

    @Override
    @Transactional
    public void cancelReservation(Long userId, Long reservationId) {
        EquipReservation reservation = reservationMapper.findById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此预约");
        }
        if (reservation.getStatus() == 2 || reservation.getStatus() == 3) {
            throw new RuntimeException("当前状态无法取消");
        }
        reservationMapper.updateStatus(reservationId, 2);
    }

    @Override
    @Transactional
    public void approveReservation(Long reservationId, Integer status) {
        EquipReservation reservation = reservationMapper.findById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (reservation.getStatus() != 0) {
            throw new RuntimeException("只能审批待审核的预约");
        }

        if (status == 1) {
            // 审批通过，再次校验时间冲突（防止并发问题）
            int conflictCount = reservationMapper.checkTimeConflict(
                    reservation.getEquipId(), reservation.getStartTime(),
                    reservation.getEndTime(), reservationId);
            if (conflictCount > 0) {
                throw new RuntimeException("该时间段已被其他预约占用");
            }
            // 更新设备状态为占用
            equipmentMapper.updateStatus(reservation.getEquipId(), 1);
        }

        reservationMapper.updateStatus(reservationId, status);
    }

    @Override
    @Transactional
    public void checkin(Long userId, Long reservationId) {
        EquipReservation reservation = reservationMapper.findById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此预约");
        }
        if (reservation.getStatus() != 1) {
            throw new RuntimeException("只能对预约成功的记录签到");
        }
        if (reservation.getCheckinTime() != null) {
            throw new RuntimeException("已经签到过了");
        }
        reservationMapper.updateCheckinTime(reservationId, LocalDateTime.now());
    }

    @Override
    public List<EquipReservation> getUserReservations(Long userId) {
        return reservationMapper.findByUserId(userId);
    }

    @Override
    public List<EquipReservation> search(Long userId, Long equipId, Integer status,
                                          LocalDateTime startTime, LocalDateTime endTime) {
        return reservationMapper.searchWithDetail(userId, equipId, status, startTime, endTime);
    }

    @Override
    public EquipReservation getById(Long id) {
        return reservationMapper.findById(id);
    }

    @Override
    @Transactional
    public void processExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();

        // 1. 处理超时未签到的预约 -> 标记为超时违约(4)，释放设备
        List<EquipReservation> expiredList = reservationMapper.findExpiredReservations(now);
        for (EquipReservation reservation : expiredList) {
            reservationMapper.updateStatus(reservation.getId(), 4);
            // 释放设备状态为可用
            equipmentMapper.updateStatus(reservation.getEquipId(), 0);
        }

        // 2. 处理已签到且已结束的预约 -> 自动流转为已完成(3)，释放设备
        List<EquipReservation> completedList = reservationMapper.findCompletedReservations(now);
        for (EquipReservation reservation : completedList) {
            reservationMapper.updateStatus(reservation.getId(), 3);
            // 释放设备状态为可用
            equipmentMapper.updateStatus(reservation.getEquipId(), 0);
        }

        // 3. 处理待审核超时的预约 -> 自动取消(2)
        List<EquipReservation> pendingExpiredList = reservationMapper.findPendingExpiredReservations(now);
        for (EquipReservation reservation : pendingExpiredList) {
            reservationMapper.updateStatus(reservation.getId(), 2);
        }
    }
}
