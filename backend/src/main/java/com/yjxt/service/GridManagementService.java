package com.yjxt.service;

import com.yjxt.entity.GridCommunity;
import com.yjxt.entity.WorkerGridScope;

import java.util.List;
import java.util.Map;

/**
 * 网格精细化管理服务接口
 */
public interface GridManagementService {

    /** 获取社区-小区-楼栋三级树形结构 */
    List<GridCommunity> getCommunityTree();

    /** 获取指定层级下子节点 */
    List<GridCommunity> getChildren(Long parentId);

    /**
     * 为单个网格员分配多个小网格
     */
    void assignGridScopes(Long workerId, List<Long> smallGridIds);

    /** 查询网格员负责的小网格列表 */
    List<WorkerGridScope> getWorkerGridScopes(Long workerId);

    /** 小网格随访负载统计 */
    List<Map<String, Object>> getGridLoadStats(Long communityId);
}
