"""
风险评估 API
"""
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import Optional, List
from datetime import datetime

from app.services.risk_service import RiskService

router = APIRouter()


class HealthData(BaseModel):
    """健康数据输入"""
    elderly_id: int
    blood_pressure_high: Optional[int] = None  # 收缩压
    blood_pressure_low: Optional[int] = None   # 舒张压
    blood_sugar: Optional[float] = None        # 血糖
    blood_sugar_type: Optional[int] = 1        # 1-空腹 2-餐后
    heart_rate: Optional[int] = None           # 心率
    temperature: Optional[float] = None        # 体温
    blood_oxygen: Optional[int] = None         # 血氧
    age: Optional[int] = 70                    # 年龄
    has_hypertension: Optional[bool] = False   # 是否有高血压
    has_diabetes: Optional[bool] = False       # 是否有糖尿病
    has_heart_disease: Optional[bool] = False  # 是否有心血管疾病
    trigger_source: Optional[str] = "manual"   # 触发来源（manual, auto, followup）


class MlModelDetails(BaseModel):
    """单个ML模型的预测详情"""
    prediction: Optional[str] = None
    confidence: Optional[float] = None

class MlModelResult(BaseModel):
    """ML模型评估结果"""
    level: Optional[str] = None
    confidence: Optional[float] = None
    probabilities: Optional[dict] = None
    model_details: Optional[dict] = None

class RuleEngineResult(BaseModel):
    """规则引擎结果"""
    level: str
    score: float

class AssessmentDetails(BaseModel):
    """评估详情"""
    rule_engine: Optional[RuleEngineResult] = None
    ml_model: Optional[MlModelResult] = None
    fusion_method: Optional[str] = None

class RiskResult(BaseModel):
    """风险评估结果"""
    risk_level: str           # low, medium, high
    risk_score: float         # 0-100
    risk_factors: List[str]   # 风险因素
    suggestions: List[str]    # 建议
    need_alert: bool          # 是否需要预警
    alert_type: Optional[str] = None  # 预警类型
    assessment_details: Optional[AssessmentDetails] = None  # 评估详情（含ML模型信息）


@router.post("/risk/assess", response_model=RiskResult)
async def assess_risk(data: HealthData):
    """
    评估健康风险
    
    根据输入的健康数据，使用 AI 模型评估风险等级
    """
    try:
        input_data = data.model_dump()
        trigger_source = input_data.pop("trigger_source", "manual")
        result = RiskService.assess_risk(input_data, trigger_source=trigger_source)
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


class BatchHealthData(BaseModel):
    """批量健康数据"""
    records: List[HealthData]


@router.post("/risk/batch-assess")
async def batch_assess_risk(data: BatchHealthData):
    """
    批量评估健康风险
    """
    results = []
    for record in data.records:
        try:
            input_data = record.model_dump()
            trigger_source = input_data.pop("trigger_source", "auto")
            result = RiskService.assess_risk(input_data, trigger_source=trigger_source)
            results.append({
                "elderly_id": record.elderly_id,
                "result": result
            })
        except Exception as e:
            results.append({
                "elderly_id": record.elderly_id,
                "error": str(e)
            })
    return {"results": results}


@router.get("/risk/thresholds")
async def get_thresholds():
    """
    获取风险阈值配置
    """
    return RiskService.get_thresholds()
