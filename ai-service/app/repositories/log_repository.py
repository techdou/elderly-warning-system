"""
日志数据仓库
"""
from typing import List, Optional, Dict, Any
from datetime import datetime, date, timedelta
from sqlalchemy import func, and_, desc
from sqlalchemy.orm import Session
from decimal import Decimal

from app.models.ai_models import AiAssessmentLog, AiModelOptimization, AiModelStats


class LogRepository:
    """日志数据仓库"""
    
    @staticmethod
    def create_assessment_log(
        db: Session,
        elderly_id: int,
        assessment_type: str,
        input_data: Dict[str, Any],
        result_data: Dict[str, Any],
        risk_level: str,
        risk_score: float,
        execution_time: int,
        trigger_source: str = "manual",
        triggered_alert: bool = False,
        alert_event_id: Optional[int] = None
    ) -> AiAssessmentLog:
        """
        创建评估日志
        """
        # 获取模型版本
        from app.repositories.config_repository import ConfigRepository
        model_version = ConfigRepository.get_config_value(db, "model_version", "1.0.0")
        
        log = AiAssessmentLog(
            elderly_id=elderly_id,
            assessment_type=assessment_type,
            input_data=input_data,
            result_data=result_data,
            risk_level=risk_level,
            risk_score=Decimal(str(risk_score)),
            model_version=model_version,
            execution_time=execution_time,
            trigger_source=trigger_source,
            triggered_alert=1 if triggered_alert else 0,
            alert_event_id=alert_event_id
        )
        
        db.add(log)
        db.commit()
        db.refresh(log)
        
        # 更新统计
        LogRepository.update_daily_stats(
            db,
            assessment_type=assessment_type,
            risk_level=risk_level,
            risk_score=risk_score,
            execution_time=execution_time,
            triggered_alert=triggered_alert
        )
        
        return log
    
    @staticmethod
    def get_assessment_logs(
        db: Session,
        elderly_id: Optional[int] = None,
        assessment_type: Optional[str] = None,
        risk_level: Optional[str] = None,
        start_date: Optional[datetime] = None,
        end_date: Optional[datetime] = None,
        page: int = 1,
        page_size: int = 20
    ) -> Dict[str, Any]:
        """
        查询评估日志
        """
        query = db.query(AiAssessmentLog)
        
        if elderly_id:
            query = query.filter(AiAssessmentLog.elderly_id == elderly_id)
        if assessment_type:
            query = query.filter(AiAssessmentLog.assessment_type == assessment_type)
        if risk_level:
            query = query.filter(AiAssessmentLog.risk_level == risk_level)
        if start_date:
            query = query.filter(AiAssessmentLog.create_time >= start_date)
        if end_date:
            query = query.filter(AiAssessmentLog.create_time <= end_date)
        
        total = query.count()
        
        logs = query.order_by(desc(AiAssessmentLog.create_time))\
            .offset((page - 1) * page_size)\
            .limit(page_size)\
            .all()
        
        return {
            "total": total,
            "page": page,
            "pageSize": page_size,
            "records": [log.to_dict() for log in logs]
        }
    
    @staticmethod
    def update_daily_stats(
        db: Session,
        assessment_type: str,
        risk_level: str,
        risk_score: float,
        execution_time: int,
        triggered_alert: bool
    ):
        """更新每日统计"""
        today = date.today()
        
        # 查找或创建今日统计记录
        stats = db.query(AiModelStats).filter(
            and_(
                AiModelStats.stat_date == today,
                AiModelStats.assessment_type == assessment_type
            )
        ).first()
        
        if not stats:
            stats = AiModelStats(
                stat_date=today,
                assessment_type=assessment_type,
                total_count=0,
                low_risk_count=0,
                medium_risk_count=0,
                high_risk_count=0,
                alert_triggered_count=0,
                avg_execution_time=0,
                avg_risk_score=Decimal("0")
            )
            db.add(stats)
        
        # 更新统计
        stats.total_count += 1
        
        if risk_level == "low":
            stats.low_risk_count += 1
        elif risk_level == "medium":
            stats.medium_risk_count += 1
        elif risk_level == "high":
            stats.high_risk_count += 1
        
        if triggered_alert:
            stats.alert_triggered_count += 1
        
        # 更新平均值（增量计算）
        n = stats.total_count
        if stats.avg_execution_time:
            stats.avg_execution_time = int(
                (stats.avg_execution_time * (n - 1) + execution_time) / n
            )
        else:
            stats.avg_execution_time = execution_time
        
        if stats.avg_risk_score:
            current_avg = float(stats.avg_risk_score)
            new_avg = (current_avg * (n - 1) + risk_score) / n
            stats.avg_risk_score = Decimal(str(round(new_avg, 2)))
        else:
            stats.avg_risk_score = Decimal(str(round(risk_score, 2)))
        
        db.commit()
    
    @staticmethod
    def get_model_stats(
        db: Session,
        start_date: Optional[date] = None,
        end_date: Optional[date] = None,
        assessment_type: Optional[str] = None
    ) -> Dict[str, Any]:
        """获取模型统计信息"""
        if not start_date:
            start_date = date.today() - timedelta(days=30)
        if not end_date:
            end_date = date.today()
        
        query = db.query(AiModelStats).filter(
            and_(
                AiModelStats.stat_date >= start_date,
                AiModelStats.stat_date <= end_date
            )
        )
        
        if assessment_type:
            query = query.filter(AiModelStats.assessment_type == assessment_type)
        
        stats_list = query.order_by(AiModelStats.stat_date.asc()).all()
        
        # 计算汇总数据
        total_count = sum(s.total_count for s in stats_list)
        low_count = sum(s.low_risk_count for s in stats_list)
        medium_count = sum(s.medium_risk_count for s in stats_list)
        high_count = sum(s.high_risk_count for s in stats_list)
        alert_count = sum(s.alert_triggered_count for s in stats_list)
        
        avg_score = 0
        avg_time = 0
        if stats_list:
            valid_scores = [float(s.avg_risk_score) for s in stats_list if s.avg_risk_score]
            valid_times = [s.avg_execution_time for s in stats_list if s.avg_execution_time]
            if valid_scores:
                avg_score = sum(valid_scores) / len(valid_scores)
            if valid_times:
                avg_time = sum(valid_times) / len(valid_times)
        
        return {
            "summary": {
                "totalCount": total_count,
                "lowRiskCount": low_count,
                "mediumRiskCount": medium_count,
                "highRiskCount": high_count,
                "alertTriggeredCount": alert_count,
                "avgRiskScore": round(avg_score, 2),
                "avgExecutionTime": int(avg_time),
                "lowRiskRate": round(low_count / total_count * 100, 1) if total_count > 0 else 0,
                "highRiskRate": round(high_count / total_count * 100, 1) if total_count > 0 else 0,
                "alertRate": round(alert_count / total_count * 100, 1) if total_count > 0 else 0
            },
            "daily": [s.to_dict() for s in stats_list]
        }
    
    @staticmethod
    def create_optimization_log(
        db: Session,
        model_name: str,
        operation_type: str,
        before_params: Dict[str, Any],
        after_params: Dict[str, Any],
        change_reason: Optional[str] = None,
        effect_description: Optional[str] = None,
        operator_id: Optional[int] = None,
        operator_name: Optional[str] = None,
        remark: Optional[str] = None
    ) -> AiModelOptimization:
        """创建优化记录"""
        log = AiModelOptimization(
            model_name=model_name,
            operation_type=operation_type,
            before_params=before_params,
            after_params=after_params,
            change_reason=change_reason,
            effect_description=effect_description,
            operator_id=operator_id,
            operator_name=operator_name,
            remark=remark
        )
        
        db.add(log)
        db.commit()
        db.refresh(log)
        
        return log
    
    @staticmethod
    def get_optimization_logs(
        db: Session,
        model_name: Optional[str] = None,
        operation_type: Optional[str] = None,
        page: int = 1,
        page_size: int = 20
    ) -> Dict[str, Any]:
        """查询优化记录"""
        query = db.query(AiModelOptimization)
        
        if model_name:
            query = query.filter(AiModelOptimization.model_name == model_name)
        if operation_type:
            query = query.filter(AiModelOptimization.operation_type == operation_type)
        
        total = query.count()
        
        logs = query.order_by(desc(AiModelOptimization.create_time))\
            .offset((page - 1) * page_size)\
            .limit(page_size)\
            .all()
        
        return {
            "total": total,
            "page": page,
            "pageSize": page_size,
            "records": [log.to_dict() for log in logs]
        }
