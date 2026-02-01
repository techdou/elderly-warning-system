"""
AI 相关数据模型
"""
from sqlalchemy import Column, BigInteger, String, Text, Integer, DateTime, DECIMAL, JSON, Date, SmallInteger
from sqlalchemy.dialects.mysql import TINYINT
from sqlalchemy.sql import func
from app.database import Base


class AiModelConfig(Base):
    """AI 模型配置表"""
    __tablename__ = 'ai_model_config'
    
    id = Column(BigInteger, primary_key=True, autoincrement=True, comment='主键ID')
    config_key = Column(String(100), nullable=False, unique=True, comment='配置键')
    config_value = Column(Text, nullable=False, comment='配置值')
    config_type = Column(String(50), default='threshold', comment='配置类型')
    category = Column(String(50), nullable=False, comment='分类')
    description = Column(String(255), comment='配置说明')
    value_type = Column(String(20), default='number', comment='值类型')
    min_value = Column(DECIMAL(10, 2), comment='最小允许值')
    max_value = Column(DECIMAL(10, 2), comment='最大允许值')
    status = Column(TINYINT, default=1, comment='状态')
    create_time = Column(DateTime, server_default=func.now(), comment='创建时间')
    update_time = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment='更新时间')
    create_by = Column(BigInteger, comment='创建人ID')
    update_by = Column(BigInteger, comment='更新人ID')
    
    def to_dict(self):
        """转换为字典"""
        return {
            'id': self.id,
            'configKey': self.config_key,
            'configValue': self.config_value,
            'configType': self.config_type,
            'category': self.category,
            'description': self.description,
            'valueType': self.value_type,
            'status': self.status
        }


class AiAssessmentLog(Base):
    """AI 评估日志表"""
    __tablename__ = 'ai_assessment_log'
    
    id = Column(BigInteger, primary_key=True, autoincrement=True, comment='主键ID')
    elderly_id = Column(BigInteger, nullable=False, comment='老年人ID')
    assessment_type = Column(String(50), nullable=False, comment='评估类型')
    input_data = Column(JSON, comment='输入数据')
    result_data = Column(JSON, comment='评估结果')
    risk_level = Column(String(20), comment='风险等级')
    risk_score = Column(DECIMAL(5, 2), comment='风险分数')
    model_version = Column(String(50), comment='模型版本')
    execution_time = Column(Integer, comment='执行耗时（毫秒）')
    trigger_source = Column(String(50), comment='触发来源')
    triggered_alert = Column(TINYINT, default=0, comment='是否触发预警')
    alert_event_id = Column(BigInteger, comment='关联预警事件ID')
    create_time = Column(DateTime, server_default=func.now(), comment='创建时间')
    
    def to_dict(self):
        """转换为字典"""
        return {
            'id': self.id,
            'elderlyId': self.elderly_id,
            'assessmentType': self.assessment_type,
            'inputData': self.input_data,
            'resultData': self.result_data,
            'riskLevel': self.risk_level,
            'riskScore': float(self.risk_score) if self.risk_score else None,
            'modelVersion': self.model_version,
            'executionTime': self.execution_time,
            'triggerSource': self.trigger_source,
            'triggeredAlert': self.triggered_alert == 1,
            'createTime': self.create_time.isoformat() if self.create_time else None
        }


class AiModelOptimization(Base):
    """AI 模型优化记录表"""
    __tablename__ = 'ai_model_optimization'
    
    id = Column(BigInteger, primary_key=True, autoincrement=True, comment='主键ID')
    model_name = Column(String(100), nullable=False, comment='模型名称')
    operation_type = Column(String(50), nullable=False, comment='操作类型')
    before_params = Column(JSON, comment='修改前参数')
    after_params = Column(JSON, comment='修改后参数')
    change_reason = Column(String(500), comment='修改原因')
    effect_description = Column(String(500), comment='预期效果说明')
    operator_id = Column(BigInteger, comment='操作人ID')
    operator_name = Column(String(50), comment='操作人姓名')
    status = Column(TINYINT, default=1, comment='状态')
    create_time = Column(DateTime, server_default=func.now(), comment='创建时间')
    remark = Column(Text, comment='备注')
    
    def to_dict(self):
        """转换为字典"""
        return {
            'id': self.id,
            'modelName': self.model_name,
            'operationType': self.operation_type,
            'beforeParams': self.before_params,
            'afterParams': self.after_params,
            'changeReason': self.change_reason,
            'effectDescription': self.effect_description,
            'operatorId': self.operator_id,
            'operatorName': self.operator_name,
            'status': self.status,
            'createTime': self.create_time.isoformat() if self.create_time else None,
            'remark': self.remark
        }


class AiModelStats(Base):
    """AI 模型统计表"""
    __tablename__ = 'ai_model_stats'
    
    id = Column(BigInteger, primary_key=True, autoincrement=True, comment='主键ID')
    stat_date = Column(Date, nullable=False, comment='统计日期')
    assessment_type = Column(String(50), nullable=False, comment='评估类型')
    total_count = Column(Integer, default=0, comment='总调用次数')
    low_risk_count = Column(Integer, default=0, comment='低风险次数')
    medium_risk_count = Column(Integer, default=0, comment='中风险次数')
    high_risk_count = Column(Integer, default=0, comment='高风险次数')
    alert_triggered_count = Column(Integer, default=0, comment='触发预警次数')
    avg_execution_time = Column(Integer, comment='平均执行时间')
    avg_risk_score = Column(DECIMAL(5, 2), comment='平均风险分数')
    create_time = Column(DateTime, server_default=func.now(), comment='创建时间')
    update_time = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment='更新时间')
    
    def to_dict(self):
        """转换为字典"""
        return {
            'id': self.id,
            'statDate': self.stat_date.isoformat() if self.stat_date else None,
            'assessmentType': self.assessment_type,
            'totalCount': self.total_count,
            'lowRiskCount': self.low_risk_count,
            'mediumRiskCount': self.medium_risk_count,
            'highRiskCount': self.high_risk_count,
            'alertTriggeredCount': self.alert_triggered_count,
            'avgExecutionTime': self.avg_execution_time,
            'avgRiskScore': float(self.avg_risk_score) if self.avg_risk_score else None
        }
