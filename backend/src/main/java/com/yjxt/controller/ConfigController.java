package com.yjxt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yjxt.common.Result;
import com.yjxt.entity.SystemConfig;
import com.yjxt.mapper.SystemConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置控制器
 */
@Slf4j
@RestController
@RequestMapping("/config")
@RequiredArgsConstructor
@PreAuthorize("hasRole('admin')")
public class ConfigController {
    
    private final SystemConfigMapper systemConfigMapper;
    
    /**
     * 获取配置（按类别）
     */
    @GetMapping
    public Result<List<SystemConfig>> getConfig(@RequestParam(required = false) String category) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            wrapper.eq(SystemConfig::getCategory, category);
        }
        List<SystemConfig> configs = systemConfigMapper.selectList(wrapper);
        return Result.success(configs);
    }
    
    /**
     * 更新配置
     */
    @PutMapping("/{category}")
    public Result<Void> updateConfig(@PathVariable String category, @RequestBody Map<String, Object> data) {
        saveConfigByCategory(category, data);
        return Result.success();
    }
    
    /**
     * 获取基础配置
     */
    @GetMapping("/basic")
    public Result<Map<String, Object>> getBasicConfig() {
        return Result.success(getConfigByCategory("basic"));
    }
    
    /**
     * 保存基础配置
     */
    @PutMapping("/basic")
    public Result<Void> saveBasicConfig(@RequestBody Map<String, Object> data) {
        saveConfigByCategory("basic", data);
        log.info("保存基础配置: {}", data);
        return Result.success();
    }
    
    /**
     * 获取预警配置
     */
    @GetMapping("/alert")
    public Result<Map<String, Object>> getAlertConfig() {
        return Result.success(getConfigByCategory("alert"));
    }
    
    /**
     * 保存预警配置
     */
    @PutMapping("/alert")
    public Result<Void> saveAlertConfig(@RequestBody Map<String, Object> data) {
        saveConfigByCategory("alert", data);
        log.info("保存预警配置: {}", data);
        return Result.success();
    }
    
    /**
     * 获取安全配置
     */
    @GetMapping("/security")
    public Result<Map<String, Object>> getSecurityConfig() {
        return Result.success(getConfigByCategory("security"));
    }
    
    /**
     * 保存安全配置
     */
    @PutMapping("/security")
    public Result<Void> saveSecurityConfig(@RequestBody Map<String, Object> data) {
        saveConfigByCategory("security", data);
        log.info("保存安全配置: {}", data);
        return Result.success();
    }
    
    /**
     * 获取备份配置
     */
    @GetMapping("/backup")
    public Result<Map<String, Object>> getBackupConfig() {
        return Result.success(getConfigByCategory("backup"));
    }
    
    /**
     * 保存备份配置
     */
    @PutMapping("/backup")
    public Result<Void> saveBackupConfig(@RequestBody Map<String, Object> data) {
        saveConfigByCategory("backup", data);
        log.info("保存备份配置: {}", data);
        return Result.success();
    }
    
    /**
     * 根据分类获取配置
     */
    private Map<String, Object> getConfigByCategory(String category) {
        List<SystemConfig> configs = systemConfigMapper.selectByCategory(category);
        Map<String, Object> result = new HashMap<>();
        
        // 设置默认值
        if ("basic".equals(category)) {
            result.put("systemName", "老年人慢性病监测预警系统");
            result.put("contactPhone", "400-123-4567");
            result.put("contactEmail", "support@yjxt.com");
        } else if ("alert".equals(category)) {
            result.put("autoPush", true);
            result.put("urgentTimeout", 15);
            result.put("seriousTimeout", 60);
        } else if ("security".equals(category)) {
            result.put("loginLock", true);
            result.put("maxFailCount", 5);
            result.put("lockDuration", 15);
            result.put("passwordExpiry", 90);
            result.put("sessionTimeout", 120);
        } else if ("backup".equals(category)) {
            result.put("autoBackup", true);
            result.put("frequency", "daily");
            result.put("keepCount", 7);
        }
        
        // 覆盖数据库中的配置
        for (SystemConfig config : configs) {
            result.put(config.getConfigKey(), config.getConfigValue());
        }
        
        return result;
    }
    
    /**
     * 保存配置到数据库
     */
    private void saveConfigByCategory(String category, Map<String, Object> data) {
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            
            SystemConfig existing = systemConfigMapper.selectByKey(key);
            if (existing != null) {
                existing.setConfigValue(value);
                existing.setUpdateTime(LocalDateTime.now());
                systemConfigMapper.updateById(existing);
            } else {
                SystemConfig config = new SystemConfig();
                config.setCategory(category);
                config.setConfigKey(key);
                config.setConfigValue(value);
                config.setConfigName(key);
                config.setCreateTime(LocalDateTime.now());
                config.setUpdateTime(LocalDateTime.now());
                systemConfigMapper.insert(config);
            }
        }
    }
    
    /**
     * 获取系统运行状态
     */
    @GetMapping("/system/status")
    public Result<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        
        // JVM 内存信息
        MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
        long heapUsed = memoryMXBean.getHeapMemoryUsage().getUsed();
        long heapMax = memoryMXBean.getHeapMemoryUsage().getMax();
        long nonHeapUsed = memoryMXBean.getNonHeapMemoryUsage().getUsed();
        
        Map<String, Object> jvm = new HashMap<>();
        jvm.put("heapUsed", formatBytes(heapUsed));
        jvm.put("heapMax", formatBytes(heapMax));
        jvm.put("heapUsedBytes", heapUsed);
        jvm.put("heapMaxBytes", heapMax);
        jvm.put("heapUsagePercent", Math.round(heapUsed * 100.0 / heapMax * 10) / 10.0);
        jvm.put("nonHeapUsed", formatBytes(nonHeapUsed));
        status.put("jvm", jvm);
        
        // 运行时信息
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        long uptime = runtimeMXBean.getUptime();
        Duration duration = Duration.ofMillis(uptime);
        
        Map<String, Object> runtime = new HashMap<>();
        runtime.put("startTime", runtimeMXBean.getStartTime());
        runtime.put("uptime", uptime);
        runtime.put("uptimeFormatted", formatDuration(duration));
        runtime.put("javaVersion", System.getProperty("java.version"));
        runtime.put("javaVendor", System.getProperty("java.vendor"));
        status.put("runtime", runtime);
        
        // 操作系统信息
        OperatingSystemMXBean osMXBean = ManagementFactory.getOperatingSystemMXBean();
        Map<String, Object> os = new HashMap<>();
        os.put("name", osMXBean.getName());
        os.put("arch", osMXBean.getArch());
        os.put("version", osMXBean.getVersion());
        os.put("availableProcessors", osMXBean.getAvailableProcessors());
        os.put("systemLoadAverage", osMXBean.getSystemLoadAverage());
        status.put("os", os);
        
        // 磁盘信息
        File[] roots = File.listRoots();
        if (roots.length > 0) {
            File root = roots[0];
            Map<String, Object> disk = new HashMap<>();
            disk.put("total", formatBytes(root.getTotalSpace()));
            disk.put("free", formatBytes(root.getFreeSpace()));
            disk.put("usable", formatBytes(root.getUsableSpace()));
            disk.put("totalBytes", root.getTotalSpace());
            disk.put("freeBytes", root.getFreeSpace());
            disk.put("usedBytes", root.getTotalSpace() - root.getFreeSpace());
            disk.put("usagePercent", Math.round((root.getTotalSpace() - root.getFreeSpace()) * 100.0 / root.getTotalSpace() * 10) / 10.0);
            status.put("disk", disk);
        }
        
        // 线程信息
        Map<String, Object> thread = new HashMap<>();
        thread.put("activeCount", Thread.activeCount());
        thread.put("threadCount", ManagementFactory.getThreadMXBean().getThreadCount());
        thread.put("peakThreadCount", ManagementFactory.getThreadMXBean().getPeakThreadCount());
        status.put("thread", thread);
        
        status.put("timestamp", System.currentTimeMillis());
        status.put("serverTime", LocalDateTime.now().toString());
        
        return Result.success(status);
    }
    
    /**
     * 格式化字节数
     */
    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return Math.round(bytes / 1024.0 * 10) / 10.0 + " KB";
        if (bytes < 1024 * 1024 * 1024) return Math.round(bytes / 1024.0 / 1024.0 * 10) / 10.0 + " MB";
        return Math.round(bytes / 1024.0 / 1024.0 / 1024.0 * 10) / 10.0 + " GB";
    }
    
    /**
     * 格式化时长
     */
    private String formatDuration(Duration duration) {
        long days = duration.toDays();
        long hours = duration.toHours() % 24;
        long minutes = duration.toMinutes() % 60;
        long seconds = duration.getSeconds() % 60;
        
        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("天 ");
        if (hours > 0) sb.append(hours).append("小时 ");
        if (minutes > 0) sb.append(minutes).append("分钟 ");
        sb.append(seconds).append("秒");
        return sb.toString();
    }
}
