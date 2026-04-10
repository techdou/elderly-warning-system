"""
测试数据库连接
"""
import sys
from app.core.config import settings
from sqlalchemy import create_engine, text

try:
    print("=" * 50)
    print("数据库连接测试")
    print("=" * 50)

    print(f"\n配置信息:")
    print(f"  主机: {settings.DB_HOST}:{settings.DB_PORT}")
    print(f"  用户: {settings.DB_USER}")
    print(f"  数据库: {settings.DB_NAME}")
    print(f"  连接串: {settings.DATABASE_URL}")
    print(f"  连接参数: {settings.DB_CONNECT_ARGS}")

    print(f"\n正在连接数据库...")
    engine = create_engine(
        settings.DATABASE_URL,
        connect_args=settings.DB_CONNECT_ARGS
    )

    with engine.connect() as conn:
        result = conn.execute(text("SELECT VERSION()"))
        version = result.fetchone()[0]
        print(f"✓ 数据库连接成功！")
        print(f"  MySQL 版本: {version}")

        # 检查数据库是否存在
        result = conn.execute(text("SHOW DATABASES"))
        databases = [row[0] for row in result.fetchall()]
        if settings.DB_NAME in databases:
            print(f"✓ 数据库 '{settings.DB_NAME}' 存在")
        else:
            print(f"✗ 警告: 数据库 '{settings.DB_NAME}' 不存在")
            print(f"  可用数据库: {', '.join(databases)}")

    print("\n" + "=" * 50)
    print("测试完成！")
    print("=" * 50)

except Exception as e:
    print(f"\n✗ 连接失败！")
    print(f"错误类型: {type(e).__name__}")
    print(f"错误信息: {str(e)}")
    import traceback
    traceback.print_exc()
    sys.exit(1)
