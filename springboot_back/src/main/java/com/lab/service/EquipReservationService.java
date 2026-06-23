package com.lab.service;

import com.lab.dto.ReservationDTO;
import com.lab.entity.EquipReservation;
import java.time.LocalDateTime;
import java.util.List;

public interface EquipReservationService {

    /**
     * 创建预约（含时间冲突校验）
     */
    void createReservation(Long userId, ReservationDTO dto);

    /**
     * 取消预约
     */
    void cancelReservation(Long userId, Long reservationId);

    /**
     * 审批预约（管理员/教师）
     */
    void approveReservation(Long reservationId, Integer status);

    /**
     * 签到
     */
    void checkin(Long userId, Long reservationId);

    /**
     * 查询用户的预约列表
     */
    List<EquipReservation> getUserReservations(Long userId);

    /**
     * 多条件查询预约记录
     */
    List<EquipReservation> search(Long userId, Long equipId, Integer status,
                                   LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取预约详情
     */
    EquipReservation getById(Long id);

    /**
     * 处理超时未签到的预约（自动失效机制）
     */
    void processExpiredReservations();
}
