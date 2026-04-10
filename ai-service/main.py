"""
老年人慢性病监测预警系统 - AI 风险评估服务
"""
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager

from app.api import risk_assessment, health_analysis, model_management, speech
from app.core.config import settings


@asynccontextmanager
async def lifespan(app: FastAPI):
    """应用生命周期管理"""
    # 启动时加载模型
    from app.services.model_service import ModelService
    ModelService.load_models()
    print("AI 模型加载完成")
    # 加载语音识别模型
    from app.services.speech_service import init_model as init_speech_model
    init_speech_model()
    print("语音识别模型加载完成")
    yield
    # 关闭时清理资源
    print("AI 服务关闭")


app = FastAPI(
    title="慢病监测 AI 服务",
    description="提供风险评估和健康分析的 AI 服务",
    version="1.0.0",
    lifespan=lifespan
)

# CORS 配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:8080", "http://localhost:8081", "http://localhost:5173"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 注册路由
app.include_router(risk_assessment.router, prefix="/api/ai", tags=["风险评估"])
app.include_router(health_analysis.router, prefix="/api/ai", tags=["健康分析"])
app.include_router(model_management.router, prefix="/api/ai", tags=["模型管理"])
app.include_router(speech.router, prefix="/api/ai", tags=["语音识别"])


@app.get("/")
async def root():
    """健康检查"""
    return {"status": "ok", "service": "chronic-disease-ai"}


@app.get("/health")
async def health_check():
    """健康检查接口"""
    return {"status": "healthy"}


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(
        "main:app",
        host=settings.HOST,
        port=settings.PORT,
        reload=settings.DEBUG
    )
