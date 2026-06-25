<script setup>
import { ref, onMounted } from 'vue'
import { adminApi, aiApi } from '../api'

const stats = ref({})
const chatMessage = ref('')
const chatReply = ref('')
const chatLoading = ref(false)
const loading = ref(true)

onMounted(async () => {
  try {
    stats.value = await adminApi.stats()
  } finally {
    loading.value = false
  }
})

async function sendChat() {
  if (!chatMessage.value) return
  chatLoading.value = true
  try {
    const res = await aiApi.chat(chatMessage.value, '你是多模态融合AI视频智能生成系统的运维助手，帮助管理员管理系统。')
    chatReply.value = res.reply
  } catch (e) {
    chatReply.value = '请求失败: ' + e.message
  } finally {
    chatLoading.value = false
  }
}
</script>

<template>
  <div>
    <div class="page-title">后台管理与运维</div>
    <div class="page-desc">用户权限、模型运维、任务队列、数据统计、安全合规管控</div>

    <el-row :gutter="20" v-loading="loading">
      <el-col :span="16">
        <div class="page-card">
          <h4 style="margin-bottom: 16px">数据统计</h4>
          <el-row :gutter="16">
            <el-col :span="6">
              <div class="admin-stat">
                <div class="val">{{ stats.totalTasks || 0 }}</div>
                <div class="lbl">总任务</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="admin-stat">
                <div class="val success">{{ stats.completedTasks || 0 }}</div>
                <div class="lbl">已完成</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="admin-stat">
                <div class="val warning">{{ stats.processingTasks || 0 }}</div>
                <div class="lbl">处理中</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="admin-stat">
                <div class="val danger">{{ stats.failedTasks || 0 }}</div>
                <div class="lbl">失败</div>
              </div>
            </el-col>
          </el-row>
        </div>

        <div class="page-card">
          <h4 style="margin-bottom: 16px">热门风格分布</h4>
          <el-table :data="stats.popularStyles || []" empty-text="暂无数据">
            <el-table-column prop="style" label="风格" />
            <el-table-column prop="count" label="使用次数" />
          </el-table>
        </div>

        <div class="page-card">
          <h4 style="margin-bottom: 12px">系统运维模块</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="AI模型">Doubao-Seed-2.0-Code</el-descriptions-item>
            <el-descriptions-item label="推理服务">火山方舟 Coding Plan</el-descriptions-item>
            <el-descriptions-item label="任务队列">内存队列 (演示)</el-descriptions-item>
            <el-descriptions-item label="内容审核">AI 智能合规审核</el-descriptions-item>
            <el-descriptions-item label="权限管理">管理员 / 创作者 / 访客</el-descriptions-item>
            <el-descriptions-item label="累计时长">{{ stats.totalDuration || 0 }} 秒</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="page-card">
          <h4 style="margin-bottom: 12px">AI 运维助手</h4>
          <el-input v-model="chatMessage" type="textarea" :rows="3" placeholder="询问系统运维问题..." />
          <el-button type="primary" style="margin-top: 10px" :loading="chatLoading" @click="sendChat">
            发送
          </el-button>
          <div v-if="chatReply" class="markdown-body" style="margin-top: 16px; padding: 12px; background: rgba(0,0,0,0.2); border-radius: 8px">
            {{ chatReply }}
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.admin-stat { text-align: center; padding: 16px; background: rgba(255,255,255,0.03); border-radius: 8px; }
.admin-stat .val { font-size: 28px; font-weight: 700; color: #667eea; }
.admin-stat .val.success { color: #43e97b; }
.admin-stat .val.warning { color: #e6a23c; }
.admin-stat .val.danger { color: #f56c6c; }
.admin-stat .lbl { font-size: 12px; color: #9aa0a6; margin-top: 6px; }
</style>
