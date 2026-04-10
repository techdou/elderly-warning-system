package com.yjxt.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 网格老年人视图对象
 * 包含基础信息 + 扩展字段（年龄、慢性病列表、风险等级、最近随访时间）
 */
@Data
public class GridElderlyVO {

    /** 主键ID */
    private Long id;

    /** 姓名 */
    private String name;

    /** 性别 1-男 2-女 */
    private Integer gender;

    /** 出生日期 */
    private LocalDate birthDate;

    /** 联系电话 */
    private String phone;

    /** 紧急联系电话 */
    private String emergencyPhone;

    /** 家庭住址 */
    private String address;

    /** 社区ID */
    private Long communityId;

    /** 创建时间 */
    private LocalDateTime createTime;

    // ========== 扩展字段 ==========

    /** 年龄（根据出生日期计算） */
    private Integer age;

    /** 社区名称 */
    private String communityName;

    /** 慢性病名称列表 */
    private List<String> diseases;

    /** 风险等级：high / medium / low */
    private String riskLevel;

    /** 最近随访日期 */
    private LocalDate lastFollowup;
}
