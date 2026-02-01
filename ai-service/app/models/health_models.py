"""
健康数据相关模型
"""
from sqlalchemy import Column, BigInteger, String, Text, Integer, DateTime, DECIMAL, Date, SmallInteger
from sqlalchemy.dialects.mysql import TINYINT
from sqlalchemy.sql import func
from app.database import Base


class ElderlyInfo(Base):
    """老年人档案表"""
    __tablename__ = 'elderly_info'
    
    id = Column(BigInteger, primary_key=True, autoincrement=True, comment='主键ID')
    name = Column(String(50), nullable=False, comment='姓名')
    gender = Column(TINYINT, default=1, comment='性别')
    birth_date = Column(Date, nullable=False, comment='出生日期')
    id_card = Column(String(18), nullable=False, unique=True, comment='身份证号')
    phone = Column(String(20), comment='手机号')
    emergency_phone = Column(String(20), comment='紧急联系电话')
    community_id = Column(BigInteger, comment='所属社区ID')
    address = Column(String(255), comment='详细地址')
    grid_worker_id = Column(BigInteger, comment='网格员ID')
    living_alone = Column(TINYINT, default=0, comment='是否独居')
    key_person = Column(TINYINT, default=0, comment='是否重点人群')
    status = Column(TINYINT, default=1, comment='状态')
    deleted = Column(TINYINT, default=0, comment='删除标志')
    
    def get_age(self):
        """计算年龄"""
        from datetime import date
        today = date.today()
        return today.year - self.birth_date.year - (
            (today.month, today.day) < (self.birth_date.month, self.birth_date.day)
        )


class ElderlyChronicDisease(Base):
    """老年人慢性病关联表"""
    __tablename__ = 'elderly_chronic_disease'
    
    id = Column(BigInteger, primary_key=True, autoincrement=True, comment='主键ID')
    elderly_id = Column(BigInteger, nullable=False, comment='老年人ID')
    disease_type_id = Column(BigInteger, nullable=False, comment='慢性病类型ID')
    diagnosis_date = Column(Date, comment='确诊日期')
    severity = Column(TINYINT, default=1, comment='严重程度')
    current_status = Column(TINYINT, default=1, comment='当前状态')
    deleted = Column(TINYINT, default=0, comment='删除标志')


class HealthRecord(Base):
    """健康记录表"""
    __tablename__ = 'health_record'
    
    id = Column(BigInteger, primary_key=True, autoincrement=True, comment='主键ID')
    elderly_id = Column(BigInteger, nullable=False, comment='老年人ID')
    blood_pressure_high = Column(Integer, comment='收缩压（mmHg）')
    blood_pressure_low = Column(Integer, comment='舒张压（mmHg）')
    blood_sugar = Column(DECIMAL(5, 2), comment='血糖（mmol/L）')
    blood_sugar_type = Column(TINYINT, default=1, comment='血糖类型（1-空腹，2-餐后）')
    heart_rate = Column(Integer, comment='心率（次/分）')
    temperature = Column(DECIMAL(4, 1), comment='体温（℃）')
    blood_oxygen = Column(Integer, comment='血氧饱和度（%）')
    weight = Column(DECIMAL(5, 2), comment='体重（kg）')
    height = Column(DECIMAL(5, 2), comment='身高（cm）')
    bmi = Column(DECIMAL(4, 1), comment='BMI')
    record_time = Column(DateTime, nullable=False, comment='记录时间')
    data_source = Column(TINYINT, default=1, comment='数据来源')
    recorder_id = Column(BigInteger, comment='填报人ID')
    remark = Column(String(500), comment='备注')
    create_time = Column(DateTime, server_default=func.now(), comment='创建时间')
    deleted = Column(TINYINT, default=0, comment='删除标志')
    
    def to_dict(self):
        """转换为字典"""
        return {
            'id': self.id,
            'elderlyId': self.elderly_id,
            'bloodPressureHigh': self.blood_pressure_high,
            'bloodPressureLow': self.blood_pressure_low,
            'bloodSugar': float(self.blood_sugar) if self.blood_sugar else None,
            'bloodSugarType': self.blood_sugar_type,
            'heartRate': self.heart_rate,
            'temperature': float(self.temperature) if self.temperature else None,
            'bloodOxygen': self.blood_oxygen,
            'recordTime': self.record_time.isoformat() if self.record_time else None
        }
