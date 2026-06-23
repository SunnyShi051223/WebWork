package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.LabRoom;
import com.lab.service.LabRoomService;
import com.lab.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class LabRoomController {

    @Autowired
    private LabRoomService labRoomService;

    /**
     * 查询实验室列表 - 所有登录用户可访问
     */
    @GetMapping
    public Result<?> list(@RequestParam(required = false) String roomName,
                          @RequestParam(required = false) Integer status) {
        List<LabRoom> list;
        if (roomName != null || status != null) {
            list = labRoomService.search(roomName, status);
        } else {
            list = labRoomService.listAll();
        }
        return Result.success(list);
    }

    /**
     * 查询实验室详情 - 所有登录用户可访问
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        LabRoom room = labRoomService.getById(id);
        if (room == null) {
            return Result.error("实验室不存在");
        }
        return Result.success(room);
    }

    /**
     * 新增实验室 - 仅管理员
     */
    @PostMapping
    public Result<?> create(@RequestBody LabRoom room, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可新增实验室");
        }
        labRoomService.create(room);
        return Result.success("创建成功", null);
    }

    /**
     * 编辑实验室 - 仅管理员
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody LabRoom room, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可编辑实验室");
        }
        room.setId(id);
        labRoomService.update(room);
        return Result.success("更新成功", null);
    }

    /**
     * 删除实验室 - 仅管理员
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可删除实验室");
        }
        labRoomService.delete(id);
        return Result.success("删除成功", null);
    }
}
