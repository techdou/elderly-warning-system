package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MedDrug;
import com.yjxt.mapper.MedDrugMapper;
import com.yjxt.service.MedDrugService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 药品管理 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MedDrugServiceImpl implements MedDrugService {

    private final MedDrugMapper medDrugMapper;

    @Override
    public Page<MedDrug> getPage(Page<MedDrug> page, String keyword, String drugCategory, Integer status) {
        return medDrugMapper.selectPageWithCondition(page, keyword, drugCategory, status);
    }

    @Override
    public List<MedDrug> getAllAvailable() {
        return medDrugMapper.selectList(
                new LambdaQueryWrapper<MedDrug>()
                        .eq(MedDrug::getStatus, 1)
                        .eq(MedDrug::getDeleted, 0)
                        .orderByAsc(MedDrug::getDrugCategory)
                        .orderByAsc(MedDrug::getDrugName)
        );
    }

    @Override
    public MedDrug getById(Long id) {
        return medDrugMapper.selectById(id);
    }

    @Override
    public void add(MedDrug drug) {
        // 检查编码唯一性
        Long count = medDrugMapper.selectCount(
                new LambdaQueryWrapper<MedDrug>()
                        .eq(MedDrug::getDrugCode, drug.getDrugCode())
                        .eq(MedDrug::getDeleted, 0)
        );
        if (count > 0) {
            throw new RuntimeException("药品编码已存在");
        }
        if (drug.getStatus() == null) {
            drug.setStatus(1);
        }
        medDrugMapper.insert(drug);
    }

    @Override
    public void update(MedDrug drug) {
        medDrugMapper.updateById(drug);
    }

    @Override
    public void delete(Long id) {
        medDrugMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        MedDrug drug = medDrugMapper.selectById(id);
        if (drug == null) {
            throw new RuntimeException("药品不存在");
        }
        drug.setStatus(status);
        medDrugMapper.updateById(drug);
    }

    @Override
    public void adjustStock(Long id, Integer delta, String reason) {
        MedDrug drug = medDrugMapper.selectById(id);
        if (drug == null) {
            throw new RuntimeException("药品不存在");
        }
        int newStock = drug.getStockQty() + delta;
        if (newStock < 0) {
            throw new RuntimeException("库存不足，当前库存：" + drug.getStockQty());
        }
        drug.setStockQty(newStock);
        medDrugMapper.updateById(drug);
    }
}
