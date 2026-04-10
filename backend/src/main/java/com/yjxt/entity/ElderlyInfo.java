package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 老年人档案实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("elderly_info")
public class ElderlyInfo extends BaseEntity {
    
    /**
     * 姓名
     */
    private String name;
    
    /**
     * 性别（1-男，2-女）
     */
    private Integer gender;
    
    /**
     * 出生日期
     */
    private LocalDate birthDate;
    
    /**
     * 身份证号
     */
    private String idCard;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 紧急联系电话
     */
    private String emergencyPhone;
    
    /**
     * 所属社区ID
     */
    private Long communityId;

    /**
     * 所属小网格ID（社区-小区-楼栋三级中的最小单元）
     */
    private Long smallGridId;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 网格员ID
     */
    private Long gridWorkerId;
    
    /**
     * 是否独居（0-否，1-是）
     */
    private Integer livingAlone;
    
    /**
     * 是否重点人群（0-否，1-是）
     */
    private Integer keyPerson;
    
    /**
     * 人员类型（elderly-普通老年人，mental_disorder-精神障碍患者）
     */
    private String personType;
    
    /**
     * 精神疾病类型（schizophrenia-精神分裂症，bipolar-双相情感障碍，paranoid-偏执性精神病，epilepsy-癫痫所致精神障碍，retardation-精神发育迟滞）
     */
    private String mentalDisease;
    
    /**
     * 病情严重程度（1-轻度，2-中度，3-重度）
     */
    private Integer severityLevel;
    
    /**
     * 危险性等级（0-5级，按国家规范）
     */
    private Integer riskLevel;
    
    /**
     * 是否需要监护人（0-否，1-是）
     */
    private Integer needGuardian;
    
    /**
     * 自理能力评估（1-完全自理，2-部分自理，3-不能自理）
     */
    private Integer selfCareAbility;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 健康档案号
     */
    private String healthFileNo;
    
    /**
     * 血型
     */
    private String bloodType;
    
    /**
     * 婚姻状况（1-已婚，2-未婚，3-丧偶，4-离异）
     */
    private Integer maritalStatus;
    
    /**
     * 文化程度（1-小学及以下，2-初中，3-高中/中专，4-大专及以上）
     */
    private Integer education;
    
    /**
     * 职业
     */
    private String occupation;
    
    /**
     * 医保类型（1-城镇职工，2-城乡居民，3-自费，4-其他）
     */
    private Integer insuranceType;
    
    /**
     * 状态（0-已归档，1-在管）
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 社区名称（关联查询）
     */
    @TableField(exist = false)
    private String communityName;

    /**
     * 小网格名称（关联查询）
     */
    @TableField(exist = false)
    private String smallGridName;
}
