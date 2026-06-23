package com.lab.mapper;

import com.lab.entity.SysUser;
import org.apache.ibatis.annotations.Param;

public interface SysUserMapper {

    SysUser findByUsername(@Param("username") String username);

    SysUser findById(@Param("id") Long id);

    int insert(SysUser user);

    int update(SysUser user);
}
