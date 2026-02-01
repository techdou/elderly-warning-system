<template>
  <div class="elderly-manage">
    <div class="page-card">
      <!-- 绑定的老年人列表 -->
      <div class="card-header">
        <h3>已绑定的老年人</h3>
        <el-button type="primary" @click="handleBind">
          <el-icon><Plus /></el-icon>
          绑定老年人
        </el-button>
      </div>
      
      <el-row :gutter="20" v-if="elderlyList.length > 0">
        <el-col :span="8" v-for="item in elderlyList" :key="item.id">
          <div class="elderly-card" @click="goDetail(item.id)">
            <div class="elderly-avatar">
              <el-avatar :size="60" :src="item.avatar">
                {{ item.name?.charAt(0) }}
              </el-avatar>
            </div>
            <div class="elderly-info">
              <div class="elderly-name">
                {{ item.name }}
                <el-tag size="small" :type="item.gender === 1 ? 'primary' : 'danger'">
                  {{ item.gender === 1 ? '男' : '女' }}
                </el-tag>
              </div>
              <div class="elderly-age">{{ getAge(item.birthDate) }}岁</div>
              <div class="elderly-relation">关系：{{ item.relationship }}</div>
              <div class="elderly-tags">
                <el-tag v-if="item.livingAlone" size="small" type="warning">独居</el-tag>
                <el-tag v-if="item.keyPerson" size="small" type="danger">重点人群</el-tag>
              </div>
            </div>
            <div class="elderly-status">
              <el-badge :value="item.alertCount" v-if="item.alertCount > 0" type="danger">
                <el-icon><Bell /></el-icon>
              </el-badge>
              <el-icon v-else class="normal"><CircleCheck /></el-icon>
            </div>
          </div>
        </el-col>
      </el-row>
      
      <el-empty v-else description="暂未绑定老年人，请点击上方按钮绑定" />
    </div>
    
    <!-- 绑定弹窗 -->
    <el-dialog v-model="bindDialogVisible" title="绑定老年人" width="500px">
      <el-form :model="bindForm" label-width="100px">
        <el-form-item label="老年人姓名">
          <el-input v-model="bindForm.name" placeholder="请输入老年人姓名" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="bindForm.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="与老年人关系">
          <el-select v-model="bindForm.relationship" placeholder="请选择" style="width: 100%">
            <el-option label="子女" value="子女" />
            <el-option label="配偶" value="配偶" />
            <el-option label="孙子女" value="孙子女" />
            <el-option label="其他亲属" value="其他亲属" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bindDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBindSubmit">确定绑定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getFamilyElderlyList, bindElderlyByIdCard } from '@/api/elderly'

const router = useRouter()
const bindDialogVisible = ref(false)
const loading = ref(false)
const bindLoading = ref(false)

const elderlyList = ref([])

const bindForm = reactive({
  name: '',
  idCard: '',
  relationship: ''
})

const getAge = (birthDate) => {
  if (!birthDate) return '-'
  const birth = new Date(birthDate)
  const today = new Date()
  let age = today.getFullYear() - birth.getFullYear()
  const monthDiff = today.getMonth() - birth.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
    age--
  }
  return age
}

const goDetail = (id) => {
  router.push(`/family/elderly/${id}`)
}

const handleBind = () => {
  Object.assign(bindForm, { name: '', idCard: '', relationship: '' })
  bindDialogVisible.value = true
}

const handleBindSubmit = async () => {
  if (!bindForm.name || !bindForm.idCard || !bindForm.relationship) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  bindLoading.value = true
  try {
    // 根据身份证号查找并绑定老年人
    await bindElderlyByIdCard({
      name: bindForm.name,
      idCard: bindForm.idCard,
      relationship: bindForm.relationship
    })
    ElMessage.success('绑定成功')
    bindDialogVisible.value = false
    fetchElderlyList()
  } catch (error) {
    console.error('绑定失败:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('绑定失败，请确认老年人信息正确')
    }
  } finally {
    bindLoading.value = false
  }
}

const fetchElderlyList = async () => {
  loading.value = true
  try {
    const res = await getFamilyElderlyList()
    elderlyList.value = res.data || []
  } catch (error) {
    console.error('获取老人列表失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchElderlyList()
})
</script>

<style lang="scss" scoped>
.elderly-manage {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      margin: 0;
      font-size: 16px;
      color: #303133;
    }
  }
  
  .elderly-card {
    display: flex;
    align-items: center;
    padding: 20px;
    background-color: #f5f7fa;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;
    margin-bottom: 20px;
    
    &:hover {
      background-color: #ecf5ff;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    }
    
    .elderly-avatar {
      margin-right: 15px;
    }
    
    .elderly-info {
      flex: 1;
      
      .elderly-name {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 5px;
        display: flex;
        align-items: center;
        gap: 8px;
      }
      
      .elderly-age {
        font-size: 14px;
        color: #909399;
        margin-bottom: 3px;
      }
      
      .elderly-relation {
        font-size: 13px;
        color: #606266;
        margin-bottom: 8px;
      }
      
      .elderly-tags {
        display: flex;
        gap: 5px;
      }
    }
    
    .elderly-status {
      font-size: 24px;
      
      .normal {
        color: #67c23a;
      }
    }
  }
}
</style>
