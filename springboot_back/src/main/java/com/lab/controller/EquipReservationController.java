package com.lab.controller;

import com.lab.common.Result;
import com.lab.dto.ReservationDTO;
import com.lab.entity.EquipReservation;
import com.lab.service.EquipReservationService;
import com.lab.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class EquipReservationController {

    @Autowired
    private EquipReservationService reservationService;

    /**
     * 创建预约 - 所有登录用户可访问
     */
    @PostMapping
    public Result<?> create(@Valid @RequestBody ReservationDTO dto, HttpServletRequest request) {
        Long userId = AuthUtil.getUserId(request);
        reservationService.createReservation(userId, dto);
        return Result.success("预约提交成功", null);
    }

    /**
     * 取消预约 - 所有登录用户可访问（只能取消自己的）
     */
    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id, HttpServletRequest request) {
        Long userId = AuthUtil.getUserId(request);
        reservationService.cancelReservation(userId, id);
        return Result.success("取消成功", null);
    }

    /**
     * 审批预约 - 仅管理员和教师
     */
    @PutMapping("/{id}/approve")
    public Result<?> approve(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        if (!AuthUtil.isAdminOrTeacher(request)) {
            return Result.error(403, "无权限操作，仅管理员和教师可审批预约");
        }
        reservationService.approveReservation(id, status);
        return Result.success("审批完成", null);
    }

    /**
     * 签到 - 所有登录用户可访问（只能签到自己的）
     */
    @PutMapping("/{id}/checkin")
    public Result<?> checkin(@PathVariable Long id, HttpServletRequest request) {
        Long userId = AuthUtil.getUserId(request);
        reservationService.checkin(userId, id);
        return Result.success("签到成功", null);
    }

    /**
     * 查询我的预约 - 所有登录用户可访问
     */
    @GetMapping("/my")
    public Result<?> myReservations(HttpServletRequest request) {
        Long userId = AuthUtil.getUserId(request);
        List<EquipReservation> list = reservationService.getUserReservations(userId);
        return Result.success(list);
    }

    /**
     * 查询预约列表 - 管理员和教师可查看所有，学生只能查看自己的
     */
    @GetMapping
    public Result<?> search(@RequestParam(required = false) Long userId,
                            @RequestParam(required = false) Long equipId,
                            @RequestParam(required = false) Integer status,
                            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
                            HttpServletRequest request) {
        // 学生只能查看自己的预约
        if (AuthUtil.isStudent(request)) {
            userId = AuthUtil.getUserId(request);
        }
        List<EquipReservation> list = reservationService.search(userId, equipId, status, startTime, endTime);
        return Result.success(list);
    }

    /**
     * 查询预约详情 - 所有登录用户可访问
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        EquipReservation reservation = reservationService.getById(id);
        if (reservation == null) {
            return Result.error("预约记录不存在");
        }
        return Result.success(reservation);
    }
}
