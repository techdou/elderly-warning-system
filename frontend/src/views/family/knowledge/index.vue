<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>健康知识</span>
      </template>

      <!-- 分类标签 -->
      <div class="category-tabs">
        <el-radio-group v-model="currentCategory" @change="handleCategoryChange">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="hypertension">高血压</el-radio-button>
          <el-radio-button label="diabetes">糖尿病</el-radio-button>
          <el-radio-button label="coronary">冠心病</el-radio-button>
          <el-radio-button label="diet">饮食营养</el-radio-button>
          <el-radio-button label="exercise">运动健身</el-radio-button>
          <el-radio-button label="mental">心理健康</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 搜索框 -->
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索健康知识..."
          prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
        />
      </div>

      <!-- 文章列表 -->
      <div class="article-list">
        <div v-for="article in articleList" :key="article.id" class="article-item" @click="handleView(article)">
          <div class="article-content">
            <div class="article-header">
              <el-tag :type="getCategoryType(article.category)" size="small">{{ getCategoryName(article.category) }}</el-tag>
              <span class="views"><el-icon><View /></el-icon>{{ article.views }}</span>
            </div>
            <h3 class="article-title">{{ article.title }}</h3>
            <p class="article-summary">{{ article.summary }}</p>
            <div class="article-footer">
              <span class="author">{{ article.author }}</span>
              <span class="date">{{ article.publishDate }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 加载更多 -->
      <div class="load-more">
        <el-button v-if="hasMore" @click="loadMore" :loading="loading">加载更多</el-button>
        <span v-else class="no-more">没有更多了</span>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { View } from '@element-plus/icons-vue'

const router = useRouter()

const currentCategory = ref('')
const searchKeyword = ref('')
const articleList = ref([])
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)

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

const getList = async (reset = false) => {
  if (reset) {
    page.value = 1
    articleList.value = []
  }
  
  loading.value = true
  
  // 模拟数据
  setTimeout(() => {
    const newArticles = [
      {
        id: 1,
        title: '高血压患者日常饮食注意事项',
        summary: '高血压患者在日常饮食中需要特别注意控制钠盐摄入，增加钾的摄入，保持均衡营养...',
        category: 'hypertension',
        author: '李医生',
        publishDate: '2026-01-20',
        views: 1256,
        cover: ''
      },
      {
        id: 2,
        title: '糖尿病患者如何正确监测血糖',
        summary: '血糖监测是糖尿病管理的重要环节，本文将详细介绍血糖监测的时间、方法和注意事项...',
        category: 'diabetes',
        author: '张医生',
        publishDate: '2026-01-18',
        views: 892,
        cover: ''
      },
      {
        id: 3,
        title: '老年人适合的运动方式推荐',
        summary: '适当的运动对老年人健康至关重要，但要选择适合自己身体状况的运动方式...',
        category: 'exercise',
        author: '王医生',
        publishDate: '2026-01-15',
        views: 756,
        cover: ''
      },
      {
        id: 4,
        title: '冠心病患者的日常护理指南',
        summary: '冠心病患者需要在日常生活中注意多个方面，包括用药、饮食、运动、情绪管理等...',
        category: 'coronary',
        author: '李医生',
        publishDate: '2026-01-12',
        views: 645,
        cover: ''
      },
      {
        id: 5,
        title: '老年人心理健康：如何应对孤独感',
        summary: '老年人常常面临孤独感的困扰，本文将介绍几种有效的应对方法...',
        category: 'mental',
        author: '陈医生',
        publishDate: '2026-01-10',
        views: 534,
        cover: ''
      },
      {
        id: 6,
        title: '健康饮食：老年人每日营养搭配',
        summary: '老年人的营养需求与年轻人有所不同，合理搭配每日饮食对健康非常重要...',
        category: 'diet',
        author: '营养师刘',
        publishDate: '2026-01-08',
        views: 423,
        cover: ''
      },
      {
        id: 7,
        title: '高血压患者用药指导',
        summary: '高血压患者需要长期服药，本文介绍常用降压药物的使用方法、注意事项和副作用...',
        category: 'hypertension',
        author: '王医生',
        publishDate: '2026-01-05',
        views: 389,
        cover: ''
      },
      {
        id: 8,
        title: '糖尿病患者饮食指导',
        summary: '糖尿病患者的饮食管理是控制血糖的关键，本文介绍糖尿病患者的饮食原则和食物选择...',
        category: 'diabetes',
        author: '营养师张',
        publishDate: '2026-01-03',
        views: 356,
        cover: ''
      },
      {
        id: 9,
        title: '老年人康复锻炼建议',
        summary: '老年人适当的康复锻炼可以提高生活质量，本文介绍适合老年人的康复锻炼方法...',
        category: 'exercise',
        author: '陈医生',
        publishDate: '2025-12-30',
        views: 324,
        cover: ''
      },
      {
        id: 10,
        title: '慢性病风险预防提示',
        summary: '慢性病的预防胜于治疗，本文介绍慢性病的风险因素和预防措施...',
        category: 'diet',
        author: '李医生',
        publishDate: '2025-12-28',
        views: 298,
        cover: ''
      },
      {
        id: 11,
        title: '老年人用药安全指南',
        summary: '老年人用药需要特别注意安全，本文介绍老年人用药的基本原则和注意事项...',
        category: 'mental',
        author: '张医生',
        publishDate: '2025-12-25',
        views: 276,
        cover: ''
      },
      {
        id: 12,
        title: '心血管疾病预防与保健',
        summary: '心血管疾病是老年人的常见疾病，本文介绍心血管疾病的预防和保健措施...',
        category: 'coronary',
        author: '王医生',
        publishDate: '2025-12-20',
        views: 254,
        cover: ''
      }
    ]
    
    articleList.value = [...articleList.value, ...newArticles]
    hasMore.value = page.value < 3
    loading.value = false
  }, 500)
}

const handleCategoryChange = () => {
  getList(true)
}

const handleSearch = () => {
  getList(true)
}

const handleView = (article) => {
  router.push(`/family/knowledge/${article.id}`)
}

const loadMore = () => {
  page.value++
  getList()
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.category-tabs {
  margin-bottom: 20px;
}

.search-box {
  margin-bottom: 20px;
  max-width: 400px;
}

.article-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.article-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }
  
  .article-content {
    flex: 1;
    padding: 12px 16px;
    display: flex;
    flex-direction: column;
    
    .article-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;
      
      .views {
        font-size: 12px;
        color: #909399;
        
        .el-icon {
          margin-right: 4px;
        }
      }
    }
    
    .article-title {
      font-size: 16px;
      font-weight: 500;
      margin: 0 0 8px 0;
      color: #303133;
      display: -webkit-box;
      -webkit-line-clamp: 1;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
    
    .article-summary {
      font-size: 13px;
      color: #909399;
      line-height: 1.5;
      flex: 1;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      margin: 0;
    }
    
    .article-footer {
      display: flex;
      justify-content: space-between;
      font-size: 12px;
      color: #c0c4cc;
      margin-top: 8px;
    }
  }
}

.load-more {
  text-align: center;
  margin-top: 30px;
  
  .no-more {
    color: #909399;
    font-size: 14px;
  }
}
</style>
