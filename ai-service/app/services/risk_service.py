"""
风险评估服务 - 增强版
结合规则引擎和机器学习模型进行风险评估
"""
from typing import Dict, List, Any, Optional
from datetime import datetime
import time
import numpy as np

from app.database import get_db_session
from app.repositories.config_repository import ConfigRepository
from app.repositories.log_repository import LogRepository
from app.repositories.health_repository import HealthRepository
from app.services.model_service import ModelService


class RiskService:
    """风险评估服务 - 结合规则引擎与机器学习模型"""
    
    # 默认阈值（当数据库配置不可用时使用）
    DEFAULT_THRESHOLDS = {
        "blood_pressure": {
            "bp_high_normal_min": 90,
            "bp_high_normal_max": 120,
            "bp_high_elevated_max": 130,
            "bp_high_stage1_max": 140,
            "bp_high_crisis": 180,
            "bp_low_normal_min": 60,
            "bp_low_normal_max": 80,
            "bp_low_crisis": 120,
            "bp_crisis_score": 40,
            "bp_high_score": 25,
            "bp_elevated_score": 15,
            "bp_low_score": 20
        },
        "blood_sugar": {
            "bs_fasting_low": 3.9,
            "bs_fasting_normal_max": 6.1,
            "bs_fasting_elevated_max": 7.0,
            "bs_fasting_high_max": 11.1,
            "bs_postprandial_normal_max": 7.8,
            "bs_postprandial_elevated_max": 11.1,
            "bs_postprandial_high_max": 16.7,
            "bs_very_high_score": 35,
            "bs_high_score": 25,
            "bs_elevated_score": 15,
            "bs_low_score": 30
        },
        "heart_rate": {
            "hr_very_low": 50,
            "hr_low": 60,
            "hr_normal_max": 100,
            "hr_high": 120,
            "hr_very_high_score": 30,
            "hr_high_score": 15,
            "hr_very_low_score": 25,
            "hr_low_score": 10
        },
        "model": {
            "risk_level_high_threshold": 60,
            "risk_level_medium_threshold": 30,
            "age_factor_80_score": 10,
            "age_factor_70_score": 5,
            "hypertension_history_score": 5,
            "diabetes_history_score": 5,
            "heart_disease_history_score": 10
        }
    }
    
    # 缓存配置
    _config_cache: Optional[Dict[str, Any]] = None
    _cache_time: Optional[datetime] = None
    _cache_ttl = 300  # 缓存5分钟
    
    @classmethod
    def _get_config(cls, category: str, key: str, default: Any = None) -> Any:
        """获取配置值（带缓存）"""
        try:
            # 检查缓存是否有效
            now = datetime.now()
            if (cls._config_cache is None or 
                cls._cache_time is None or 
                (now - cls._cache_time).total_seconds() > cls._cache_ttl):
                # 刷新缓存
                with get_db_session() as db:
                    cls._config_cache = ConfigRepository.get_thresholds(db)
                    cls._cache_time = now
            
            # 从缓存获取
            if cls._config_cache and category in cls._config_cache:
                return cls._config_cache[category].get(key, default)
        except Exception:
            pass
        
        # 使用默认值
        if category in cls.DEFAULT_THRESHOLDS:
            return cls.DEFAULT_THRESHOLDS[category].get(key, default)
        return default
    
    @classmethod
    def assess_risk(
        cls,
        data: Dict[str, Any],
        trigger_source: str = "manual",
        log_enabled: bool = True
    ) -> Dict[str, Any]:
        """
        评估健康风险 - 结合规则引擎与机器学习模型
        
        评估策略：
        1. 规则引擎评估：基于医学阈值的规则判断
        2. 机器学习预测：使用逻辑回归+决策树模型
        3. 综合评估：加权融合两者结果
        
        Args:
            data: 健康数据
            trigger_source: 触发来源（manual, auto, followup）
            log_enabled: 是否记录日志
            
        Returns:
            风险评估结果
        """
        start_time = time.time()
        
        risk_factors = []
        suggestions = []
        rule_score = 0
        need_alert = False
        alert_type = None
        
        elderly_id = data.get("elderly_id", 0)
        
        # ==================== 第一阶段：规则引擎评估 ====================
        
        # 评估血压风险
        bp_high = data.get("blood_pressure_high")
        bp_low = data.get("blood_pressure_low")
        if bp_high and bp_low:
            bp_risk = cls._assess_blood_pressure(bp_high, bp_low)
            rule_score += bp_risk["score"]
            if bp_risk["factors"]:
                risk_factors.extend(bp_risk["factors"])
                suggestions.extend(bp_risk["suggestions"])
            if bp_risk["need_alert"]:
                need_alert = True
                alert_type = "blood_pressure"
        
        # 评估血糖风险
        blood_sugar = data.get("blood_sugar")
        bs_type = data.get("blood_sugar_type", 1)
        if blood_sugar:
            bs_risk = cls._assess_blood_sugar(blood_sugar, bs_type)
            rule_score += bs_risk["score"]
            if bs_risk["factors"]:
                risk_factors.extend(bs_risk["factors"])
                suggestions.extend(bs_risk["suggestions"])
            if bs_risk["need_alert"]:
                need_alert = True
                alert_type = alert_type or "blood_sugar"
        
        # 评估心率风险
        heart_rate = data.get("heart_rate")
        if heart_rate:
            hr_risk = cls._assess_heart_rate(heart_rate)
            rule_score += hr_risk["score"]
            if hr_risk["factors"]:
                risk_factors.extend(hr_risk["factors"])
                suggestions.extend(hr_risk["suggestions"])
            if hr_risk["need_alert"]:
                need_alert = True
                alert_type = alert_type or "heart_rate"
        
        # 考虑既往病史
        has_hypertension = data.get("has_hypertension", False)
        has_diabetes = data.get("has_diabetes", False)
        has_heart_disease = data.get("has_heart_disease", False)
        
        if has_hypertension:
            history_score = cls._get_config("model", "hypertension_history_score", 5)
            rule_score += history_score
        if has_diabetes:
            history_score = cls._get_config("model", "diabetes_history_score", 5)
            rule_score += history_score
        if has_heart_disease:
            history_score = cls._get_config("model", "heart_disease_history_score", 10)
            rule_score += history_score
        
        # 考虑年龄因素
        age = data.get("age", 70)
        if age >= 80:
            age_score = cls._get_config("model", "age_factor_80_score", 10)
            rule_score += age_score
        elif age >= 70:
            age_score = cls._get_config("model", "age_factor_70_score", 5)
            rule_score += age_score
        
        rule_score = min(rule_score, 100)
        
        # 规则引擎风险等级
        high_threshold = cls._get_config("model", "risk_level_high_threshold", 60)
        medium_threshold = cls._get_config("model", "risk_level_medium_threshold", 30)
        
        if rule_score >= high_threshold:
            rule_level = "high"
        elif rule_score >= medium_threshold:
            rule_level = "medium"
        else:
            rule_level = "low"
        
        # ==================== 第二阶段：机器学习模型预测 ====================
        
        ml_prediction = None
        try:
            if bp_high and bp_low and blood_sugar and heart_rate:
                ml_prediction = ModelService.predict_risk(
                    bp_high=int(bp_high),
                    bp_low=int(bp_low),
                    blood_sugar=float(blood_sugar),
                    heart_rate=int(heart_rate),
                    age=int(age),
                    has_hypertension=bool(has_hypertension),
                    has_diabetes=bool(has_diabetes),
                    has_heart_disease=bool(has_heart_disease)
                )
        except Exception as e:
            print(f"[ML] 机器学习模型预测失败: {e}")
            ml_prediction = None
        
        # ==================== 第三阶段：综合评估 ====================
        
        if ml_prediction:
            ml_level = ml_prediction["predicted_level"]
            ml_confidence = ml_prediction["confidence"]
            ml_proba = ml_prediction["probabilities"]
            
            # 将风险等级转换为数值
            level_to_score = {"low": 0, "medium": 1, "high": 2}
            score_to_level = {0: "low", 1: "medium", 2: "high"}
            
            rule_level_score = level_to_score[rule_level]
            ml_level_score = level_to_score[ml_level]
            
            # 加权融合：规则权重0.4，ML权重0.6（ML置信度高时权重更大）
            if ml_confidence >= 0.7:
                rule_weight = 0.35
                ml_weight = 0.65
            elif ml_confidence >= 0.5:
                rule_weight = 0.45
                ml_weight = 0.55
            else:
                rule_weight = 0.6
                ml_weight = 0.4
            
            combined_score = rule_level_score * rule_weight + ml_level_score * ml_weight
            final_level_score = round(combined_score)
            final_level = score_to_level[final_level_score]
            
            # 计算综合风险分数（0-100）
            ml_score = ml_proba["high"] * 100 * 0.7 + ml_proba["medium"] * 50 * 0.3
            final_score = rule_score * rule_weight + ml_score * ml_weight
            final_score = min(max(final_score, 0), 100)
            
            # 如果ML预测为高风险且置信度高，强制升级
            if ml_level == "high" and ml_confidence >= 0.7 and final_level != "high":
                final_level = "high"
                risk_factors.append(f"机器学习模型预测为高风险（置信度{ml_confidence:.1%}）")
            
        else:
            # 如果ML预测失败，仅使用规则结果
            final_level = rule_level
            final_score = rule_score
            ml_proba = None
        
        # 添加通用建议
        if not suggestions:
            suggestions.append("继续保持良好的生活习惯")
            suggestions.append("定期监测健康指标")
        
        # 计算执行时间
        execution_time = int((time.time() - start_time) * 1000)
        
        result = {
            "risk_level": final_level,
            "risk_score": round(final_score, 1),
            "risk_factors": risk_factors,
            "suggestions": suggestions,
            "need_alert": need_alert,
            "alert_type": alert_type,
            # 评估详情
            "assessment_details": {
                "rule_engine": {
                    "level": rule_level,
                    "score": round(rule_score, 1)
                },
                "ml_model": {
                    "level": ml_prediction["predicted_level"] if ml_prediction else None,
                    "confidence": ml_prediction["confidence"] if ml_prediction else None,
                    "probabilities": ml_prediction["probabilities"] if ml_prediction else None,
                    "model_details": ml_prediction.get("model_details") if ml_prediction else None
                } if ml_prediction else None,
                "fusion_method": "weighted_average"
            }
        }
        
        # 记录评估日志
        if log_enabled and elderly_id:
            try:
                with get_db_session() as db:
                    LogRepository.create_assessment_log(
                        db,
                        elderly_id=elderly_id,
                        assessment_type="risk_assessment",
                        input_data=data,
                        result_data=result,
                        risk_level=final_level,
                        risk_score=final_score,
                        execution_time=execution_time,
                        trigger_source=trigger_source,
                        triggered_alert=need_alert
                    )
            except Exception as e:
                # 日志记录失败不影响主流程
                print(f"记录评估日志失败: {e}")
        
        return result
    
    @classmethod
    def _assess_blood_pressure(cls, high: int, low: int) -> Dict[str, Any]:
        """评估血压风险"""
        result = {"score": 0, "factors": [], "suggestions": [], "need_alert": False}
        
        # 获取配置
        crisis_threshold = cls._get_config("blood_pressure", "bp_high_crisis", 180)
        low_crisis = cls._get_config("blood_pressure", "bp_low_crisis", 120)
        stage1_max = cls._get_config("blood_pressure", "bp_high_stage1_max", 140)
        low_stage1 = cls._get_config("blood_pressure", "bp_low_stage1_max", 90)
        elevated_max = cls._get_config("blood_pressure", "bp_high_elevated_max", 130)
        low_normal = cls._get_config("blood_pressure", "bp_low_normal_max", 80)
        normal_min = cls._get_config("blood_pressure", "bp_high_normal_min", 90)
        low_min = cls._get_config("blood_pressure", "bp_low_normal_min", 60)
        
        crisis_score = cls._get_config("blood_pressure", "bp_crisis_score", 40)
        high_score = cls._get_config("blood_pressure", "bp_high_score", 25)
        elevated_score = cls._get_config("blood_pressure", "bp_elevated_score", 15)
        low_score = cls._get_config("blood_pressure", "bp_low_score", 20)
        
        if high >= crisis_threshold or low >= low_crisis:
            result["score"] = crisis_score
            result["factors"].append(f"血压危急值：{high}/{low}mmHg")
            result["suggestions"].append("立即就医或拨打急救电话")
            result["need_alert"] = True
        elif high >= stage1_max or low >= low_stage1:
            result["score"] = high_score
            result["factors"].append(f"血压偏高：{high}/{low}mmHg")
            result["suggestions"].append("建议咨询医生调整用药")
            result["suggestions"].append("减少盐分摄入，适当运动")
            result["need_alert"] = True
        elif high >= elevated_max or low >= low_normal:
            result["score"] = elevated_score
            result["factors"].append(f"血压临界偏高：{high}/{low}mmHg")
            result["suggestions"].append("注意饮食控制，增加运动")
        elif high < normal_min or low < low_min:
            result["score"] = low_score
            result["factors"].append(f"血压偏低：{high}/{low}mmHg")
            result["suggestions"].append("注意是否有头晕等不适症状")
            result["need_alert"] = True
        
        return result
    
    @classmethod
    def _assess_blood_sugar(cls, value: float, sugar_type: int) -> Dict[str, Any]:
        """评估血糖风险"""
        result = {"score": 0, "factors": [], "suggestions": [], "need_alert": False}
        
        type_name = "空腹" if sugar_type == 1 else "餐后"
        prefix = "bs_fasting" if sugar_type == 1 else "bs_postprandial"
        
        # 获取阈值配置
        low_threshold = cls._get_config("blood_sugar", f"{prefix}_low", 3.9)
        normal_max = cls._get_config("blood_sugar", f"{prefix}_normal_max", 6.1 if sugar_type == 1 else 7.8)
        elevated_max = cls._get_config("blood_sugar", f"{prefix}_elevated_max", 7.0 if sugar_type == 1 else 11.1)
        high_max = cls._get_config("blood_sugar", f"{prefix}_high_max", 11.1 if sugar_type == 1 else 16.7)
        
        very_high_score = cls._get_config("blood_sugar", "bs_very_high_score", 35)
        high_score = cls._get_config("blood_sugar", "bs_high_score", 25)
        elevated_score = cls._get_config("blood_sugar", "bs_elevated_score", 15)
        low_score = cls._get_config("blood_sugar", "bs_low_score", 30)
        
        if value >= high_max:
            result["score"] = very_high_score
            result["factors"].append(f"{type_name}血糖严重偏高：{value}mmol/L")
            result["suggestions"].append("立即就医检查")
            result["need_alert"] = True
        elif value >= elevated_max:
            result["score"] = high_score
            result["factors"].append(f"{type_name}血糖偏高：{value}mmol/L")
            result["suggestions"].append("建议咨询医生调整治疗方案")
            result["need_alert"] = True
        elif value >= normal_max:
            result["score"] = elevated_score
            result["factors"].append(f"{type_name}血糖临界偏高：{value}mmol/L")
            result["suggestions"].append("控制饮食，减少糖分摄入")
        elif value < low_threshold:
            result["score"] = low_score
            result["factors"].append(f"血糖过低：{value}mmol/L")
            result["suggestions"].append("立即进食含糖食物")
            result["need_alert"] = True
        
        return result
    
    @classmethod
    def _assess_heart_rate(cls, value: int) -> Dict[str, Any]:
        """评估心率风险"""
        result = {"score": 0, "factors": [], "suggestions": [], "need_alert": False}
        
        # 获取配置
        very_high = cls._get_config("heart_rate", "hr_high", 120)
        high = cls._get_config("heart_rate", "hr_normal_max", 100)
        low = cls._get_config("heart_rate", "hr_low", 60)
        very_low = cls._get_config("heart_rate", "hr_very_low", 50)
        
        very_high_score = cls._get_config("heart_rate", "hr_very_high_score", 30)
        high_score = cls._get_config("heart_rate", "hr_high_score", 15)
        very_low_score = cls._get_config("heart_rate", "hr_very_low_score", 25)
        low_score = cls._get_config("heart_rate", "hr_low_score", 10)
        
        if value >= very_high:
            result["score"] = very_high_score
            result["factors"].append(f"心率过快：{value}次/分")
            result["suggestions"].append("注意休息，如持续过快请就医")
            result["need_alert"] = True
        elif value >= high:
            result["score"] = high_score
            result["factors"].append(f"心率偏快：{value}次/分")
            result["suggestions"].append("注意休息，避免剧烈活动")
        elif value < very_low:
            result["score"] = very_low_score
            result["factors"].append(f"心率过慢：{value}次/分")
            result["suggestions"].append("如有头晕等不适请就医")
            result["need_alert"] = True
        elif value < low:
            result["score"] = low_score
            result["factors"].append(f"心率偏慢：{value}次/分")
        
        return result
    
    @classmethod
    def get_thresholds(cls) -> Dict[str, Any]:
        """获取阈值配置"""
        try:
            with get_db_session() as db:
                return ConfigRepository.get_thresholds(db)
        except Exception:
            return cls.DEFAULT_THRESHOLDS
    
    @classmethod
    def clear_cache(cls):
        """清除配置缓存"""
        cls._config_cache = None
        cls._cache_time = None
