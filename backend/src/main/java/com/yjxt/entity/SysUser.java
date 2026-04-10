package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 身份证号
     */
    private String idCard;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 性别（0-未知，1-男，2-女）
     */
    private Integer gender;
    
    /**
     * 出生日期
     */
    private java.time.LocalDate birthDate;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 角色ID
     */
    private Long roleId;
    
    /**
     * 角色编码（family-家属，followup-随访人员，doctor-医生，grid_admin-社区级网格管理员，grid_worker-小区级网格员，admin-管理员）
     */
    private String roleCode;
    
    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
    
    /**
     * 最后登录时间
     */
    private java.time.LocalDateTime lastLoginTime;
    
    /**
     * 最后登录IP
     */
    private String lastLoginIp;
    
    /**
     * 备注
     */
    private String remark;
}
