package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MedDrug;

import java.util.List;

/**
 * 药品管理 Service
 */
public interface MedDrugService {

    /** 分页查询药品列表 */
    Page<MedDrug> getPage(Page<MedDrug> page, String keyword, String drugCategory, Integer status);

    /** 获取所有在售药品（供选品） */
    List<MedDrug> getAllAvailable();

    /** 根据ID查询 */
    MedDrug getById(Long id);

    /** 新增药品 */
    void add(MedDrug drug);

    /** 修改药品 */
    void update(MedDrug drug);

    /** 删除药品 */
    void delete(Long id);

    /** 修改上下架状态 */
    void updateStatus(Long id, Integer status);

    /** 库存调整 */
    void adjustStock(Long id, Integer delta, String reason);
}
