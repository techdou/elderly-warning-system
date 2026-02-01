package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 备份记录实体
 */
@Data
@TableName("backup_record")
public class BackupRecord implements Serializable {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 备份文件名
     */
    private String fileName;
    
    /**
     * 备份文件路径
     */
    private String filePath;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 备份类型（1-手动备份，2-自动备份）
     */
    private Integer backupType;
    
    /**
     * 状态（0-备份中，1-成功，2-失败）
     */
    private Integer status;
    
    /**
     * 备份内容描述
     */
    private String description;
    
    /**
     * 错误信息
     */
    private String errorMsg;
    
    /**
     * 操作人ID
     */
    private Long operatorId;
    
    /**
     * 操作人姓名
     */
    private String operatorName;
    
    /**
     * 备份时间
     */
    private LocalDateTime backupTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
