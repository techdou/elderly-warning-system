package com.yjxt.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson 全局配置
 * 处理日期时间格式的序列化和反序列化
 */
@Configuration
public class JacksonConfig {

    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_TIME_PATTERN_SHORT = "yyyy-MM-dd HH:mm";
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final String TIME_PATTERN = "HH:mm:ss";

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        
        // LocalDateTime 序列化器（输出格式）
        javaTimeModule.addSerializer(LocalDateTime.class, 
                new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN)));
        
        // LocalDateTime 反序列化器（支持多种输入格式）
        javaTimeModule.addDeserializer(LocalDateTime.class, 
                new FlexibleLocalDateTimeDeserializer());
        
        // LocalDate 序列化/反序列化
        javaTimeModule.addSerializer(LocalDate.class, 
                new LocalDateSerializer(DateTimeFormatter.ofPattern(DATE_PATTERN)));
        javaTimeModule.addDeserializer(LocalDate.class, 
                new LocalDateDeserializer(DateTimeFormatter.ofPattern(DATE_PATTERN)));
        
        // LocalTime 序列化/反序列化
        javaTimeModule.addSerializer(LocalTime.class, 
                new LocalTimeSerializer(DateTimeFormatter.ofPattern(TIME_PATTERN)));
        javaTimeModule.addDeserializer(LocalTime.class, 
                new LocalTimeDeserializer(DateTimeFormatter.ofPattern(TIME_PATTERN)));
        
        objectMapper.registerModule(javaTimeModule);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 忽略未知属性，避免前端字段与后端不匹配时报错
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        return objectMapper;
    }
    
    /**
     * 灵活的 LocalDateTime 反序列化器
     * 支持多种日期时间格式：
     * - yyyy-MM-dd HH:mm:ss
     * - yyyy-MM-dd HH:mm
     * - yyyy-MM-ddTHH:mm:ss
     * - yyyy-MM-ddTHH:mm
     */
    public static class FlexibleLocalDateTimeDeserializer extends LocalDateTimeDeserializer {
        
        private static final DateTimeFormatter[] SUPPORTED_FORMATTERS = {
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
                DateTimeFormatter.ISO_LOCAL_DATE_TIME,
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),
                DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm")
        };
        
        public FlexibleLocalDateTimeDeserializer() {
            super(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        
        @Override
        protected LocalDateTime _fromString(com.fasterxml.jackson.core.JsonParser p, 
                                            com.fasterxml.jackson.databind.DeserializationContext ctxt, 
                                            String string) throws java.io.IOException {
            if (string == null || string.isEmpty()) {
                return null;
            }
            
            string = string.trim();
            
            // 尝试所有支持的格式
            for (DateTimeFormatter formatter : SUPPORTED_FORMATTERS) {
                try {
                    return LocalDateTime.parse(string, formatter);
                } catch (Exception ignored) {
                    // 继续尝试下一个格式
                }
            }
            
            // 如果所有格式都失败，抛出异常
            throw new com.fasterxml.jackson.databind.exc.InvalidFormatException(
                    p, 
                    "Cannot parse LocalDateTime: " + string + 
                    ". Supported formats: yyyy-MM-dd HH:mm:ss, yyyy-MM-dd HH:mm, ISO format",
                    string, 
                    LocalDateTime.class
            );
        }
    }
}
