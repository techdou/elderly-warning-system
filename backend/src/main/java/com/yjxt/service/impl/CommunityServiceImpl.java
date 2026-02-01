package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.GridCommunity;
import com.yjxt.entity.GridWorker;
import com.yjxt.mapper.GridCommunityMapper;
import com.yjxt.mapper.GridWorkerMapper;
import com.yjxt.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 社区服务实现
 */
@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {
    
    private final GridCommunityMapper communityMapper;
    private final GridWorkerMapper workerMapper;
    
    // ========== 网格相关 ==========
    
    @Override
    public List<GridCommunity> getAllCommunities() {
        LambdaQueryWrapper<GridCommunity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GridCommunity::getStatus, 1)
               .eq(GridCommunity::getDeleted, 0)
               .orderByAsc(GridCommunity::getSortOrder);
        return communityMapper.selectList(wrapper);
    }
    
    @Override
    public Page<GridCommunity> getCommunityPage(Page<GridCommunity> page, String name) {
        LambdaQueryWrapper<GridCommunity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), GridCommunity::getName, name)
               .eq(GridCommunity::getDeleted, 0)
               .orderByAsc(GridCommunity::getSortOrder);
        return communityMapper.selectPage(page, wrapper);
    }
    
    @Override
    public GridCommunity getCommunityById(Long id) {
        return communityMapper.selectById(id);
    }
    
    @Override
    public void addCommunity(GridCommunity community) {
        if (community.getStatus() == null) {
            community.setStatus(1);
        }
        communityMapper.insert(community);
    }
    
    @Override
    public void updateCommunity(GridCommunity community) {
        communityMapper.updateById(community);
    }
    
    @Override
    public void deleteCommunity(Long id) {
        // 检查是否有网格员
        LambdaQueryWrapper<GridWorker> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GridWorker::getCommunityId, id)
               .eq(GridWorker::getDeleted, 0);
        Long count = workerMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RuntimeException("该网格下有网格员，无法删除");
        }
        communityMapper.deleteById(id);
    }
    
    // ========== 网格员相关 ==========
    
    @Override
    public Page<GridWorker> getWorkerPage(Page<GridWorker> page, Long communityId, Integer status) {
        LambdaQueryWrapper<GridWorker> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(communityId != null, GridWorker::getCommunityId, communityId)
               .eq(status != null, GridWorker::getStatus, status)
               .eq(GridWorker::getDeleted, 0)
               .orderByDesc(GridWorker::getCreateTime);
        return workerMapper.selectPage(page, wrapper);
    }
    
    @Override
    public GridWorker getWorkerById(Long id) {
        return workerMapper.selectById(id);
    }
    
    @Override
    public void addWorker(GridWorker worker) {
        // 检查用户是否已是网格员
        GridWorker existing = workerMapper.selectByUserId(worker.getUserId());
        if (existing != null) {
            throw new RuntimeException("该用户已是网格员");
        }
        if (worker.getStatus() == null) {
            worker.setStatus(1); // 在职
        }
        workerMapper.insert(worker);
    }
    
    @Override
    public void updateWorker(GridWorker worker) {
        workerMapper.updateById(worker);
    }
    
    @Override
    public void deleteWorker(Long id) {
        workerMapper.deleteById(id);
    }
    
    @Override
    public GridWorker getWorkerByUserId(Long userId) {
        return workerMapper.selectByUserId(userId);
    }
    
    @Override
    public void assignWorkerToCommunity(Long workerId, Long communityId) {
        GridWorker worker = workerMapper.selectById(workerId);
        if (worker == null) {
            throw new RuntimeException("网格员不存在");
        }
        worker.setCommunityId(communityId);
        workerMapper.updateById(worker);
    }
}
