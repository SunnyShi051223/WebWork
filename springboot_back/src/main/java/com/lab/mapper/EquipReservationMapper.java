package com.lab.mapper;

import com.lab.entity.EquipReservation;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface EquipReservationMapper {

    /**
     * 时间冲突校验查询（核心手写SQL）
     * 检查给定时间段是否与已有预约成功记录交叉重叠
     */
    int checkTimeConflict(@Param("equipId") Long equipId,
                          @Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime,
                          @Param("excludeId") Long excludeId);

    List<EquipReservation> findByUserId(@Param("userId") Long userId);

    List<EquipReservation> findByEquipId(@Param("equipId") Long equipId);

    /**
     * 多表联合查询预约记录（手写SQL，联合用户表+设备表+实验室表）
     */
    List<EquipReservation> searchWithDetail(@Param("userId") Long userId,
                                             @Param("equipId") Long equipId,
                                             @Param("status") Integer status,
                                             @Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime);

    EquipReservation findById(@Param("id") Long id);

    int insert(EquipReservation reservation);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updateCheckinTime(@Param("id") Long id, @Param("checkinTime") LocalDateTime checkinTime);

    /**
     * 查询超时未签到的预约（用于自动失效机制 - 标记为违约）
     */
    List<EquipReservation> findExpiredReservations(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 查询已结束需自动完成的预约（已签到且结束时间已过）
     */
    List<EquipReservation> findCompletedReservations(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 查询待审核超时的预约（预约开始时间已过仍未审核）
     */
    List<EquipReservation> findPendingExpiredReservations(@Param("currentTime") LocalDateTime currentTime);
}
