"""
语音识别服务 - 使用 Vosk 进行离线中文语音识别
"""
import os
import json
import wave
import io
import zipfile
import struct
import logging

logger = logging.getLogger(__name__)

# 模型目录
MODEL_DIR = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(__file__))), "models")
MODEL_NAME = "vosk-model-small-cn-0.22"
MODEL_PATH = os.path.join(MODEL_DIR, MODEL_NAME)
MODEL_URL = "https://alphacephei.com/vosk/models/vosk-model-small-cn-0.22.zip"

# 全局识别器
_recognizer = None
_model = None
_model_available = False


def _check_model_exists():
    """检查 Vosk 模型是否已下载"""
    return os.path.isdir(MODEL_PATH) and os.path.isfile(os.path.join(MODEL_PATH, "conf", "model.conf"))


def download_model():
    """下载 Vosk 中文语音模型"""
    import urllib.request

    os.makedirs(MODEL_DIR, exist_ok=True)
    zip_path = os.path.join(MODEL_DIR, f"{MODEL_NAME}.zip")

    if _check_model_exists():
        logger.info(f"模型已存在: {MODEL_PATH}")
        return True

    logger.info(f"正在下载中文语音模型 ({MODEL_NAME})，大小约 50MB...")
    logger.info(f"下载地址: {MODEL_URL}")

    try:
        # 使用 urllib 下载，支持进度显示
        def _progress(count, block_size, total_size):
            percent = int(count * block_size * 100 / total_size)
            if count % 100 == 0:
                logger.info(f"下载进度: {percent}%")

        urllib.request.urlretrieve(MODEL_URL, zip_path, reporthook=_progress)
        logger.info("下载完成，正在解压...")

        with zipfile.ZipFile(zip_path, 'r') as zip_ref:
            zip_ref.extractall(MODEL_DIR)

        # 清理 zip 文件
        os.remove(zip_path)
        logger.info(f"模型解压完成: {MODEL_PATH}")
        return True

    except Exception as e:
        logger.error(f"模型下载失败: {e}")
        # 清理不完整的文件
        if os.path.exists(zip_path):
            os.remove(zip_path)
        return False


def init_model():
    """初始化 Vosk 模型"""
    global _model, _recognizer, _model_available

    try:
        from vosk import Model, SetLogLevel
        SetLogLevel(-1)  # 减少不必要的日志输出

        if not _check_model_exists():
            logger.warning(f"Vosk 中文模型不存在，尝试自动下载...")
            if not download_model():
                logger.error("模型下载失败。请手动下载模型:")
                logger.error(f"  1. 从 {MODEL_URL} 下载")
                logger.error(f"  2. 解压到 {MODEL_DIR} 目录")
                _model_available = False
                return False

        logger.info(f"正在加载 Vosk 模型: {MODEL_PATH}")
        _model = Model(MODEL_PATH)
        _model_available = True
        logger.info("Vosk 语音模型加载完成")
        return True

    except ImportError:
        logger.error("vosk 未安装，请运行: pip install vosk")
        _model_available = False
        return False
    except Exception as e:
        logger.error(f"加载 Vosk 模型失败: {e}")
        _model_available = False
        return False


def is_model_available():
    """检查模型是否可用"""
    return _model_available


def recognize_wav(audio_data: bytes) -> dict:
    """
    识别 WAV 格式的音频数据

    Args:
        audio_data: WAV 格式的原始字节数据 (16kHz, 16bit, mono)

    Returns:
        dict: {"text": "识别的文本", "success": True/False, "error": "错误信息"}
    """
    global _model

    if not _model_available or _model is None:
        return {
            "text": "",
            "success": False,
            "error": "语音识别模型未加载，请检查服务日志"
        }

    try:
        from vosk import KaldiRecognizer

        # 读取 WAV 文件
        audio_stream = io.BytesIO(audio_data)
        wf = wave.open(audio_stream, 'rb')

        # 验证音频格式
        channels = wf.getnchannels()
        sample_width = wf.getsampwidth()
        framerate = wf.getframerate()
        n_frames = wf.getnframes()

        logger.info(f"音频参数: channels={channels}, sample_width={sample_width}, "
                     f"framerate={framerate}, frames={n_frames}")

        if channels != 1:
            # 尝试将多声道转为单声道
            audio_data_raw = wf.readframes(n_frames)
            wf.close()
            audio_data_raw = _convert_to_mono(audio_data_raw, channels, sample_width)
            # 重新打包为单声道 WAV
            mono_stream = io.BytesIO()
            mono_wf = wave.open(mono_stream, 'wb')
            mono_wf.setnchannels(1)
            mono_wf.setsampwidth(sample_width)
            mono_wf.setframerate(framerate)
            mono_wf.writeframes(audio_data_raw)
            mono_wf.close()
            mono_stream.seek(0)
            wf = wave.open(mono_stream, 'rb')

        if sample_width != 2:
            wf.close()
            return {
                "text": "",
                "success": False,
                "error": f"不支持的音频位深: {sample_width * 8}bit, 需要 16bit"
            }

        # 创建识别器
        rec = KaldiRecognizer(_model, framerate)
        rec.SetWords(True)

        # 分块处理音频
        results = []
        while True:
            data = wf.readframes(4000)
            if len(data) == 0:
                break
            if rec.AcceptWaveform(data):
                part_result = json.loads(rec.Result())
                if part_result.get("text"):
                    results.append(part_result["text"])

        # 获取最后一段结果
        final_result = json.loads(rec.FinalResult())
        if final_result.get("text"):
            results.append(final_result["text"])

        wf.close()

        # 合并所有结果
        full_text = "".join(results)

        if not full_text.strip():
            return {
                "text": "",
                "success": True,
                "error": "未识别到语音内容，请确保说话时声音清晰"
            }

        logger.info(f"语音识别结果: {full_text}")
        return {
            "text": full_text,
            "success": True,
            "error": ""
        }

    except wave.Error as e:
        logger.error(f"WAV 文件格式错误: {e}")
        return {
            "text": "",
            "success": False,
            "error": f"音频格式错误: {e}"
        }
    except Exception as e:
        logger.error(f"语音识别出错: {e}", exc_info=True)
        return {
            "text": "",
            "success": False,
            "error": f"语音识别出错: {str(e)}"
        }


def _convert_to_mono(audio_data: bytes, channels: int, sample_width: int) -> bytes:
    """将多声道音频转换为单声道"""
    if channels == 1:
        return audio_data

    # 每个采样点的字节数
    frame_size = channels * sample_width
    n_frames = len(audio_data) // frame_size

    mono_data = bytearray()
    for i in range(n_frames):
        # 取第一个通道的数据
        offset = i * frame_size
        mono_data.extend(audio_data[offset:offset + sample_width])

    return bytes(mono_data)
