<template>
  <div class="page-container">
    <el-page-header @back="goBack" title="返回" content="文章详情" />
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="18">
        <el-card>
          <article class="article-detail">
            <header class="article-header">
              <el-tag :type="getCategoryType(article.category)" size="small">{{ getCategoryName(article.category) }}</el-tag>
              <h1 class="article-title">{{ article.title }}</h1>
              <div class="article-meta">
                <span><el-icon><User /></el-icon>{{ article.author }}</span>
                <span><el-icon><Calendar /></el-icon>{{ article.publishDate }}</span>
                <span><el-icon><View /></el-icon>{{ article.views }} 阅读</span>
              </div>
            </header>
            
            <div class="article-content" v-html="article.content"></div>
            
            <footer class="article-footer">
              <div class="tags">
                <span>相关标签：</span>
                <el-tag v-for="tag in article.tags" :key="tag" size="small" class="tag-item">{{ tag }}</el-tag>
              </div>
              <div class="actions">
                <el-button :type="isCollected ? 'warning' : 'default'" @click="toggleCollect">
                  <el-icon><Star /></el-icon>{{ isCollected ? '已收藏' : '收藏' }}
                </el-button>
                <el-button @click="handleShare">
                  <el-icon><Share /></el-icon>分享
                </el-button>
              </div>
            </footer>
          </article>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card>
          <template #header>相关推荐</template>
          <div class="recommend-list">
            <div v-for="item in recommendList" :key="item.id" class="recommend-item" @click="handleViewRecommend(item)">
              <div class="title">{{ item.title }}</div>
              <div class="meta">{{ item.views }} 阅读</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Calendar, View, Star, Share } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const article = reactive({
  id: '',
  title: '高血压患者日常饮食注意事项',
  category: 'hypertension',
  author: '李医生',
  publishDate: '2026-01-20',
  views: 1256,
  tags: ['高血压', '饮食', '健康管理'],
  content: `
    <h2>一、控制钠盐摄入</h2>
    <p>高血压患者每日食盐摄入量应控制在6克以下。过多的钠会导致体内水分潴留，增加血容量，从而升高血压。</p>
    <p>建议措施：</p>
    <ul>
      <li>少吃腌制食品、咸菜等高盐食物</li>
      <li>烹饪时减少用盐量，可用醋、柠檬汁等调味</li>
      <li>购买食品时注意查看营养标签中的钠含量</li>
    </ul>
    
    <h2>二、增加钾的摄入</h2>
    <p>钾可以帮助排出体内多余的钠，有助于降低血压。建议多吃富含钾的食物。</p>
    <p>富含钾的食物包括：</p>
    <ul>
      <li>香蕉、橙子、葡萄等水果</li>
      <li>土豆、菠菜、西兰花等蔬菜</li>
      <li>豆类、坚果类</li>
    </ul>
    
    <h2>三、控制脂肪摄入</h2>
    <p>高脂肪饮食会增加心血管疾病风险。建议：</p>
    <ul>
      <li>选择瘦肉、去皮禽肉、鱼类</li>
      <li>减少油炸食品的摄入</li>
      <li>使用橄榄油、菜籽油等健康油脂</li>
    </ul>
    
    <h2>四、适量饮酒</h2>
    <p>过量饮酒会升高血压。如果饮酒，建议男性每日不超过25克酒精，女性不超过15克。最好能完全戒酒。</p>
    
    <h2>五、保持健康体重</h2>
    <p>超重和肥胖是高血压的重要危险因素。通过合理饮食和适当运动，将BMI控制在正常范围内（18.5-24.9）。</p>
    
    <h2>总结</h2>
    <p>高血压患者的饮食管理是长期工作，需要持之以恒。配合医生的治疗方案，坚持健康饮食，可以有效控制血压，降低心血管疾病风险。</p>
  `
})

const isCollected = ref(false)

const recommendList = ref([
  { id: 2, title: '糖尿病患者如何正确监测血糖', views: 892 },
  { id: 3, title: '老年人适合的运动方式推荐', views: 756 },
  { id: 4, title: '冠心病患者的日常护理指南', views: 645 },
  { id: 5, title: '老年人心理健康：如何应对孤独感', views: 534 }
])

const getCategoryType = (category) => {
  const map = {
    hypertension: 'danger',
    diabetes: 'warning',
    coronary: '',
    diet: 'success',
    exercise: 'info',
    mental: ''
  }
  return map[category] || ''
}

const getCategoryName = (category) => {
  const map = {
    hypertension: '高血压',
    diabetes: '糖尿病',
    coronary: '冠心病',
    diet: '饮食营养',
    exercise: '运动健身',
    mental: '心理健康'
  }
  return map[category] || category
}

const goBack = () => {
  router.back()
}

const toggleCollect = () => {
  isCollected.value = !isCollected.value
  ElMessage.success(isCollected.value ? '收藏成功' : '已取消收藏')
}

const handleShare = () => {
  ElMessage.success('分享链接已复制')
}

const handleViewRecommend = (item) => {
  router.push(`/family/knowledge/${item.id}`)
}

onMounted(() => {
  article.id = route.params.id
})
</script>

<style lang="scss" scoped>
.article-detail {
  .article-header {
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid #ebeef5;
    
    .article-title {
      font-size: 24px;
      font-weight: bold;
      margin: 16px 0;
      color: #303133;
    }
    
    .article-meta {
      display: flex;
      gap: 20px;
      color: #909399;
      font-size: 14px;
      
      span {
        display: flex;
        align-items: center;
        
        .el-icon {
          margin-right: 4px;
        }
      }
    }
  }
  
  .article-content {
    line-height: 1.8;
    color: #606266;
    
    :deep(h2) {
      font-size: 18px;
      color: #303133;
      margin: 24px 0 12px;
      padding-left: 12px;
      border-left: 4px solid #409eff;
    }
    
    :deep(p) {
      margin: 12px 0;
    }
    
    :deep(ul) {
      padding-left: 20px;
      
      li {
        margin: 8px 0;
      }
    }
  }
  
  .article-footer {
    margin-top: 40px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .tags {
      display: flex;
      align-items: center;
      
      span {
        color: #909399;
        margin-right: 8px;
      }
      
      .tag-item {
        margin-right: 8px;
      }
    }
  }
}

.recommend-list {
  .recommend-item {
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;
    cursor: pointer;
    
    &:last-child {
      border-bottom: none;
    }
    
    &:hover .title {
      color: #409eff;
    }
    
    .title {
      font-size: 14px;
      color: #606266;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      transition: color 0.3s;
    }
    
    .meta {
      font-size: 12px;
      color: #c0c4cc;
      margin-top: 4px;
    }
  }
}
</style>
