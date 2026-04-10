package com.yjxt.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

/**
 * 重点人群模块 - 启动时自动补建缺失表结构。
 * 每条 DDL 单独执行并忽略已存在类错误，不阻断正常启动。
 */
@Slf4j
@Component
@Order(1)
public class KeyPopulationSchemaInitializer implements ApplicationRunner {

    private final DataSource dataSource;

    public KeyPopulationSchemaInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<String> ddlList = buildDdlList();
        try (Connection connection = dataSource.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                for (String ddl : ddlList) {
                    statement.execute(ddl);
                }
                log.info("[SchemaInit] 重点人群相关表结构自检完成");
            }
            addColumnIfMissing(connection, "mental_incident_report", "handler_id",
                    "ALTER TABLE mental_incident_report ADD COLUMN handler_id BIGINT");
            addColumnIfMissing(connection, "mental_incident_report", "handle_remark",
                    "ALTER TABLE mental_incident_report ADD COLUMN handle_remark VARCHAR(500)");
            addColumnIfMissing(connection, "mental_incident_report", "handle_time",
                    "ALTER TABLE mental_incident_report ADD COLUMN handle_time DATETIME");
        } catch (Exception ex) {
            log.warn("[SchemaInit] 表结构自检出现异常，若首次部署请手动执行 docs/database/v2_upgrade.sql: {}", ex.getMessage());
        }
    }

    private List<String> buildDdlList() {
        return List.of(
            "CREATE TABLE IF NOT EXISTS elderly_tag ("
                + "id BIGINT NOT NULL AUTO_INCREMENT,"
                + "elderly_id BIGINT NOT NULL,"
                + "tag_code VARCHAR(50) NOT NULL,"
                + "tag_name VARCHAR(50) NOT NULL,"
                + "status TINYINT DEFAULT 1,"
                + "remark VARCHAR(500),"
                + "create_time DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + "update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                + "create_by BIGINT,update_by BIGINT,deleted TINYINT DEFAULT 0,"
                + "PRIMARY KEY (id),KEY idx_elderly_id (elderly_id),KEY idx_tag_code (tag_code)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
            "CREATE TABLE IF NOT EXISTS tag_followup_policy ("
                + "id BIGINT NOT NULL AUTO_INCREMENT,"
                + "tag_code VARCHAR(50) NOT NULL,tag_name VARCHAR(50) NOT NULL,"
                + "followup_interval_days INT DEFAULT 30,risk_threshold INT DEFAULT 60,"
                + "alert_risk_level VARCHAR(20) DEFAULT 'high',status TINYINT DEFAULT 1,"
                + "remark VARCHAR(500),"
                + "create_time DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + "update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                + "create_by BIGINT,update_by BIGINT,deleted TINYINT DEFAULT 0,"
                + "PRIMARY KEY (id),UNIQUE KEY uk_tag_code (tag_code)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
            "CREATE TABLE IF NOT EXISTS mental_assessment ("
                + "id BIGINT NOT NULL AUTO_INCREMENT,"
                + "elderly_id BIGINT NOT NULL,assessor_id BIGINT,"
                + "emotion_stability TINYINT,sleep_quality TINYINT,"
                + "impulse_behavior TINYINT,cognitive_status TINYINT,"
                + "mental_risk_level VARCHAR(20) DEFAULT 'low',"
                + "assessment_time DATETIME NOT NULL,remark VARCHAR(500),"
                + "create_time DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + "update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                + "create_by BIGINT,update_by BIGINT,deleted TINYINT DEFAULT 0,"
                + "PRIMARY KEY (id),KEY idx_elderly_id (elderly_id),"
                + "KEY idx_assessment_time (assessment_time),KEY idx_mental_risk_level (mental_risk_level)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
            "CREATE TABLE IF NOT EXISTS mental_incident_report ("
                + "id BIGINT NOT NULL AUTO_INCREMENT,"
                + "elderly_id BIGINT NOT NULL,reporter_id BIGINT,incident_type VARCHAR(50),"
                + "severity_level VARCHAR(20) DEFAULT 'high',urgent TINYINT DEFAULT 0,"
                + "incident_time DATETIME,description TEXT,status TINYINT DEFAULT 0,"
                + "handler_id BIGINT,handle_remark VARCHAR(500),handle_time DATETIME,"
                + "remark VARCHAR(500),"
                + "create_time DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + "update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                + "create_by BIGINT,update_by BIGINT,deleted TINYINT DEFAULT 0,"
                + "PRIMARY KEY (id),KEY idx_elderly_id (elderly_id),"
                + "KEY idx_incident_time (incident_time),KEY idx_status (status)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );
    }

    private void addColumnIfMissing(Connection connection, String tableName, String columnName, String alterSql) {
        try {
            ResultSet rs = connection.getMetaData().getColumns(null, null, tableName, columnName);
            if (!rs.next()) {
                try (Statement st = connection.createStatement()) {
                    st.execute(alterSql);
                    log.info("[SchemaInit] 已补充字段 {}.{}", tableName, columnName);
                }
            }
            rs.close();
        } catch (Exception ex) {
            log.warn("[SchemaInit] 补充字段 {}.{} 失败（可忽略）: {}", tableName, columnName, ex.getMessage());
        }
    }
}
