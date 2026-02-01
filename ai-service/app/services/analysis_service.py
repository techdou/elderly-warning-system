"""
健康分析服务 - 增强版
对接真实数据库数据
"""
from typing import Dict, List, Any, Optional
import numpy as np
from datetime import datetime, timedelta
from decimal import Decimal

from app.database import get_db_session
from app.repositories.health_repository import HealthRepository
from app.repositories.log_repository import LogRepository


class AnalysisService:
    """健康分析服务"""
    
    @classmethod
    def analyze_trend(
        cls,
        elderly_id: int,
        indicator: str,
        days: int,
        log_enabled: bool = True
    ) -> Dict[str, Any]:
        """
        分析健康指标趋势
        
        Args:
            elderly_id: 老年人ID
            indicator: 指标类型（blood_pressure, blood_sugar, heart_rate）
            days: 分析天数
            log_enabled: 是否记录日志
            
        Returns:
            趋势分析结果
        """
        import time
        start_time = time.time()
        
        try:
            with get_db_session() as db:
                # 从数据库获取真实数据
                records = HealthRepository.get_indicator_values(
                    db, elderly_id, indicator, days
                )
                
                if not records:
                    return cls._empty_trend_result(indicator, days)
                
                # 提取数值
                values = np.array([r["value"] for r in records])
                
                # 计算统计指标
                average = float(np.mean(values))
                max_value = float(np.max(values))
                min_value = float(np.min(values))
                std_deviation = float(np.std(values)) if len(values) > 1 else 0
                
                # 判断趋势
                trend, analysis = cls._analyze_trend_direction(
                    values, indicator, average, std_deviation
                )
                
                # 生成警告
                warning = cls._generate_warning(indicator, average)
                
                result = {
                    "trend": trend,
                    "average": round(average, 1),
                    "max_value": round(max_value, 1),
                    "min_value": round(min_value, 1),
                    "std_deviation": round(std_deviation, 2),
                    "data_count": len(values),
                    "analysis": analysis,
                    "warning": warning
                }
                
                # 记录日志
                if log_enabled:
                    execution_time = int((time.time() - start_time) * 1000)
                    try:
                        LogRepository.create_assessment_log(
                            db,
                            elderly_id=elderly_id,
                            assessment_type="trend_analysis",
                            input_data={"indicator": indicator, "days": days},
                            result_data=result,
                            risk_level="medium" if warning else "low",
                            risk_score=0,
                            execution_time=execution_time,
                            trigger_source="manual",
                            triggered_alert=bool(warning)
                        )
                    except Exception:
                        pass
                
                return result
                
        except Exception as e:
            # 如果数据库查询失败，返回空结果
            return cls._empty_trend_result(indicator, days, str(e))
    
    @classmethod
    def _analyze_trend_direction(
        cls,
        values: np.ndarray,
        indicator: str,
        average: float,
        std_deviation: float
    ) -> tuple:
        """分析趋势方向"""
        indicator_names = {
            "blood_pressure": "血压",
            "blood_sugar": "血糖",
            "heart_rate": "心率"
        }
        name = indicator_names.get(indicator, indicator)
        
        if len(values) >= 7:
            recent = values[-7:]
            early = values[:7] if len(values) >= 14 else values[:len(values)//2]
            diff = np.mean(recent) - np.mean(early)
            
            if diff > std_deviation and std_deviation > 0:
                trend = "increasing"
                analysis = f"{name}指标呈上升趋势，近期平均值较早期上升了{abs(diff):.1f}"
            elif diff < -std_deviation and std_deviation > 0:
                trend = "decreasing"
                analysis = f"{name}指标呈下降趋势，近期平均值较早期下降了{abs(diff):.1f}"
            elif std_deviation > average * 0.15:
                trend = "fluctuating"
                analysis = f"{name}指标波动较大，标准差为{std_deviation:.1f}"
            else:
                trend = "stable"
                analysis = f"{name}指标保持稳定，平均值为{average:.1f}"
        else:
            trend = "stable"
            analysis = f"数据量不足（{len(values)}条），当前平均值为{average:.1f}"
        
        return trend, analysis
    
    @classmethod
    def _generate_warning(cls, indicator: str, average: float) -> Optional[str]:
        """生成警告信息"""
        if indicator == "blood_pressure" and average > 140:
            return "平均血压偏高，建议关注"
        elif indicator == "blood_sugar" and average > 7.0:
            return "平均血糖偏高，建议关注"
        elif indicator == "heart_rate" and (average > 100 or average < 60):
            return "心率异常，建议关注"
        return None
    
    @classmethod
    def _empty_trend_result(
        cls,
        indicator: str,
        days: int,
        error: str = None
    ) -> Dict[str, Any]:
        """返回空的趋势结果"""
        return {
            "trend": "unknown",
            "average": 0,
            "max_value": 0,
            "min_value": 0,
            "std_deviation": 0,
            "data_count": 0,
            "analysis": f"近{days}天内没有{indicator}的记录数据" + (f"（{error}）" if error else ""),
            "warning": None
        }
    
    @classmethod
    def predict_indicator(
        cls,
        elderly_id: int,
        indicator: str,
        days_ahead: int
    ) -> Dict[str, Any]:
        """
        预测未来健康指标
        
        使用简单的线性回归进行预测
        """
        try:
            with get_db_session() as db:
                # 获取历史数据
                records = HealthRepository.get_indicator_values(
                    db, elderly_id, indicator, days=30
                )
                
                if len(records) < 7:
                    return {
                        "predictions": [],
                        "trend_coefficient": 0,
                        "base_value": 0,
                        "confidence": 0,
                        "note": "历史数据不足，无法进行预测（需要至少7条记录）"
                    }
                
                # 提取数值和时间
                values = np.array([r["value"] for r in records])
                x = np.arange(len(values))
                
                # 线性回归
                coeffs = np.polyfit(x, values, 1)
                
                # 预测未来值
                future_x = np.arange(len(values), len(values) + days_ahead)
                predictions = np.polyval(coeffs, future_x)
                
                # 计算置信度（基于R²）
                y_pred = np.polyval(coeffs, x)
                ss_res = np.sum((values - y_pred) ** 2)
                ss_tot = np.sum((values - np.mean(values)) ** 2)
                r_squared = 1 - (ss_res / ss_tot) if ss_tot > 0 else 0
                confidence = max(0, min(1, r_squared))
                
                return {
                    "predictions": [round(float(p), 1) for p in predictions],
                    "trend_coefficient": round(float(coeffs[0]), 4),
                    "base_value": round(float(coeffs[1]), 1),
                    "confidence": round(confidence, 2),
                    "data_points": len(values),
                    "note": "预测基于线性回归模型，仅供参考"
                }
                
        except Exception as e:
            return {
                "predictions": [],
                "trend_coefficient": 0,
                "base_value": 0,
                "confidence": 0,
                "note": f"预测失败：{str(e)}"
            }
    
    @classmethod
    def generate_report(
        cls,
        elderly_id: int,
        days: int,
        log_enabled: bool = True
    ) -> Dict[str, Any]:
        """
        生成健康报告
        """
        import time
        start_time = time.time()
        
        try:
            with get_db_session() as db:
                # 分析各项指标
                bp_trend = cls.analyze_trend(elderly_id, "blood_pressure", days, log_enabled=False)
                bs_trend = cls.analyze_trend(elderly_id, "blood_sugar", days, log_enabled=False)
                hr_trend = cls.analyze_trend(elderly_id, "heart_rate", days, log_enabled=False)
                
                # 获取老年人基本信息
                elderly_info = HealthRepository.get_elderly_info(db, elderly_id)
                
                # 综合评估
                warnings = []
                if bp_trend.get("warning"):
                    warnings.append(bp_trend["warning"])
                if bs_trend.get("warning"):
                    warnings.append(bs_trend["warning"])
                if hr_trend.get("warning"):
                    warnings.append(hr_trend["warning"])
                
                # 生成综合建议
                suggestions = cls._generate_suggestions(bp_trend, bs_trend, hr_trend)
                
                # 计算综合健康评分
                health_score = cls._calculate_health_score(bp_trend, bs_trend, hr_trend)
                
                # 确定整体状态
                if len(warnings) >= 2:
                    overall_status = "需要重点关注"
                elif len(warnings) == 1:
                    overall_status = "需要关注"
                else:
                    overall_status = "良好"
                
                result = {
                    "elderlyId": elderly_id,
                    "elderlyName": elderly_info.name if elderly_info else None,
                    "period": f"近{days}天",
                    "generatedAt": datetime.now().isoformat(),
                    "healthScore": health_score,
                    "overallStatus": overall_status,
                    "indicators": {
                        "bloodPressure": bp_trend,
                        "bloodSugar": bs_trend,
                        "heartRate": hr_trend
                    },
                    "warnings": warnings,
                    "suggestions": suggestions,
                    "dataCompleteness": cls._calculate_data_completeness(bp_trend, bs_trend, hr_trend, days)
                }
                
                # 记录日志
                if log_enabled:
                    execution_time = int((time.time() - start_time) * 1000)
                    try:
                        LogRepository.create_assessment_log(
                            db,
                            elderly_id=elderly_id,
                            assessment_type="health_report",
                            input_data={"days": days},
                            result_data=result,
                            risk_level="high" if len(warnings) >= 2 else ("medium" if warnings else "low"),
                            risk_score=100 - health_score,
                            execution_time=execution_time,
                            trigger_source="manual",
                            triggered_alert=bool(warnings)
                        )
                    except Exception:
                        pass
                
                return result
                
        except Exception as e:
            return {
                "elderlyId": elderly_id,
                "period": f"近{days}天",
                "generatedAt": datetime.now().isoformat(),
                "error": str(e),
                "overallStatus": "数据获取失败"
            }
    
    @classmethod
    def _generate_suggestions(
        cls,
        bp_trend: Dict,
        bs_trend: Dict,
        hr_trend: Dict
    ) -> List[str]:
        """生成综合建议"""
        suggestions = []
        
        if bp_trend.get("trend") == "increasing":
            suggestions.append("血压有上升趋势，建议减少盐分摄入，适当增加运动")
        elif bp_trend.get("trend") == "fluctuating":
            suggestions.append("血压波动较大，建议保持规律作息，减少情绪波动")
        
        if bs_trend.get("trend") == "increasing":
            suggestions.append("血糖有上升趋势，建议控制饮食，减少糖分摄入")
        elif bs_trend.get("trend") == "fluctuating":
            suggestions.append("血糖波动较大，建议规律饮食，按时服药")
        
        if hr_trend.get("trend") == "fluctuating":
            suggestions.append("心率波动较大，建议保持规律作息，避免剧烈运动")
        
        if not suggestions:
            suggestions.append("各项指标保持稳定，请继续保持良好的生活习惯")
        
        suggestions.append("建议定期监测健康指标，如有不适请及时就医")
        
        return suggestions
    
    @classmethod
    def _calculate_health_score(
        cls,
        bp_trend: Dict,
        bs_trend: Dict,
        hr_trend: Dict
    ) -> int:
        """计算综合健康评分（0-100）"""
        score = 100
        
        # 血压评分
        bp_avg = bp_trend.get("average", 0)
        if bp_avg > 0:
            if bp_avg >= 180:
                score -= 30
            elif bp_avg >= 140:
                score -= 20
            elif bp_avg >= 130:
                score -= 10
            elif bp_avg < 90:
                score -= 15
        
        # 血糖评分
        bs_avg = bs_trend.get("average", 0)
        if bs_avg > 0:
            if bs_avg >= 11.1:
                score -= 25
            elif bs_avg >= 7.0:
                score -= 15
            elif bs_avg >= 6.1:
                score -= 5
            elif bs_avg < 3.9:
                score -= 20
        
        # 心率评分
        hr_avg = hr_trend.get("average", 0)
        if hr_avg > 0:
            if hr_avg >= 120:
                score -= 20
            elif hr_avg >= 100:
                score -= 10
            elif hr_avg < 50:
                score -= 15
            elif hr_avg < 60:
                score -= 5
        
        # 趋势扣分
        for trend_data in [bp_trend, bs_trend, hr_trend]:
            if trend_data.get("trend") == "increasing":
                score -= 5
            elif trend_data.get("trend") == "fluctuating":
                score -= 3
        
        return max(0, min(100, score))
    
    @classmethod
    def _calculate_data_completeness(
        cls,
        bp_trend: Dict,
        bs_trend: Dict,
        hr_trend: Dict,
        days: int
    ) -> Dict[str, Any]:
        """计算数据完整度"""
        bp_count = bp_trend.get("data_count", 0)
        bs_count = bs_trend.get("data_count", 0)
        hr_count = hr_trend.get("data_count", 0)
        
        # 假设每天应该有1条记录
        expected = days
        
        return {
            "bloodPressure": {
                "count": bp_count,
                "expected": expected,
                "rate": round(min(bp_count / expected * 100, 100), 1) if expected > 0 else 0
            },
            "bloodSugar": {
                "count": bs_count,
                "expected": expected,
                "rate": round(min(bs_count / expected * 100, 100), 1) if expected > 0 else 0
            },
            "heartRate": {
                "count": hr_count,
                "expected": expected,
                "rate": round(min(hr_count / expected * 100, 100), 1) if expected > 0 else 0
            },
            "overall": round(
                min((bp_count + bs_count + hr_count) / (expected * 3) * 100, 100), 1
            ) if expected > 0 else 0
        }
