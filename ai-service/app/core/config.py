"""
配置管理
"""
from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    """应用配置"""
    
    # 服务配置
    HOST: str = "0.0.0.0"
    PORT: int = 8010
    DEBUG: bool = True
    
    # 数据库配置
    DB_HOST: str = "localhost"
    DB_PORT: int = 3306
    DB_USER: str = "root"
    DB_PASSWORD: str = "change_me"
    DB_NAME: str = "yjxt"
    
    # 模型配置
    MODEL_PATH: str = "app/models/saved"
    
    @property
    def DATABASE_URL(self) -> str:
        # MySQL 8+ 连接字符串，PyMySQL 1.0+ 自动支持 caching_sha2_password（需要cryptography包）
        return f"mysql+pymysql://{self.DB_USER}:{self.DB_PASSWORD}@{self.DB_HOST}:{self.DB_PORT}/{self.DB_NAME}?charset=utf8mb4"

    @property
    def DB_CONNECT_ARGS(self) -> dict:
        """数据库连接参数"""
        return {
            'connect_timeout': 10
        }
    
    class Config:
        env_file = ".env"


settings = Settings()
