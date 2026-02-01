package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统权限 Mapper
 */
@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {
    
    /**
     * 根据父级ID查询子权限列表
     */
    @Select("SELECT * FROM sys_permission WHERE parent_id = #{parentId} AND deleted = 0 ORDER BY sort_order ASC")
    List<SysPermission> selectByParentId(@Param("parentId") Long parentId);
    
    /**
     * 查询所有根权限
     */
    @Select("SELECT * FROM sys_permission WHERE parent_id = 0 AND deleted = 0 ORDER BY sort_order ASC")
    List<SysPermission> selectRoots();
    
    /**
     * 根据角色ID查询权限列表
     */
    @Select("SELECT p.* FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "WHERE rp.role_id = #{roleId} AND p.deleted = 0 ORDER BY p.sort_order ASC")
    List<SysPermission> selectByRoleId(@Param("roleId") Long roleId);
}
