package com.yjxt.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.DrugPrescription;
import com.yjxt.entity.DrugPrescriptionItem;
import com.yjxt.entity.MedDrug;
import com.yjxt.entity.PaymentOrder;
import com.yjxt.mapper.DrugPrescriptionItemMapper;
import com.yjxt.mapper.DrugPrescriptionMapper;
import com.yjxt.mapper.MedDrugMapper;
import com.yjxt.service.DrugPrescriptionService;
import com.yjxt.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 处方管理 Service 实现
 */
@Service
@RequiredArgsConstructor
public class DrugPrescriptionServiceImpl implements DrugPrescriptionService {

    private final DrugPrescriptionMapper prescriptionMapper;
    private final DrugPrescriptionItemMapper itemMapper;
    private final MedDrugMapper medDrugMapper;
    private final PaymentService paymentService;

    @Override
    public Page<DrugPrescription> getPage(Page<DrugPrescription> page, Long elderlyId, Long doctorId, Integer status) {
        return prescriptionMapper.selectPageWithDetail(page, elderlyId, doctorId, status);
    }

    @Override
    public List<DrugPrescription> getByElderlyId(Long elderlyId) {
        return prescriptionMapper.selectByElderlyId(elderlyId);
    }

    @Override
    public DrugPrescription getDetailById(Long id) {
        DrugPrescription prescription = prescriptionMapper.selectDetailById(id);
        if (prescription != null) {
            List<DrugPrescriptionItem> items = itemMapper.selectByPrescriptionId(id);
            prescription.setItems(items);
        }
        return prescription;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPrescription(DrugPrescription prescription) {
        // 生成处方编号：PRES + 年月日 + 6位随机数
        String prescriptionNo = "PRES" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                String.format("%06d", ThreadLocalRandom.current().nextInt(999999));
        prescription.setPrescriptionNo(prescriptionNo);

        if (prescription.getIssueTime() == null) {
            prescription.setIssueTime(LocalDateTime.now());
        }
        if (prescription.getStatus() == null) {
            prescription.setStatus(0); // 待取药
        }
        if (prescription.getValidDays() == null) {
            prescription.setValidDays(3);
        }

        // 计算处方总金额并填充药品信息
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (prescription.getItems() != null) {
            for (DrugPrescriptionItem item : prescription.getItems()) {
                // 如果指定了 drugId，从药品库获取价格信息
                if (item.getDrugId() != null) {
                    MedDrug drug = medDrugMapper.selectById(item.getDrugId());
                    if (drug != null) {
                        if (item.getDrugName() == null) {
                            item.setDrugName(drug.getDrugName());
                        }
                        if (item.getSpecification() == null) {
                            item.setSpecification(drug.getSpecification());
                        }
                        if (item.getUnit() == null) {
                            item.setUnit(drug.getUnit());
                        }
                        if (item.getUnitPrice() == null) {
                            item.setUnitPrice(drug.getPrice());
                        }
                    }
                }

                // 计算小计
                if (item.getUnitPrice() != null && item.getQuantity() != null) {
                    BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    item.setSubtotal(subtotal);
                    totalAmount = totalAmount.add(subtotal);
                }
            }
        }
        prescription.setTotalAmount(totalAmount);

        // 保存处方主记录
        prescriptionMapper.insert(prescription);

        // 保存处方药品明细
        if (prescription.getItems() != null) {
            for (DrugPrescriptionItem item : prescription.getItems()) {
                item.setPrescriptionId(prescription.getId());
                itemMapper.insert(item);
            }
        }

        // 自动创建处方支付订单（待支付）
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setElderlyId(prescription.getElderlyId());
        paymentOrder.setOrderType(2); // 处方药品费
        paymentOrder.setRefId(prescription.getId());
        paymentOrder.setRefNo(prescription.getPrescriptionNo());
        paymentOrder.setDescription("处方药品费用-" + prescription.getPrescriptionNo());
        paymentOrder.setTotalAmount(prescription.getTotalAmount());
        paymentService.createOrder(paymentOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPrescription(Long id, String reason) {
        DrugPrescription prescription = prescriptionMapper.selectById(id);
        if (prescription == null) {
            throw new RuntimeException("处方不存在");
        }
        if (prescription.getStatus() != 0) {
            throw new RuntimeException("仅待取药状态的处方可以作废");
        }
        prescription.setStatus(2); // 已作废
        prescription.setRemark((prescription.getRemark() == null ? "" : prescription.getRemark() + "；") + "作废原因：" + reason);
        prescriptionMapper.updateById(prescription);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPickup(Long id) {
        DrugPrescription prescription = prescriptionMapper.selectById(id);
        if (prescription == null) {
            throw new RuntimeException("处方不存在");
        }
        if (prescription.getStatus() != 0) {
            throw new RuntimeException("仅待取药状态的处方可以确认取药");
        }
        prescription.setStatus(1); // 已取药
        prescription.setPickupTime(LocalDateTime.now());
        prescriptionMapper.updateById(prescription);

        // 扣减库存
        List<DrugPrescriptionItem> items = itemMapper.selectByPrescriptionId(id);
        for (DrugPrescriptionItem item : items) {
            if (item.getDrugId() != null) {
                MedDrug drug = medDrugMapper.selectById(item.getDrugId());
                if (drug != null) {
                    int newStock = drug.getStockQty() - item.getQuantity();
                    if (newStock < 0) {
                        throw new RuntimeException("药品【" + drug.getDrugName() + "】库存不足");
                    }
                    drug.setStockQty(newStock);
                    medDrugMapper.updateById(drug);
                }
            }
        }
    }
}
