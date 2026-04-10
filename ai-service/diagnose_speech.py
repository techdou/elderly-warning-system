"""
诊断 AI 服务语音识别问题
"""
import sys
import os

# 添加项目路径
sys.path.insert(0, os.path.dirname(__file__))

print("=" * 60)
print("AI 服务语音识别诊断")
print("=" * 60)

# 1. 检查依赖
print("\n[1/5] 检查依赖包...")
try:
    import fastapi
    print(f"✓ fastapi: {fastapi.__version__}")
except ImportError:
    print("✗ fastapi 未安装")
    sys.exit(1)

try:
    import vosk
    print(f"✓ vosk: 已安装")
except ImportError:
    print("✗ vosk 未安装")
    print("  请运行: pip install vosk")
    sys.exit(1)

try:
    import wave
    print("✓ wave: 标准库可用")
except ImportError:
    print("✗ wave 模块不可用")
    sys.exit(1)

# 2. 检查配置
print("\n[2/5] 检查配置...")
try:
    from app.core.config import settings
    print(f"  HOST: {settings.HOST}")
    print(f"  PORT: {settings.PORT}")
    print(f"  DEBUG: {settings.DEBUG}")
except Exception as e:
    print(f"✗ 配置加载失败: {e}")
    sys.exit(1)

# 3. 检查模型
print("\n[3/5] 检查 Vosk 模型...")
from app.services.speech_service import MODEL_PATH, _check_model_exists

if os.path.exists(MODEL_PATH):
    print(f"✓ 模型目录存在: {MODEL_PATH}")
    if _check_model_exists():
        print("✓ 模型文件完整")
    else:
        print("✗ 模型文件不完整")
        print("  需要重新下载模型")
else:
    print(f"✗ 模型目录不存在: {MODEL_PATH}")
    print("  将尝试自动下载...")

# 4. 尝试初始化模型
print("\n[4/5] 初始化模型...")
try:
    from app.services.speech_service import init_model, is_model_available

    if init_model():
        print("✓ 模型初始化成功")
        print(f"✓ 模型可用: {is_model_available()}")
    else:
        print("✗ 模型初始化失败")
        sys.exit(1)
except Exception as e:
    print(f"✗ 模型初始化异常: {e}")
    import traceback
    traceback.print_exc()
    sys.exit(1)

# 5. 测试识别功能
print("\n[5/5] 测试识别功能...")
print("  (跳过，需要真实音频数据)")

print("\n" + "=" * 60)
print("✓ 所有检查通过！")
print("=" * 60)
print("\n现在可以启动 AI 服务:")
print("  python main.py")
print("  或运行: start-ai.bat")
