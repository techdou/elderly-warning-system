"""
配置数据仓库
"""
from typing import List, Optional, Dict, Any
from sqlalchemy import and_
from sqlalchemy.orm import Session

from app.models.ai_models import AiModelConfig, AiModelOptimization


class ConfigRepository:
    """配置数据仓库"""
    
    @staticmethod
    def get_all_configs(db: Session, category: Optional[str] = None) -> List[AiModelConfig]:
        """
        获取所有配置
        
        Args:
            db: 数据库会话
            category: 分类过滤（可选）
        """
        query = db.query(AiModelConfig).filter(AiModelConfig.status == 1)
        
        if category:
            query = query.filter(AiModelConfig.category == category)
        
        return query.all()
    
    @staticmethod
    def get_config_by_key(db: Session, config_key: str) -> Optional[AiModelConfig]:
        """根据键获取配置"""
        return db.query(AiModelConfig).filter(
            and_(
                AiModelConfig.config_key == config_key,
                AiModelConfig.status == 1
            )
        ).first()
    
    @staticmethod
    def get_config_value(db: Session, config_key: str, default: Any = None) -> Any:
        """获取配置值"""
        config = ConfigRepository.get_config_by_key(db, config_key)
        if config:
            value_type = config.value_type
            value = config.config_value
            
            if value_type == 'number':
                try:
                    return float(value)
                except ValueError:
                    return default
            elif value_type == 'boolean':
                return value.lower() in ('true', '1', 'yes')
            elif value_type == 'json':
                import json
                try:
                    return json.loads(value)
                except:
                    return default
            else:
                return value
        
        return default
    
    @staticmethod
    def get_configs_by_category(db: Session, category: str) -> Dict[str, Any]:
        """获取分类下的所有配置，返回字典格式"""
        configs = ConfigRepository.get_all_configs(db, category)
        result = {}
        
        for config in configs:
            key = config.config_key
            value_type = config.value_type
            value = config.config_value
            
            if value_type == 'number':
                try:
                    result[key] = float(value)
                except ValueError:
                    result[key] = value
            elif value_type == 'boolean':
                result[key] = value.lower() in ('true', '1', 'yes')
            else:
                result[key] = value
        
        return result
    
    @staticmethod
    def update_config(
        db: Session,
        config_key: str,
        new_value: str,
        operator_id: Optional[int] = None
    ) -> bool:
        """
        更新配置值
        
        Args:
            db: 数据库会话
            config_key: 配置键
            new_value: 新值
            operator_id: 操作人ID
        """
        config = ConfigRepository.get_config_by_key(db, config_key)
        if config:
            config.config_value = new_value
            if operator_id:
                config.update_by = operator_id
            db.commit()
            return True
        return False
    
    @staticmethod
    def batch_update_configs(
        db: Session,
        updates: Dict[str, str],
        operator_id: Optional[int] = None,
        operator_name: Optional[str] = None,
        reason: Optional[str] = None
    ) -> bool:
        """
        批量更新配置
        
        Args:
            db: 数据库会话
            updates: 更新的配置 {key: value}
            operator_id: 操作人ID
            operator_name: 操作人姓名
            reason: 修改原因
        """
        # 记录修改前的值
        before_params = {}
        after_params = {}
        
        for key, new_value in updates.items():
            config = ConfigRepository.get_config_by_key(db, key)
            if config:
                before_params[key] = config.config_value
                after_params[key] = new_value
                config.config_value = new_value
                if operator_id:
                    config.update_by = operator_id
        
        # 创建优化记录
        if before_params:
            optimization = AiModelOptimization(
                model_name="config",
                operation_type="config_change",
                before_params=before_params,
                after_params=after_params,
                change_reason=reason,
                operator_id=operator_id,
                operator_name=operator_name
            )
            db.add(optimization)
        
        db.commit()
        return True
    
    @staticmethod
    def get_thresholds(db: Session) -> Dict[str, Any]:
        """获取所有阈值配置，按分类组织"""
        configs = ConfigRepository.get_all_configs(db)
        
        result = {
            "blood_pressure": {},
            "blood_sugar": {},
            "heart_rate": {},
            "model": {}
        }
        
        for config in configs:
            if config.config_type == 'threshold' or config.config_type == 'weight':
                category = config.category
                if category in result:
                    key = config.config_key
                    try:
                        result[category][key] = float(config.config_value)
                    except ValueError:
                        result[category][key] = config.config_value
        
        return result
