"""
健康数据仓库
"""
from typing import List, Optional, Dict, Any
from datetime import datetime, timedelta
from sqlalchemy import func, and_, desc
from sqlalchemy.orm import Session

from app.models.health_models import HealthRecord, ElderlyInfo, ElderlyChronicDisease


class HealthRepository:
    """健康数据仓库"""
    
    @staticmethod
    def get_health_records(
        db: Session,
        elderly_id: int,
        days: int = 30,
        indicator: Optional[str] = None
    ) -> List[HealthRecord]:
        """
        获取健康记录
        
        Args:
            db: 数据库会话
            elderly_id: 老年人ID
            days: 天数
            indicator: 指定指标（可选）
            
        Returns:
            健康记录列表
        """
        start_date = datetime.now() - timedelta(days=days)
        
        query = db.query(HealthRecord).filter(
            and_(
                HealthRecord.elderly_id == elderly_id,
                HealthRecord.record_time >= start_date,
                HealthRecord.deleted == 0
            )
        ).order_by(HealthRecord.record_time.asc())
        
        return query.all()
    
    @staticmethod
    def get_indicator_values(
        db: Session,
        elderly_id: int,
        indicator: str,
        days: int = 30
    ) -> List[Dict[str, Any]]:
        """
        获取指定指标的历史值
        
        Args:
            db: 数据库会话
            elderly_id: 老年人ID
            indicator: 指标名称（blood_pressure, blood_sugar, heart_rate）
            days: 天数
            
        Returns:
            指标值列表
        """
        start_date = datetime.now() - timedelta(days=days)
        
        # 根据指标类型选择字段
        if indicator == "blood_pressure":
            columns = [
                HealthRecord.record_time,
                HealthRecord.blood_pressure_high,
                HealthRecord.blood_pressure_low
            ]
        elif indicator == "blood_sugar":
            columns = [
                HealthRecord.record_time,
                HealthRecord.blood_sugar,
                HealthRecord.blood_sugar_type
            ]
        elif indicator == "heart_rate":
            columns = [
                HealthRecord.record_time,
                HealthRecord.heart_rate
            ]
        else:
            columns = [HealthRecord.record_time]
        
        records = db.query(*columns).filter(
            and_(
                HealthRecord.elderly_id == elderly_id,
                HealthRecord.record_time >= start_date,
                HealthRecord.deleted == 0
            )
        ).order_by(HealthRecord.record_time.asc()).all()
        
        # 转换为字典列表
        results = []
        for record in records:
            if indicator == "blood_pressure" and record.blood_pressure_high:
                results.append({
                    "time": record.record_time,
                    "value": record.blood_pressure_high,
                    "value_low": record.blood_pressure_low
                })
            elif indicator == "blood_sugar" and record.blood_sugar:
                results.append({
                    "time": record.record_time,
                    "value": float(record.blood_sugar),
                    "type": record.blood_sugar_type
                })
            elif indicator == "heart_rate" and record.heart_rate:
                results.append({
                    "time": record.record_time,
                    "value": record.heart_rate
                })
        
        return results
    
    @staticmethod
    def get_latest_record(db: Session, elderly_id: int) -> Optional[HealthRecord]:
        """获取最新的健康记录"""
        return db.query(HealthRecord).filter(
            and_(
                HealthRecord.elderly_id == elderly_id,
                HealthRecord.deleted == 0
            )
        ).order_by(desc(HealthRecord.record_time)).first()
    
    @staticmethod
    def get_elderly_info(db: Session, elderly_id: int) -> Optional[ElderlyInfo]:
        """获取老年人基本信息"""
        return db.query(ElderlyInfo).filter(
            and_(
                ElderlyInfo.id == elderly_id,
                ElderlyInfo.deleted == 0
            )
        ).first()
    
    @staticmethod
    def get_elderly_diseases(db: Session, elderly_id: int) -> List[ElderlyChronicDisease]:
        """获取老年人慢性病列表"""
        return db.query(ElderlyChronicDisease).filter(
            and_(
                ElderlyChronicDisease.elderly_id == elderly_id,
                ElderlyChronicDisease.deleted == 0
            )
        ).all()
    
    @staticmethod
    def has_chronic_disease(db: Session, elderly_id: int, disease_code: str) -> bool:
        """
        检查老年人是否有指定慢性病
        
        Args:
            db: 数据库会话
            elderly_id: 老年人ID
            disease_code: 慢性病编码（如 CVD-HBP 高血压, EMD-DM 糖尿病）
        """
        # 简化处理：根据疾病类型ID判断
        # 实际应该关联 disease_type 表查询
        diseases = HealthRepository.get_elderly_diseases(db, elderly_id)
        
        # 高血压类型ID: 2, 3, 4 (根据init.sql)
        # 糖尿病类型ID: 7, 8, 9
        hypertension_ids = [2, 3, 4]
        diabetes_ids = [7, 8, 9]
        heart_disease_ids = [1, 5]  # 心血管疾病
        
        disease_type_ids = [d.disease_type_id for d in diseases]
        
        if disease_code == "hypertension":
            return any(d in hypertension_ids for d in disease_type_ids)
        elif disease_code == "diabetes":
            return any(d in diabetes_ids for d in disease_type_ids)
        elif disease_code == "heart_disease":
            return any(d in heart_disease_ids for d in disease_type_ids)
        
        return False
    
    @staticmethod
    def get_record_stats(
        db: Session,
        elderly_id: int,
        indicator: str,
        days: int = 30
    ) -> Dict[str, Any]:
        """
        获取指标统计信息
        """
        start_date = datetime.now() - timedelta(days=days)
        
        # 根据指标选择字段
        if indicator == "blood_pressure":
            field = HealthRecord.blood_pressure_high
        elif indicator == "blood_sugar":
            field = HealthRecord.blood_sugar
        elif indicator == "heart_rate":
            field = HealthRecord.heart_rate
        else:
            return {}
        
        result = db.query(
            func.count(field).label('count'),
            func.avg(field).label('avg'),
            func.max(field).label('max'),
            func.min(field).label('min'),
            func.stddev(field).label('std')
        ).filter(
            and_(
                HealthRecord.elderly_id == elderly_id,
                HealthRecord.record_time >= start_date,
                HealthRecord.deleted == 0,
                field.isnot(None)
            )
        ).first()
        
        if result and result.count > 0:
            return {
                "count": result.count,
                "average": float(result.avg) if result.avg else 0,
                "max_value": float(result.max) if result.max else 0,
                "min_value": float(result.min) if result.min else 0,
                "std_deviation": float(result.std) if result.std else 0
            }
        
        return {"count": 0, "average": 0, "max_value": 0, "min_value": 0, "std_deviation": 0}
