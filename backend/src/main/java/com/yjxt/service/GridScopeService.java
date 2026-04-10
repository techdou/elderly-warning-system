package com.yjxt.service;

import com.yjxt.entity.WorkerGridScope;

import java.util.List;
import java.util.Map;

public interface GridScopeService {

    List<WorkerGridScope> getWorkerScopes(Long workerId);

    void replaceWorkerScopes(Long workerId, List<WorkerGridScope> scopes);

    List<Map<String, Object>> getSmallGridWorkload(Long communityId);
}
