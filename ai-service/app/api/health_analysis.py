"""
健康分析 API
"""
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import Optional, List, Dict, Any
from datetime import datetime

from app.services.analysis_service import AnalysisService

router = APIRouter()


class TrendRequest(BaseModel):
    """趋势分析请求"""
    elderly_id: int
    indicator: str  # blood_pressure, blood_sugar, heart_rate
    days: int = 30


class TrendResult(BaseModel):
    """趋势分析结果"""
    trend: str  # increasing, decreasing, stable, fluctuating, unknown
    average: float
    max_value: float
    min_value: float
    std_deviation: float
    data_count: Optional[int] = 0
    analysis: str
    warning: Optional[str] = None


@router.post("/analysis/trend", response_model=TrendResult)
async def analyze_trend(request: TrendRequest):
    """
    分析健康指标趋势
    """
    try:
        result = AnalysisService.analyze_trend(
            request.elderly_id,
            request.indicator,
            request.days
        )
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


class PredictionRequest(BaseModel):
    """预测请求"""
    elderly_id: int
    indicator: str
    days_ahead: int = 7


@router.post("/analysis/predict")
async def predict_health(request: PredictionRequest):
    """
    预测未来健康指标
    """
    try:
        result = AnalysisService.predict_indicator(
            request.elderly_id,
            request.indicator,
            request.days_ahead
        )
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/analysis/report/{elderly_id}")
async def get_health_report(elderly_id: int, days: int = 30):
    """
    生成健康报告
    """
    try:
        report = AnalysisService.generate_report(elderly_id, days)
        return report
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
