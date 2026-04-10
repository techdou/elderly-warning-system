package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 处方单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("drug_prescription")
public class DrugPrescription extends BaseEntity {

    /**
     * 处方编号（系统生成）
     */
    private String prescriptionNo;

    /**
     * 患者(老年人)ID
     */
    private Long elderlyId;

    /**
     * 开具医生ID
     */
    private Long doctorId;

    /**
     * 关联问诊记录ID（可选）
     */
    private Long consultationId;

    /**
     * 诊断说明
     */
    private String diagnosis;

    /**
     * 处方总金额（元）
     */
    private BigDecimal totalAmount;

    /**
     * 状态（0-待取药，1-已取药，2-已作废）
     */
    private Integer status;

    /**
     * 开具时间
     */
    private LocalDateTime issueTime;

    /**
     * 取药时间
     */
    private LocalDateTime pickupTime;

    /**
     * 处方有效天数
     */
    private Integer validDays;

    /**
     * 备注
     */
    private String remark;

    // ===== 非数据库字段（关联查询） =====

    @TableField(exist = false)
    private String elderlyName;

    @TableField(exist = false)
    private String doctorName;

    @TableField(exist = false)
    private List<DrugPrescriptionItem> items;
}
