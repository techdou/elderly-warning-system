"""
数据模型
"""
from app.models.ai_models import (
    AiModelConfig,
    AiAssessmentLog,
    AiModelOptimization,
    AiModelStats
)
from app.models.health_models import (
    HealthRecord,
    ElderlyInfo,
    ElderlyChronicDisease
)

__all__ = [
    'AiModelConfig',
    'AiAssessmentLog',
    'AiModelOptimization',
    'AiModelStats',
    'HealthRecord',
    'ElderlyInfo',
    'ElderlyChronicDisease'
]
