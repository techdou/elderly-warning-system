"""
模型管理 API
"""
from fastapi import APIRouter, HTTPException, Depends, Query
from pydantic import BaseModel
from typing import Optional, List, Dict, Any
from datetime import datetime, date
from sqlalchemy.orm import Session

from app.database import get_db
from app.repositories.config_repository import ConfigRepository
from app.repositories.log_repository import LogRepository

router = APIRouter()


# =====================================================
# 请求/响应模型
# =====================================================

class ConfigUpdateRequest(BaseModel):
    """配置更新请求"""
    config_key: str
    config_value: str


class BatchConfigUpdateRequest(BaseModel):
    """批量配置更新请求"""
    updates: Dict[str, str]
    reason: Optional[str] = None
    operator_id: Optional[int] = None
    operator_name: Optional[str] = None


class OptimizationLogRequest(BaseModel):
    """优化记录请求"""
    model_name: str
    operation_type: str
    before_params: Dict[str, Any]
    after_params: Dict[str, Any]
    change_reason: Optional[str] = None
    effect_description: Optional[str] = None
    operator_id: Optional[int] = None
    operator_name: Optional[str] = None
    remark: Optional[str] = None


# =====================================================
# 配置管理接口
# =====================================================

@router.get("/model/config")
async def get_model_config(
    category: Optional[str] = None,
    db: Session = Depends(get_db)
):
    """
    获取模型配置
    
    Args:
        category: 分类过滤（blood_pressure, blood_sugar, heart_rate, model）
    """
    try:
        if category:
            configs = ConfigRepository.get_all_configs(db, category)
        else:
            configs = ConfigRepository.get_all_configs(db)
        
        return {
            "code": 200,
            "data": [config.to_dict() for config in configs],
            "message": "success"
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/model/thresholds")
async def get_thresholds(db: Session = Depends(get_db)):
    """获取所有阈值配置"""
    try:
        thresholds = ConfigRepository.get_thresholds(db)
        return {
            "code": 200,
            "data": thresholds,
            "message": "success"
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.put("/model/config")
async def update_config(
    request: ConfigUpdateRequest,
    db: Session = Depends(get_db)
):
    """更新单个配置"""
    try:
        success = ConfigRepository.update_config(
            db,
            request.config_key,
            request.config_value
        )
        
        if success:
            return {"code": 200, "message": "配置更新成功"}
        else:
            raise HTTPException(status_code=404, detail="配置项不存在")
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.put("/model/config/batch")
async def batch_update_config(
    request: BatchConfigUpdateRequest,
    db: Session = Depends(get_db)
):
    """批量更新配置"""
    try:
        success = ConfigRepository.batch_update_configs(
            db,
            request.updates,
            request.operator_id,
            request.operator_name,
            request.reason
        )
        
        if success:
            return {"code": 200, "message": "配置批量更新成功"}
        else:
            raise HTTPException(status_code=500, detail="配置更新失败")
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# =====================================================
# 统计接口
# =====================================================

@router.get("/model/stats")
async def get_model_stats(
    start_date: Optional[str] = Query(None, description="开始日期 YYYY-MM-DD"),
    end_date: Optional[str] = Query(None, description="结束日期 YYYY-MM-DD"),
    assessment_type: Optional[str] = Query(None, description="评估类型"),
    db: Session = Depends(get_db)
):
    """
    获取模型统计信息
    """
    try:
        # 解析日期
        start = None
        end = None
        if start_date:
            start = datetime.strptime(start_date, "%Y-%m-%d").date()
        if end_date:
            end = datetime.strptime(end_date, "%Y-%m-%d").date()
        
        stats = LogRepository.get_model_stats(
            db,
            start_date=start,
            end_date=end,
            assessment_type=assessment_type
        )
        
        return {
            "code": 200,
            "data": stats,
            "message": "success"
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/model/stats/summary")
async def get_stats_summary(db: Session = Depends(get_db)):
    """获取统计摘要（今日、本周、本月），包含按模型分类的统计"""
    try:
        today = date.today()
        week_start = today - timedelta(days=today.weekday())
        month_start = today.replace(day=1)
        
        # 模型类型列表
        model_types = ["risk", "trend_analysis", "health_report"]
        
        # 获取总体统计
        today_stats = LogRepository.get_model_stats(db, start_date=today, end_date=today)
        week_stats = LogRepository.get_model_stats(db, start_date=week_start, end_date=today)
        month_stats = LogRepository.get_model_stats(db, start_date=month_start, end_date=today)
        
        # 获取按模型分类的统计
        models_stats = {}
        for model_type in model_types:
            model_today = LogRepository.get_model_stats(
                db, start_date=today, end_date=today, assessment_type=model_type
            )
            model_week = LogRepository.get_model_stats(
                db, start_date=week_start, end_date=today, assessment_type=model_type
            )
            model_month = LogRepository.get_model_stats(
                db, start_date=month_start, end_date=today, assessment_type=model_type
            )
            models_stats[model_type] = {
                "today": model_today.get("summary", {}),
                "thisWeek": model_week.get("summary", {}),
                "thisMonth": model_month.get("summary", {})
            }
        
        return {
            "code": 200,
            "data": {
                "today": today_stats.get("summary", {}),
                "thisWeek": week_stats.get("summary", {}),
                "thisMonth": month_stats.get("summary", {}),
                "byModel": models_stats
            },
            "message": "success"
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# =====================================================
# 日志接口
# =====================================================

@router.get("/model/logs")
async def get_assessment_logs(
    elderly_id: Optional[int] = Query(None, description="老年人ID"),
    assessment_type: Optional[str] = Query(None, description="评估类型"),
    risk_level: Optional[str] = Query(None, description="风险等级"),
    start_date: Optional[str] = Query(None, description="开始日期"),
    end_date: Optional[str] = Query(None, description="结束日期"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页数量"),
    db: Session = Depends(get_db)
):
    """
    获取评估日志
    """
    try:
        # 解析日期
        start = None
        end = None
        if start_date:
            start = datetime.strptime(start_date, "%Y-%m-%d")
        if end_date:
            end = datetime.strptime(end_date, "%Y-%m-%d %H:%M:%S".replace(" %H:%M:%S", " 23:59:59"))
        
        result = LogRepository.get_assessment_logs(
            db,
            elderly_id=elderly_id,
            assessment_type=assessment_type,
            risk_level=risk_level,
            start_date=start,
            end_date=end,
            page=page,
            page_size=page_size
        )
        
        return {
            "code": 200,
            "data": result,
            "message": "success"
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# =====================================================
# 优化记录接口
# =====================================================

@router.post("/model/optimize")
async def create_optimization_log(
    request: OptimizationLogRequest,
    db: Session = Depends(get_db)
):
    """创建优化记录"""
    try:
        log = LogRepository.create_optimization_log(
            db,
            model_name=request.model_name,
            operation_type=request.operation_type,
            before_params=request.before_params,
            after_params=request.after_params,
            change_reason=request.change_reason,
            effect_description=request.effect_description,
            operator_id=request.operator_id,
            operator_name=request.operator_name,
            remark=request.remark
        )
        
        return {
            "code": 200,
            "data": log.to_dict(),
            "message": "优化记录创建成功"
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/model/optimize/logs")
async def get_optimization_logs(
    model_name: Optional[str] = Query(None, description="模型名称"),
    operation_type: Optional[str] = Query(None, description="操作类型"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页数量"),
    db: Session = Depends(get_db)
):
    """获取优化记录列表"""
    try:
        result = LogRepository.get_optimization_logs(
            db,
            model_name=model_name,
            operation_type=operation_type,
            page=page,
            page_size=page_size
        )
        
        return {
            "code": 200,
            "data": result,
            "message": "success"
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# 需要导入 timedelta
from datetime import timedelta

# =====================================================
# 机器学习模型信息接口
# =====================================================

@router.get("/model/ml-info")
async def get_ml_model_info():
    """
    获取机器学习模型信息
    
    返回当前使用的机器学习模型的详细信息，包括：
    - 使用的模型类型（逻辑回归、决策树）
    - 特征列表和特征重要性
    - 模型参数
    """
    try:
        from app.services.model_service import ModelService
        
        model_info = ModelService.get_model_info()
        
        return {
            "code": 200,
            "data": model_info,
            "message": "success"
        }
    except Exception as e:
        return {
            "code": 500,
            "data": None,
            "message": f"获取模型信息失败: {str(e)}"
        }


@router.get("/model/feature-importance")
async def get_feature_importance():
    """
    获取特征重要性
    
    返回决策树模型中各特征的重要性分数
    """
    try:
        from app.services.model_service import ModelService
        
        importance = ModelService.get_feature_importance()
        
        return {
            "code": 200,
            "data": importance,
            "message": "success"
        }
    except Exception as e:
        return {
            "code": 500,
            "data": None,
            "message": f"获取特征重要性失败: {str(e)}"
        }
