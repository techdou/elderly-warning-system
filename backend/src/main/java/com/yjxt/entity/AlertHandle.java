package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 预警处置实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alert_handle")
public class AlertHandle extends BaseEntity {
    
    /**
     * 预警事件ID
     */
    private Long alertId;
    
    /**
     * 处理人ID
     */
    private Long handlerId;
    
    /**
     * 处理人类型（followup-随访人员，doctor-医生）
     */
    private String handlerType;
    
    /**
     * 处置类型（confirm-确认，contact-联系，visit-上门，refer-转诊）
     */
    private String handleType;
    
    /**
     * 处置内容
     */
    private String handleContent;
    
    /**
     * 处置结果
     */
    private String handleResult;
    
    /**
     * 处置时间
     */
    private LocalDateTime handleTime;
    
    /**
     * 下一步行动
     */
    private String nextAction;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 处理人姓名（关联查询）
     */
    @TableField(exist = false)
    private String handlerName;
    
    /**
     * 预警标题（关联查询）
     */
    @TableField(exist = false)
    private String alertTitle;
}
