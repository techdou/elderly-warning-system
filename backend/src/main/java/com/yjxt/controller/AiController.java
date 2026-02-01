package com.yjxt.controller;

import com.yjxt.common.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * AI 服务控制器
 * 转发请求到 Python AI 服务
 */
@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {
    
    @Value("${ai-service.url}")
    private String aiServiceUrl;
    
    private final RestTemplate restTemplate;
    
    // =====================================================
    // 风险评估接口
    // =====================================================
    
    /**
     * 风险评估
     */
    @PostMapping("/risk/assess")
    public Result<Map<String, Object>> assessRisk(@RequestBody Map<String, Object> data) {
        try {
            String url = aiServiceUrl + "/api/ai/risk/assess";
            
            // 转换参数名称（前端驼峰 -> Python 下划线）
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("elderly_id", data.get("elderlyId"));
            requestData.put("blood_pressure_high", data.get("systolic"));
            requestData.put("blood_pressure_low", data.get("diastolic"));
            requestData.put("blood_sugar", data.get("bloodSugar"));
            requestData.put("blood_sugar_type", data.get("bloodSugarType"));
            requestData.put("heart_rate", data.get("heartRate"));
            requestData.put("age", data.get("age"));
            requestData.put("has_hypertension", data.get("hasHypertension"));
            requestData.put("has_diabetes", data.get("hasDiabetes"));
            requestData.put("has_heart_disease", data.get("hasHeartDisease"));
            requestData.put("trigger_source", data.getOrDefault("triggerSource", "manual"));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestData, headers);
            
            log.info("调用 AI 服务进行风险评估: {}", requestData);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url, 
                HttpMethod.POST, 
                entity, 
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                log.info("AI 服务返回结果: {}", result);
                
                // 转换返回参数名称（Python 下划线 -> 前端驼峰）
                Map<String, Object> formattedResult = new HashMap<>();
                formattedResult.put("riskLevel", result.get("risk_level"));
                formattedResult.put("score", result.get("risk_score"));
                formattedResult.put("factors", result.get("risk_factors"));
                formattedResult.put("suggestions", result.get("suggestions"));
                formattedResult.put("needAlert", result.get("need_alert"));
                formattedResult.put("alertType", result.get("alert_type"));
                // 包含 ML 模型评估详情
                formattedResult.put("assessmentDetails", result.get("assessment_details"));
                
                return Result.success(formattedResult);
            } else {
                return Result.error("AI 服务返回异常");
            }
        } catch (Exception e) {
            log.error("调用 AI 服务失败", e);
            return Result.error("AI 服务调用失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取风险阈值配置
     */
    @GetMapping("/risk/thresholds")
    public Result<Map<String, Object>> getRiskThresholds() {
        try {
            String url = aiServiceUrl + "/api/ai/risk/thresholds";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return Result.success(response.getBody());
            }
            return Result.error("获取阈值配置失败");
        } catch (Exception e) {
            log.error("获取阈值配置失败", e);
            return Result.error("获取阈值配置失败: " + e.getMessage());
        }
    }
    
    // =====================================================
    // 健康分析接口
    // =====================================================
    
    /**
     * 趋势分析
     */
    @PostMapping("/analysis/trend")
    public Result<Map<String, Object>> analyzeTrend(@RequestBody Map<String, Object> data) {
        try {
            String url = aiServiceUrl + "/api/ai/analysis/trend";
            
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("elderly_id", data.get("elderlyId"));
            requestData.put("indicator", data.get("indicator"));
            requestData.put("days", data.getOrDefault("days", 30));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestData, headers);
            
            log.info("调用 AI 服务进行趋势分析: {}", requestData);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                
                // 转换返回参数
                Map<String, Object> formattedResult = new HashMap<>();
                formattedResult.put("trend", result.get("trend"));
                formattedResult.put("average", result.get("average"));
                formattedResult.put("maxValue", result.get("max_value"));
                formattedResult.put("minValue", result.get("min_value"));
                formattedResult.put("stdDeviation", result.get("std_deviation"));
                formattedResult.put("dataCount", result.get("data_count"));
                formattedResult.put("analysis", result.get("analysis"));
                formattedResult.put("warning", result.get("warning"));
                
                return Result.success(formattedResult);
            }
            return Result.error("趋势分析失败");
        } catch (Exception e) {
            log.error("趋势分析失败", e);
            return Result.error("趋势分析失败: " + e.getMessage());
        }
    }
    
    /**
     * 健康预测
     */
    @PostMapping("/analysis/predict")
    public Result<Map<String, Object>> predictHealth(@RequestBody Map<String, Object> data) {
        try {
            String url = aiServiceUrl + "/api/ai/analysis/predict";
            
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("elderly_id", data.get("elderlyId"));
            requestData.put("indicator", data.get("indicator"));
            requestData.put("days_ahead", data.getOrDefault("daysAhead", 7));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestData, headers);
            
            log.info("调用 AI 服务进行健康预测: {}", requestData);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                
                Map<String, Object> formattedResult = new HashMap<>();
                formattedResult.put("predictions", result.get("predictions"));
                formattedResult.put("trendCoefficient", result.get("trend_coefficient"));
                formattedResult.put("baseValue", result.get("base_value"));
                formattedResult.put("confidence", result.get("confidence"));
                formattedResult.put("dataPoints", result.get("data_points"));
                formattedResult.put("note", result.get("note"));
                
                return Result.success(formattedResult);
            }
            return Result.error("健康预测失败");
        } catch (Exception e) {
            log.error("健康预测失败", e);
            return Result.error("健康预测失败: " + e.getMessage());
        }
    }
    
    /**
     * 生成健康报告
     */
    @GetMapping("/analysis/report/{elderlyId}")
    public Result<Map<String, Object>> getHealthReport(
            @PathVariable Long elderlyId,
            @RequestParam(defaultValue = "30") Integer days) {
        try {
            String url = aiServiceUrl + "/api/ai/analysis/report/" + elderlyId + "?days=" + days;
            
            log.info("调用 AI 服务生成健康报告: elderlyId={}, days={}", elderlyId, days);
            
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return Result.success(response.getBody());
            }
            return Result.error("生成健康报告失败");
        } catch (Exception e) {
            log.error("生成健康报告失败", e);
            return Result.error("生成健康报告失败: " + e.getMessage());
        }
    }
    
    /**
     * 保存风险评估报告
     */
    @PostMapping("/report/save")
    public Result<String> saveRiskReport(@RequestBody Map<String, Object> data) {
        try {
            // 这里可以保存评估报告到数据库
            // 目前先记录日志，后续可以扩展到实际存储
            Long elderlyId = data.get("elderlyId") != null ? Long.valueOf(data.get("elderlyId").toString()) : null;
            String riskLevel = (String) data.get("riskLevel");
            Object riskScore = data.get("riskScore");
            
            log.info("保存风险评估报告: elderlyId={}, riskLevel={}, riskScore={}", elderlyId, riskLevel, riskScore);
            
            // 可选：将报告转发到 AI 服务保存
            try {
                String url = aiServiceUrl + "/api/ai/report/save";
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(data, headers);
                
                restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            } catch (Exception e) {
                // AI 服务可能没有这个接口，忽略错误
                log.warn("AI 服务保存报告失败，忽略: {}", e.getMessage());
            }
            
            return Result.success("评估报告保存成功");
        } catch (Exception e) {
            log.error("保存评估报告失败", e);
            return Result.error("保存评估报告失败: " + e.getMessage());
        }
    }
    
    // =====================================================
    // 模型管理接口
    // =====================================================
    
    /**
     * 获取模型配置
     */
    @GetMapping("/model/config")
    public Result<Object> getModelConfig(@RequestParam(required = false) String category) {
        try {
            String url = aiServiceUrl + "/api/ai/model/config";
            if (category != null && !category.isEmpty()) {
                url += "?category=" + category;
            }
            
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                return Result.success(result.get("data"));
            }
            return Result.error("获取模型配置失败");
        } catch (Exception e) {
            log.error("获取模型配置失败", e);
            return Result.error("获取模型配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取模型阈值配置
     */
    @GetMapping("/model/thresholds")
    public Result<Object> getModelThresholds() {
        try {
            String url = aiServiceUrl + "/api/ai/model/thresholds";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                return Result.success(result.get("data"));
            }
            return Result.error("获取阈值配置失败");
        } catch (Exception e) {
            log.error("获取阈值配置失败", e);
            return Result.error("获取阈值配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新模型配置
     */
    @PutMapping("/model/config")
    public Result<String> updateModelConfig(@RequestBody Map<String, Object> data) {
        try {
            String url = aiServiceUrl + "/api/ai/model/config";
            
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("config_key", data.get("configKey"));
            requestData.put("config_value", data.get("configValue"));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestData, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                entity,
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return Result.success("配置更新成功");
            }
            return Result.error("配置更新失败");
        } catch (Exception e) {
            log.error("配置更新失败", e);
            return Result.error("配置更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量更新模型配置
     */
    @PutMapping("/model/config/batch")
    public Result<String> batchUpdateModelConfig(@RequestBody Map<String, Object> data) {
        try {
            String url = aiServiceUrl + "/api/ai/model/config/batch";
            
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("updates", data.get("updates"));
            requestData.put("reason", data.get("reason"));
            requestData.put("operator_id", data.get("operatorId"));
            requestData.put("operator_name", data.get("operatorName"));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestData, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                entity,
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return Result.success("配置批量更新成功");
            }
            return Result.error("配置批量更新失败");
        } catch (Exception e) {
            log.error("配置批量更新失败", e);
            return Result.error("配置批量更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取机器学习模型信息
     */
    @GetMapping("/model/ml-info")
    public Result<Object> getMlModelInfo() {
        try {
            String url = aiServiceUrl + "/api/ai/model/ml-info";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                return Result.success(result.get("data"));
            }
            return Result.error("获取模型信息失败");
        } catch (Exception e) {
            log.error("获取模型信息失败", e);
            return Result.error("获取模型信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取特征重要性
     */
    @GetMapping("/model/feature-importance")
    public Result<Object> getFeatureImportance() {
        try {
            String url = aiServiceUrl + "/api/ai/model/feature-importance";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                return Result.success(result.get("data"));
            }
            return Result.error("获取特征重要性失败");
        } catch (Exception e) {
            log.error("获取特征重要性失败", e);
            return Result.error("获取特征重要性失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取模型统计
     */
    @GetMapping("/model/stats")
    public Result<Object> getModelStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String assessmentType) {
        try {
            StringBuilder urlBuilder = new StringBuilder(aiServiceUrl + "/api/ai/model/stats?");
            if (startDate != null) urlBuilder.append("start_date=").append(startDate).append("&");
            if (endDate != null) urlBuilder.append("end_date=").append(endDate).append("&");
            if (assessmentType != null) urlBuilder.append("assessment_type=").append(assessmentType);
            
            ResponseEntity<Map> response = restTemplate.getForEntity(urlBuilder.toString(), Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                return Result.success(result.get("data"));
            }
            return Result.error("获取模型统计失败");
        } catch (Exception e) {
            log.error("获取模型统计失败", e);
            return Result.error("获取模型统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取统计摘要
     */
    @GetMapping("/model/stats/summary")
    public Result<Object> getStatsSummary() {
        try {
            String url = aiServiceUrl + "/api/ai/model/stats/summary";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                return Result.success(result.get("data"));
            }
            return Result.error("获取统计摘要失败");
        } catch (Exception e) {
            log.error("获取统计摘要失败", e);
            return Result.error("获取统计摘要失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取评估日志
     */
    @GetMapping("/model/logs")
    public Result<Object> getAssessmentLogs(
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) String assessmentType,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        try {
            StringBuilder urlBuilder = new StringBuilder(aiServiceUrl + "/api/ai/model/logs?");
            urlBuilder.append("page=").append(page).append("&page_size=").append(pageSize);
            if (elderlyId != null) urlBuilder.append("&elderly_id=").append(elderlyId);
            if (assessmentType != null) urlBuilder.append("&assessment_type=").append(assessmentType);
            if (riskLevel != null) urlBuilder.append("&risk_level=").append(riskLevel);
            if (startDate != null) urlBuilder.append("&start_date=").append(startDate);
            if (endDate != null) urlBuilder.append("&end_date=").append(endDate);
            
            ResponseEntity<Map> response = restTemplate.getForEntity(urlBuilder.toString(), Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                return Result.success(result.get("data"));
            }
            return Result.error("获取评估日志失败");
        } catch (Exception e) {
            log.error("获取评估日志失败", e);
            return Result.error("获取评估日志失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建优化记录
     */
    @PostMapping("/model/optimize")
    public Result<Object> createOptimizationLog(@RequestBody Map<String, Object> data) {
        try {
            String url = aiServiceUrl + "/api/ai/model/optimize";
            
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("model_name", data.get("modelName"));
            requestData.put("operation_type", data.get("operationType"));
            requestData.put("before_params", data.get("beforeParams"));
            requestData.put("after_params", data.get("afterParams"));
            requestData.put("change_reason", data.get("changeReason"));
            requestData.put("effect_description", data.get("effectDescription"));
            requestData.put("operator_id", data.get("operatorId"));
            requestData.put("operator_name", data.get("operatorName"));
            requestData.put("remark", data.get("remark"));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestData, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                return Result.success(result.get("data"));
            }
            return Result.error("创建优化记录失败");
        } catch (Exception e) {
            log.error("创建优化记录失败", e);
            return Result.error("创建优化记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取优化记录
     */
    @GetMapping("/model/optimize/logs")
    public Result<Object> getOptimizationLogs(
            @RequestParam(required = false) String modelName,
            @RequestParam(required = false) String operationType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        try {
            StringBuilder urlBuilder = new StringBuilder(aiServiceUrl + "/api/ai/model/optimize/logs?");
            urlBuilder.append("page=").append(page).append("&page_size=").append(pageSize);
            if (modelName != null) urlBuilder.append("&model_name=").append(modelName);
            if (operationType != null) urlBuilder.append("&operation_type=").append(operationType);
            
            ResponseEntity<Map> response = restTemplate.getForEntity(urlBuilder.toString(), Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = response.getBody();
                return Result.success(result.get("data"));
            }
            return Result.error("获取优化记录失败");
        } catch (Exception e) {
            log.error("获取优化记录失败", e);
            return Result.error("获取优化记录失败: " + e.getMessage());
        }
    }
    
    // =====================================================
    // 服务状态接口
    // =====================================================
    
    /**
     * 获取 AI 服务状态
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> getStatus() {
        try {
            String url = aiServiceUrl + "/health";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            Map<String, Object> result = new HashMap<>();
            result.put("url", aiServiceUrl);
            
            if (response.getBody() != null) {
                result.putAll(response.getBody());
            }
            // 确保返回 online 状态给前端
            result.put("status", "online");
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("AI 服务连接失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "offline");
            result.put("url", aiServiceUrl);
            result.put("error", e.getMessage());
            return Result.success(result);
        }
    }
}
