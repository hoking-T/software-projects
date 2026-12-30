package com.fitclub.module.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitclub.module.auth.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

public interface SysUserMapper extends BaseMapper<SysUser> {
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser selectByUsername(@Param("username") String username);

    @Select("SELECT COUNT(*) FROM sys_user WHERE username = #{username}")
    int existsByUsername(@Param("username") String username);

    @Update("UPDATE sys_user SET last_login_time = #{time} WHERE user_id = #{userId}")
    int updateLastLoginTime(@Param("userId") Long userId, @Param("time") LocalDateTime time);
}
