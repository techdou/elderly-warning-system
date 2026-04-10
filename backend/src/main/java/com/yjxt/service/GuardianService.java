package com.yjxt.service;

import com.yjxt.entity.FamilyBinding;

import java.util.List;

/**
 * 监护人代管服务接口
 */
public interface GuardianService {

    /**
     * 监护人绑定患者（支持无账号老人通过身份证号绑定）
     */
    void bindGuardian(Long guardianUserId, String elderlyIdCard, String relationship,
                      Boolean canFillReport, Boolean canReceiveAlert, Boolean canViewOrder);

    /** 更新授权范围 */
    void updateAuthScope(Long bindingId, Boolean canFillReport, Boolean canReceiveAlert, Boolean canViewOrder);

    /** 解绑 */
    void unbind(Long bindingId);

    /** 查询监护人绑定的所有患者 */
    List<FamilyBinding> getByGuardianUserId(Long guardianUserId);

    /** 查询某患者的所有监护人 */
    List<FamilyBinding> getByElderlyId(Long elderlyId);

    /** 判断监护人是否有代填权限 */
    boolean canFill(Long guardianUserId, Long elderlyId);

    /** 判断监护人是否有接收预警权限 */
    boolean canAlert(Long guardianUserId, Long elderlyId);

    /** 判断监护人是否有查看医嘱权限 */
    boolean canViewOrder(Long guardianUserId, Long elderlyId);
}
