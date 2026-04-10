"""
语音识别 API 端点
"""
from fastapi import APIRouter, UploadFile, File, HTTPException
from fastapi.responses import JSONResponse
import logging

from app.services.speech_service import recognize_wav, is_model_available

logger = logging.getLogger(__name__)

router = APIRouter()


@router.post("/speech/recognize")
async def recognize_speech(audio: UploadFile = File(...)):
    """
    语音识别接口

    接受 WAV 格式音频文件 (16bit, mono, 任意采样率)
    返回识别的中文文本
    """
    try:
        logger.info(f"[语音识别请求] filename={audio.filename}, content_type={audio.content_type}")

        if not is_model_available():
            logger.error("语音识别模型未就绪")
            return JSONResponse(
                status_code=503,
                content={
                    "code": 503,
                    "message": "语音识别模型未就绪，请等待模型加载完成或检查服务日志",
                    "data": None
                }
            )

        # 读取音频数据
        try:
            audio_data = await audio.read()
            logger.info(f"音频数据读取成功，大小: {len(audio_data)} 字节")
        except Exception as e:
            logger.error(f"读取音频文件失败: {e}", exc_info=True)
            return JSONResponse(
                status_code=400,
                content={
                    "code": 400,
                    "message": f"读取音频文件失败: {e}",
                    "data": None
                }
            )

        if len(audio_data) < 44:
            logger.warning(f"音频数据太短: {len(audio_data)} 字节")
            return JSONResponse(
                status_code=400,
                content={
                    "code": 400,
                    "message": "音频数据太短，请说话后再停止录音",
                    "data": None
                }
            )

        # 进行语音识别
        logger.info("开始语音识别...")
        result = recognize_wav(audio_data)
        logger.info(f"识别结果: success={result['success']}, text='{result.get('text', '')}', error='{result.get('error', '')}'")

        if result["success"]:
            return {
                "code": 200,
                "message": "识别成功" if result["text"] else result.get("error", "未识别到内容"),
                "data": {
                    "text": result["text"]
                }
            }
        else:
            return JSONResponse(
                status_code=500,
                content={
                    "code": 500,
                    "message": result.get("error", "语音识别失败"),
                    "data": None
                }
            )

    except Exception as e:
        logger.error(f"语音识别接口异常: {e}", exc_info=True)
        return JSONResponse(
            status_code=500,
            content={
                "code": 500,
                "message": f"服务器内部错误: {str(e)}",
                "data": None
            }
        )


@router.get("/speech/status")
async def speech_status():
    """检查语音识别服务状态"""
    return {
        "code": 200,
        "message": "ok",
        "data": {
            "available": is_model_available(),
            "engine": "vosk",
            "language": "zh-CN"
        }
    }
