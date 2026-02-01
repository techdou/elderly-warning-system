package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.GridCommunity;
import com.yjxt.entity.GridWorker;

import java.util.List;

/**
 * 社区服务接口
 */
public interface CommunityService {
    
    // ========== 社区相关 ==========
    
    /**
     * 获取社区树形结构
     */
    List<GridCommunity> getCommunityTree();
    
    /**
     * 获取社区分页列表
     */
    Page<GridCommunity> getCommunityPage(Page<GridCommunity> page, String name, Integer level);
    
    /**
     * 获取社区详情
     */
    GridCommunity getCommunityById(Long id);
    
    /**
     * 新增社区
     */
    void addCommunity(GridCommunity community);
    
    /**
     * 修改社区
     */
    void updateCommunity(GridCommunity community);
    
    /**
     * 删除社区
     */
    void deleteCommunity(Long id);
    
    // ========== 网格员相关 ==========
    
    /**
     * 获取网格员分页列表
     */
    Page<GridWorker> getWorkerPage(Page<GridWorker> page, Long communityId, Integer status);
    
    /**
     * 获取网格员详情
     */
    GridWorker getWorkerById(Long id);
    
    /**
     * 新增网格员
     */
    void addWorker(GridWorker worker);
    
    /**
     * 修改网格员
     */
    void updateWorker(GridWorker worker);
    
    /**
     * 删除网格员
     */
    void deleteWorker(Long id);
    
    /**
     * 根据用户ID获取网格员信息
     */
    GridWorker getWorkerByUserId(Long userId);
    
    /**
     * 分配网格员到社区
     */
    void assignWorkerToCommunity(Long workerId, Long communityId);
}
