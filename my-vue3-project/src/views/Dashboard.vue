<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '../api'

const stats = ref({})
const loading = ref(true)

const modules = [
  { title: '多模态输入融合', desc: '文本/图像/音频/视频/姿态/草图/3D模型接入', path: '/multimodal', color: '#667eea' },
  { title: 'AI视频智能生成', desc: '文生视频、图生视频、虚拟人、场景生成', path: '/generate', color: '#764ba2' },
  { title: '智能编辑增强', desc: '字幕、配音、特效、画质增强、画幅适配', path: '/edit', color: '#f093fb' },
  { title: '素材资源中台', desc: '背景、音乐、数字人、模板、风格模型', path: '/materials', color: '#4facfe' },
  { title: '输出导出分发', desc: '多格式、多分辨率、批量导出', path: '/export', color: '#43e97b' },
  { title: '后台运维管理', desc: '任务队列、数据统计、合规审核', path: '/admin', color: '#fa709a' }
]

onMounted(async () => {
  try {
    stats.value = await adminApi.stats()
  } catch {
    stats.value = { totalTasks: 0, completedTasks: 0, processingTasks: 0 }
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <div class="page-title">系统概览</div>
    <div class="page-desc">多模态融合AI视频智能生成系统 — 全链路智能化视频自动化生产平台</div>

    <el-row :gutter="20" v-loading="loading">
      <el-col :span="6" v-for="item in [
        { label: '总任务数', value: stats.totalTasks || 0, icon: 'List' },
        { label: '已完成', value: stats.completedTasks || 0, icon: 'CircleCheck' },
        { label: '处理中', value: stats.processingTasks || 0, icon: 'Loading' },
        { label: '累计时长(秒)', value: stats.totalDuration || 0, icon: 'Timer' }
      ]" :key="item.label">
        <div class="stat-card">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </el-col>
    </el-row>

    <div class="page-card" style="margin-top: 20px">
      <h3 style="margin-bottom: 16px; color: #e8eaed">核心功能模块</h3>
      <el-row :gutter="16">
        <el-col :span="8" v-for="m in modules" :key="m.path" style="margin-bottom: 16px">
          <router-link :to="m.path" class="module-card" :style="{ borderColor: m.color }">
            <div class="module-title" :style="{ color: m.color }">{{ m.title }}</div>
            <div class="module-desc">{{ m.desc }}</div>
          </router-link>
        </el-col>
      </el-row>
    </div>

    <div class="page-card">
      <h3 style="margin-bottom: 12px; color: #e8eaed">系统核心能力</h3>
      <el-space wrap>
        <el-tag v-for="cap in ['多模态融合感知','AI智能创作','全自动后期','精细化调控','规模化产出','安全运维']" :key="cap" effect="dark">
          {{ cap }}
        </el-tag>
      </el-space>
    </div>
  </div>
</template>

<style scoped>
.stat-card {
  background: rgba(102, 126, 234, 0.1);
  border: 1px solid rgba(102, 126, 234, 0.2);
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  margin-bottom: 20px;
}
.stat-value { font-size: 32px; font-weight: 700; color: #667eea; }
.stat-label { font-size: 13px; color: #9aa0a6; margin-top: 8px; }
.module-card {
  display: block;
  padding: 20px;
  background: rgba(255,255,255,0.03);
  border-radius: 10px;
  border-left: 3px solid;
  text-decoration: none;
  transition: transform 0.2s, background 0.2s;
}
.module-card:hover { transform: translateY(-2px); background: rgba(255,255,255,0.06); }
.module-title { font-size: 16px; font-weight: 600; margin-bottom: 8px; }
.module-desc { font-size: 13px; color: #9aa0a6; line-height: 1.5; }
</style>
