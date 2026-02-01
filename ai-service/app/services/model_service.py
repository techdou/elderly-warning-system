"""
机器学习模型服务
使用逻辑回归、决策树和随机森林进行健康风险评估
"""
import os
from typing import Optional, Dict, Any, List
import joblib
import numpy as np
from sklearn.linear_model import LogisticRegression
from sklearn.tree import DecisionTreeClassifier
from sklearn.ensemble import RandomForestClassifier
from sklearn.preprocessing import StandardScaler


class ModelService:
    """机器学习模型服务 - 使用 Scikit-learn 实现"""
    
    _risk_model: Optional[LogisticRegression] = None
    _decision_tree: Optional[DecisionTreeClassifier] = None
    _random_forest: Optional[RandomForestClassifier] = None
    _scaler: Optional[StandardScaler] = None
    _is_loaded: bool = False
    
    # 特征名称（用于解释）
    FEATURE_NAMES = [
        "收缩压", "舒张压", "血糖", "心率", 
        "年龄", "高血压史", "糖尿病史", "心脏病史"
    ]
    
    @classmethod
    def load_models(cls):
        """加载或初始化模型"""
        if cls._is_loaded:
            return
        
        model_dir = "app/models/saved"
        os.makedirs(model_dir, exist_ok=True)
        
        # 尝试加载已保存的模型
        risk_model_path = os.path.join(model_dir, "risk_model.pkl")
        tree_model_path = os.path.join(model_dir, "decision_tree.pkl")
        forest_model_path = os.path.join(model_dir, "random_forest.pkl")
        scaler_path = os.path.join(model_dir, "scaler.pkl")
        
        try:
            # 检查所有模型文件是否存在
            all_exist = all([
                os.path.exists(risk_model_path),
                os.path.exists(tree_model_path),
                os.path.exists(forest_model_path),
                os.path.exists(scaler_path)
            ])
            
            if all_exist:
                cls._risk_model = joblib.load(risk_model_path)
                cls._scaler = joblib.load(scaler_path)
                cls._decision_tree = joblib.load(tree_model_path)
                cls._random_forest = joblib.load(forest_model_path)
                print("[ML] 逻辑回归模型已加载")
                print("[ML] 决策树模型已加载")
                print("[ML] 随机森林模型已加载")
            else:
                cls._train_and_save_models(model_dir)
                
        except Exception as e:
            print(f"[ML] 加载模型失败，使用新训练的模型: {e}")
            cls._train_and_save_models(model_dir)
        
        cls._is_loaded = True
        print("[ML] 机器学习模型初始化完成")
    
    @classmethod
    def _train_and_save_models(cls, model_dir: str):
        """训练并保存模型"""
        # 生成更丰富的训练数据
        X, y = cls._generate_training_data()
        
        # 数据标准化
        cls._scaler = StandardScaler()
        X_scaled = cls._scaler.fit_transform(X)
        
        # 训练逻辑回归模型
        # 注：scikit-learn 1.5+ 版本已移除 multi_class 参数，默认使用 multinomial
        cls._risk_model = LogisticRegression(
            max_iter=1000,
            solver='lbfgs',
            C=1.0
        )
        cls._risk_model.fit(X_scaled, y)
        
        # 训练决策树模型
        cls._train_decision_tree(X, y)
        
        # 训练随机森林模型
        cls._train_random_forest(X, y)
        
        # 保存模型
        joblib.dump(cls._risk_model, os.path.join(model_dir, "risk_model.pkl"))
        joblib.dump(cls._decision_tree, os.path.join(model_dir, "decision_tree.pkl"))
        joblib.dump(cls._random_forest, os.path.join(model_dir, "random_forest.pkl"))
        joblib.dump(cls._scaler, os.path.join(model_dir, "scaler.pkl"))
        
        print("[ML] 模型训练完成并已保存")
    
    @classmethod
    def _generate_training_data(cls):
        """
        生成训练数据
        特征：[收缩压, 舒张压, 血糖, 心率, 年龄, 高血压史, 糖尿病史, 心脏病史]
        标签：0-低风险, 1-中风险, 2-高风险
        """
        # 扩展训练样本，包含更多边界情况以产生更分散的概率
        data = [
            # 低风险样本 (label=0) - 正常值
            ([115, 75, 5.0, 68, 60, 0, 0, 0], 0),
            ([120, 80, 5.5, 72, 65, 0, 0, 0], 0),
            ([118, 78, 5.2, 70, 62, 0, 0, 0], 0),
            ([122, 82, 5.8, 74, 68, 0, 0, 0], 0),
            ([125, 80, 5.6, 75, 70, 0, 0, 0], 0),
            ([120, 78, 5.4, 72, 63, 0, 0, 0], 0),
            ([116, 76, 5.1, 69, 58, 0, 0, 0], 0),
            ([124, 82, 5.9, 76, 67, 0, 0, 0], 0),
            ([119, 77, 5.3, 71, 64, 0, 0, 0], 0),
            ([121, 79, 5.7, 73, 66, 0, 0, 0], 0),
            
            # 低风险边界样本 - 接近中风险但仍为低风险
            ([128, 83, 5.9, 76, 69, 0, 0, 0], 0),
            ([126, 81, 6.0, 78, 71, 0, 0, 0], 0),
            
            # 中风险样本 (label=1)
            ([130, 85, 6.0, 78, 70, 0, 0, 0], 1),
            ([135, 88, 6.5, 80, 72, 1, 0, 0], 1),
            ([138, 90, 6.8, 82, 74, 1, 0, 0], 1),
            ([140, 88, 7.0, 85, 75, 1, 0, 0], 1),
            ([132, 86, 7.2, 78, 76, 0, 1, 0], 1),
            ([136, 89, 6.6, 84, 73, 1, 0, 0], 1),
            ([128, 84, 7.5, 80, 78, 0, 1, 0], 1),
            ([142, 92, 6.4, 88, 71, 1, 0, 0], 1),
            ([130, 85, 8.0, 75, 72, 0, 1, 0], 1),
            ([125, 82, 7.8, 78, 75, 0, 1, 0], 1),
            ([133, 87, 6.3, 79, 73, 0, 0, 0], 1),
            ([137, 88, 6.7, 81, 74, 1, 0, 0], 1),
            
            # 中风险边界样本 - 接近低风险
            ([129, 84, 6.1, 77, 70, 0, 0, 0], 1),
            ([127, 83, 6.2, 79, 72, 0, 0, 0], 1),
            
            # 中风险边界样本 - 接近高风险
            ([143, 93, 7.8, 88, 77, 1, 1, 0], 1),
            ([144, 92, 7.5, 86, 76, 1, 0, 0], 1),
            
            # 高风险样本 (label=2)
            ([150, 95, 8.0, 90, 78, 1, 1, 0], 2),
            ([160, 100, 9.0, 95, 80, 1, 1, 0], 2),
            ([170, 105, 10.0, 100, 82, 1, 1, 1], 2),
            ([180, 110, 11.0, 110, 85, 1, 1, 1], 2),
            ([155, 98, 8.5, 92, 79, 1, 1, 0], 2),
            ([165, 102, 9.5, 98, 81, 1, 1, 1], 2),
            ([175, 108, 10.5, 105, 83, 1, 1, 1], 2),
            ([145, 94, 11.5, 88, 80, 1, 1, 0], 2),
            ([158, 100, 12.0, 95, 82, 1, 1, 1], 2),
            ([140, 90, 9.0, 115, 78, 1, 0, 1], 2),
            ([135, 88, 8.5, 120, 80, 0, 1, 1], 2),
            ([150, 95, 7.5, 55, 82, 1, 0, 1], 2),  # 心率过慢
            ([152, 96, 8.2, 91, 79, 1, 1, 0], 2),
            ([148, 94, 8.8, 89, 78, 1, 1, 0], 2),
            
            # 高风险边界样本 - 接近中风险
            ([146, 93, 7.9, 87, 77, 1, 1, 0], 2),
            ([147, 94, 8.1, 88, 78, 1, 0, 1], 2),
        ]
        
        X = np.array([d[0] for d in data])
        y = np.array([d[1] for d in data])
        
        return X, y
    
    @classmethod
    def _train_decision_tree(cls, X=None, y=None):
        """训练决策树模型"""
        if X is None or y is None:
            X, y = cls._generate_training_data()
        
        cls._decision_tree = DecisionTreeClassifier(
            max_depth=4,           # 限制深度，避免过拟合
            min_samples_split=3,   # 分裂需要至少3个样本
            min_samples_leaf=2,    # 叶子节点至少2个样本，产生更分散的概率
            criterion='gini'
        )
        cls._decision_tree.fit(X, y)
    
    @classmethod
    def _train_random_forest(cls, X=None, y=None):
        """训练随机森林模型"""
        if X is None or y is None:
            X, y = cls._generate_training_data()
        
        cls._random_forest = RandomForestClassifier(
            n_estimators=100,      # 100棵树
            max_depth=5,           # 每棵树最大深度
            min_samples_split=3,   # 分裂需要至少3个样本
            min_samples_leaf=2,    # 叶子节点至少2个样本
            random_state=42,       # 固定随机种子，保证可复现
            n_jobs=-1              # 使用所有CPU核心并行训练
        )
        cls._random_forest.fit(X, y)
    
    @classmethod
    def predict_risk(cls, 
                     bp_high: int, 
                     bp_low: int, 
                     blood_sugar: float, 
                     heart_rate: int,
                     age: int = 70,
                     has_hypertension: bool = False,
                     has_diabetes: bool = False,
                     has_heart_disease: bool = False) -> Dict[str, Any]:
        """
        使用机器学习模型预测风险等级
        
        Args:
            bp_high: 收缩压
            bp_low: 舒张压
            blood_sugar: 血糖值
            heart_rate: 心率
            age: 年龄
            has_hypertension: 是否有高血压病史
            has_diabetes: 是否有糖尿病史
            has_heart_disease: 是否有心脏病史
            
        Returns:
            预测结果，包含风险等级、概率和置信度
        """
        if not cls._is_loaded:
            cls.load_models()
        
        # 构建特征向量
        features = np.array([[
            bp_high, bp_low, blood_sugar, heart_rate,
            age, 
            1 if has_hypertension else 0,
            1 if has_diabetes else 0,
            1 if has_heart_disease else 0
        ]])
        
        # 使用逻辑回归预测
        features_scaled = cls._scaler.transform(features)
        lr_prediction = cls._risk_model.predict(features_scaled)[0]
        lr_probabilities = cls._risk_model.predict_proba(features_scaled)[0]
        
        # 使用决策树预测
        dt_prediction = cls._decision_tree.predict(features)[0]
        dt_probabilities = cls._decision_tree.predict_proba(features)[0]
        
        # 使用随机森林预测
        rf_prediction = cls._random_forest.predict(features)[0]
        rf_probabilities = cls._random_forest.predict_proba(features)[0]
        
        # 综合三个模型的结果（加权平均）
        # 随机森林权重0.5（更稳定），逻辑回归权重0.3，决策树权重0.2
        combined_proba = rf_probabilities * 0.5 + lr_probabilities * 0.3 + dt_probabilities * 0.2
        final_prediction = np.argmax(combined_proba)
        
        risk_levels = ["low", "medium", "high"]
        risk_names = {"low": "低风险", "medium": "中风险", "high": "高风险"}
        
        result = {
            "predicted_level": risk_levels[final_prediction],
            "predicted_level_name": risk_names[risk_levels[final_prediction]],
            "probabilities": {
                "low": round(float(combined_proba[0]), 4),
                "medium": round(float(combined_proba[1]), 4),
                "high": round(float(combined_proba[2]), 4)
            },
            "confidence": round(float(max(combined_proba)), 4),
            "model_details": {
                "logistic_regression": {
                    "prediction": risk_levels[lr_prediction],
                    "confidence": round(float(max(lr_probabilities)), 4)
                },
                "decision_tree": {
                    "prediction": risk_levels[dt_prediction],
                    "confidence": round(float(max(dt_probabilities)), 4)
                },
                "random_forest": {
                    "prediction": risk_levels[rf_prediction],
                    "confidence": round(float(max(rf_probabilities)), 4)
                }
            }
        }
        
        return result
    
    @classmethod
    def get_feature_importance(cls) -> Dict[str, float]:
        """获取决策树的特征重要性"""
        if cls._decision_tree is None:
            cls.load_models()
        
        importance = cls._decision_tree.feature_importances_
        return {
            name: round(float(imp), 4) 
            for name, imp in zip(cls.FEATURE_NAMES, importance)
        }
    
    @classmethod
    def get_model_info(cls) -> Dict[str, Any]:
        """获取模型信息"""
        if not cls._is_loaded:
            cls.load_models()
        
        return {
            "models": [
                {
                    "name": "随机森林 (Random Forest)",
                    "type": "random_forest",
                    "library": "scikit-learn",
                    "weight": 0.5,
                    "n_estimators": 100,
                    "max_depth": 5,
                    "description": "集成学习模型，由100棵决策树组成，预测更稳定准确"
                },
                {
                    "name": "逻辑回归 (Logistic Regression)",
                    "type": "logistic_regression",
                    "library": "scikit-learn",
                    "weight": 0.3,
                    "description": "多分类逻辑回归模型，用于预测风险等级概率"
                },
                {
                    "name": "决策树 (Decision Tree)",
                    "type": "decision_tree",
                    "library": "scikit-learn",
                    "weight": 0.2,
                    "max_depth": 4,
                    "description": "决策树分类器，基于规则进行风险分类"
                }
            ],
            "features": cls.FEATURE_NAMES,
            "feature_importance": cls.get_feature_importance(),
            "labels": ["低风险", "中风险", "高风险"],
            "is_loaded": cls._is_loaded
        }
