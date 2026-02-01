package com.yjxt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.CommunityDoctor;
import com.yjxt.entity.GridCommunity;
import com.yjxt.entity.SysUser;
import com.yjxt.mapper.CommunityDoctorMapper;
import com.yjxt.mapper.GridCommunityMapper;
import com.yjxt.mapper.SysUserMapper;
import com.yjxt.service.CommunityDoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 社区医生管理控制器
 * 管理员用于配置社区与签约医生的关联关系
 */
@RestController
@RequestMapping("/community-doctor")
@RequiredArgsConstructor
public class CommunityDoctorController {
    
    private final CommunityDoctorService communityDoctorService;
    private final CommunityDoctorMapper communityDoctorMapper;
    private final SysUserMapper sysUserMapper;
    private final GridCommunityMapper gridCommunityMapper;
    
    /**
     * 获取社区医生列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<CommunityDoctor>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) Long communityId) {
        Page<CommunityDoctor> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        
        LambdaQueryWrapper<CommunityDoctor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityDoctor::getDeleted, 0);
        if (communityId != null) {
            wrapper.eq(CommunityDoctor::getCommunityId, communityId);
        }
        wrapper.orderByDesc(CommunityDoctor::getIsPrimary);
        wrapper.orderByDesc(CommunityDoctor::getCreateTime);
        
        Page<CommunityDoctor> result = communityDoctorMapper.selectPage(page, wrapper);
        
        // 填充关联信息
        for (CommunityDoctor cd : result.getRecords()) {
            // 填充医生信息
            SysUser doctor = sysUserMapper.selectById(cd.getDoctorUserId());
            if (doctor != null) {
                cd.setDoctorName(doctor.getRealName());
                cd.setDoctorPhone(doctor.getPhone());
            }
            // 填充社区名称
            GridCommunity community = gridCommunityMapper.selectById(cd.getCommunityId());
            if (community != null) {
                cd.setCommunityName(community.getName());
            }
        }
        
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 根据社区ID获取签约医生列表
     */
    @GetMapping("/by-community/{communityId}")
    public Result<List<CommunityDoctor>> getByCommunity(@PathVariable Long communityId) {
        List<CommunityDoctor> list = communityDoctorService.getByCommunityId(communityId);
        return Result.success(list);
    }
    
    /**
     * 获取所有医生列表（用于下拉选择）
     */
    @GetMapping("/doctors")
    public Result<List<SysUser>> getDoctors() {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getRoleCode, "doctor")
               .eq(SysUser::getStatus, 1)
               .eq(SysUser::getDeleted, 0);
        List<SysUser> doctors = sysUserMapper.selectList(wrapper);
        return Result.success(doctors);
    }
    
    /**
     * 新增社区医生关联
     */
    @PostMapping
    public Result<Void> add(@RequestBody CommunityDoctor communityDoctor) {
        // 检查是否已存在
        LambdaQueryWrapper<CommunityDoctor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityDoctor::getCommunityId, communityDoctor.getCommunityId())
               .eq(CommunityDoctor::getDoctorUserId, communityDoctor.getDoctorUserId())
               .eq(CommunityDoctor::getDeleted, 0);
        if (communityDoctorMapper.selectCount(wrapper) > 0) {
            return Result.error("该医生已分配到此社区");
        }
        
        // 如果设置为主责医生，取消该社区其他主责医生
        if (communityDoctor.getIsPrimary() != null && communityDoctor.getIsPrimary() == 1) {
            cancelOtherPrimary(communityDoctor.getCommunityId());
        }
        
        communityDoctorService.add(communityDoctor);
        return Result.success();
    }
    
    /**
     * 更新社区医生关联
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody CommunityDoctor communityDoctor) {
        communityDoctor.setId(id);
        
        // 如果设置为主责医生，取消该社区其他主责医生
        if (communityDoctor.getIsPrimary() != null && communityDoctor.getIsPrimary() == 1) {
            CommunityDoctor existing = communityDoctorMapper.selectById(id);
            if (existing != null) {
                cancelOtherPrimary(existing.getCommunityId(), id);
            }
        }
        
        communityDoctorMapper.updateById(communityDoctor);
        return Result.success();
    }
    
    /**
     * 设置/取消主责医生
     */
    @PutMapping("/{id}/primary")
    public Result<Void> setPrimary(@PathVariable Long id, @RequestParam Boolean isPrimary) {
        CommunityDoctor cd = communityDoctorMapper.selectById(id);
        if (cd == null) {
            return Result.error("记录不存在");
        }
        
        if (isPrimary) {
            // 取消该社区其他主责医生
            cancelOtherPrimary(cd.getCommunityId(), id);
        }
        
        cd.setIsPrimary(isPrimary ? 1 : 0);
        communityDoctorMapper.updateById(cd);
        return Result.success();
    }
    
    /**
     * 删除社区医生关联
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        communityDoctorService.delete(id);
        return Result.success();
    }
    
    /**
     * 取消该社区其他主责医生
     */
    private void cancelOtherPrimary(Long communityId) {
        cancelOtherPrimary(communityId, null);
    }
    
    private void cancelOtherPrimary(Long communityId, Long excludeId) {
        LambdaQueryWrapper<CommunityDoctor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityDoctor::getCommunityId, communityId)
               .eq(CommunityDoctor::getIsPrimary, 1)
               .eq(CommunityDoctor::getDeleted, 0);
        if (excludeId != null) {
            wrapper.ne(CommunityDoctor::getId, excludeId);
        }
        
        List<CommunityDoctor> others = communityDoctorMapper.selectList(wrapper);
        for (CommunityDoctor other : others) {
            other.setIsPrimary(0);
            communityDoctorMapper.updateById(other);
        }
    }
}
