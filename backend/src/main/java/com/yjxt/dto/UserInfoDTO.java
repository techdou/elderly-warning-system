package com.yjxt.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户信息 DTO
 */
@Data
public class UserInfoDTO {
    
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String avatar;
    private String role;
    private List<String> permissions;
    private List<MenuDTO> menus;
    
    // 随访人员特有字段
    private String gridName;
    private Integer elderlyCount;
    private String joinDate;
    
    /**
     * 菜单 DTO
     */
    @Data
    public static class MenuDTO {
        private Long id;
        private String name;
        private String path;
        private String icon;
        private List<MenuDTO> children;
    }
}
