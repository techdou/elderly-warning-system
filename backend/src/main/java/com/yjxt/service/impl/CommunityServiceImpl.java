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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 社区服务实现
 */
@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {
    
    private final GridCommunityMapper communityMapper;
    private final GridWorkerMapper workerMapper;
    
    // ========== 社区相关 ==========
    
    @Override
    public List<GridCommunity> getCommunityTree() {
        // 获取所有社区
        LambdaQueryWrapper<GridCommunity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GridCommunity::getStatus, 1)
               .orderByAsc(GridCommunity::getSortOrder);
        List<GridCommunity> allCommunities = communityMapper.selectList(wrapper);
        
        // 构建树形结构
        return buildTree(allCommunities);
    }
    
    private List<GridCommunity> buildTree(List<GridCommunity> communities) {
        Map<Long, List<GridCommunity>> groupByParent = communities.stream()
                .collect(Collectors.groupingBy(GridCommunity::getParentId));
        
        // 设置每个节点的子节点
        communities.forEach(community -> {
            List<GridCommunity> children = groupByParent.get(community.getId());
            community.setChildren(children != null ? children : new ArrayList<>());
        });
        
        // 返回根节点列表
        return groupByParent.getOrDefault(0L, new ArrayList<>());
    }
    
    @Override
    public Page<GridCommunity> getCommunityPage(Page<GridCommunity> page, String name, Integer level) {
        LambdaQueryWrapper<GridCommunity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, GridCommunity::getName, name)
               .eq(level != null, GridCommunity::getLevel, level)
               .orderByAsc(GridCommunity::getSortOrder);
        return communityMapper.selectPage(page, wrapper);
    }
    
    @Override
    public GridCommunity getCommunityById(Long id) {
        return communityMapper.selectById(id);
    }
    
    @Override
    public void addCommunity(GridCommunity community) {
        // 设置层级
        if (community.getParentId() != null && community.getParentId() > 0) {
            GridCommunity parent = communityMapper.selectById(community.getParentId());
            if (parent != null) {
                community.setLevel(parent.getLevel() + 1);
            }
        } else {
            community.setParentId(0L);
            community.setLevel(1);
        }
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
        // 检查是否有子社区
        List<GridCommunity> children = communityMapper.selectByParentId(id);
        if (children != null && !children.isEmpty()) {
            throw new RuntimeException("存在子社区，无法删除");
        }
        communityMapper.deleteById(id);
    }
    
    // ========== 网格员相关 ==========
    
    @Override
    public Page<GridWorker> getWorkerPage(Page<GridWorker> page, Long communityId, Integer status) {
        LambdaQueryWrapper<GridWorker> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(communityId != null, GridWorker::getCommunityId, communityId)
               .eq(status != null, GridWorker::getStatus, status)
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
