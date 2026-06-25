<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTaskStore } from '../stores/task'
import { taskApi } from '../api'

const taskStore = useTaskStore()
const detailVisible = ref(false)
const currentTask = ref(null)
const optimizeInstruction = ref('')
const optimizing = ref(false)
const steps = ref([])
const stepsLoading = ref(false)
let pollTimer = null

onMounted(() => {
  taskStore.fetchTasks()
  pollTimer = setInterval(() => taskStore.fetchTasks(), 3000)
})

onUnmounted(() => { if (pollTimer) clearInterval(pollTimer) })

function statusType(status) {
  const map = {
    PENDING: 'info', PROCESSING: 'warning', COMPLETED: 'success', FAILED: 'danger', OPTIMIZING: 'warning',
    pending: 'info', processing: 'warning', completed: 'success', failed: 'danger', optimizing: 'warning',
    generating: 'warning'
  }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = {
    PENDING: '等待中', PROCESSING: '生成中', COMPLETED: '已完成', FAILED: '失败', OPTIMIZING: '优化中',
    pending: '等待中', processing: '生成中', completed: '已完成', failed: '失败', optimizing: '优化中',
    generating: '生成中'
  }
  return map[status] || status
}

function stepStatusType(status) {
  const map = {
    PENDING: 'info', PROCESSING: 'warning', COMPLETED: 'success', FAILED: 'danger'
  }
  return map[status] || 'info'
}

function stepStatusLabel(status) {
  const map = {
    PENDING: '等待中', PROCESSING: '执行中', COMPLETED: '已完成', FAILED: '失败'
  }
  return map[status] || status
}

async function showDetail(row) {
  currentTask.value = row
  detailVisible.value = true
  await fetchSteps(row.id)
}

async function fetchSteps(taskId) {
  stepsLoading.value = true
  try {
    steps.value = await taskApi.getSteps(taskId)
  } catch (e) {
    steps.value = []
  } finally {
    stepsLoading.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该任务？', '提示')
  await taskApi.delete(row.id)
  ElMessage.success('已删除')
  taskStore.fetchTasks()
}

async function handleOptimize() {
  if (!optimizeInstruction.value) { ElMessage.warning('请输入优化指令'); return }
  optimizing.value = true
  try {
    await taskApi.optimize(currentTask.value.id, optimizeInstruction.value)
    ElMessage.success('优化任务已提交')
    optimizeInstruction.value = ''
    taskStore.fetchTasks()
  } catch (e) { ElMessage.error(e.message) }
  finally { optimizing.value = false }
}

async function refreshVideo(task) {
  try {
    const res = await taskApi.get(task.id)
    Object.assign(task, res)
    await fetchSteps(task.id)
    ElMessage.success('已刷新')
  } catch (e) { ElMessage.error(e.message) }
}

async function refreshTask(task) {
  try {
    const res = await taskApi.get(task.id)
    Object.assign(task, res)
    ElMessage.success('任务状态已刷新')
  } catch (e) { ElMessage.error(e.message) }
}

async function downloadVideo(task) {
  // 检查任务状态
  if (task.status !== 'COMPLETED' && task.status !== 'completed') {
    ElMessage.warning('视频尚未生成完成，当前状态: ' + statusLabel(task.status))
    return
  }

  if (!task.videoUrl) {
    ElMessage.warning('视频URL不存在，请先刷新状态')
    return
  }

  try {
    // 获取视频下载地址
    const res = await fetch(`/api/tasks/${task.id}/download`)
    const data = await res.json()

    if (data.error) {
      ElMessage.error(data.error)
      return
    }

    if (data.url) {
      // 直接跳转到视频URL下载
      const link = document.createElement('a')
      link.href = data.url
      link.download = data.filename || `video_${task.title || task.id}.mp4`
      link.target = '_blank'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      ElMessage.success('开始下载视频')
    } else {
      ElMessage.error('无法获取视频下载地址')
    }
  } catch (e) {
    ElMessage.error('下载视频失败: ' + e.message)
  }
}

function formatDuration(ms) {
  if (!ms) return '-'
  if (ms < 1000) return ms + 'ms'
  return (ms / 1000).toFixed(1) + 's'
}
</script>

<template>
  <div>
    <div class="page-title">任务队列管理</div>
    <div class="page-desc">视频生成任务智能排队、实时进度监控、失败重试、迭代优化</div>

    <div class="page-card">
      <el-table :data="taskStore.tasks" v-loading="taskStore.loading" empty-text="暂无任务">
        <el-table-column prop="title" label="标题" min-width="150" />
        <el-table-column prop="type" label="类型" width="120" />
        <el-table-column prop="style" label="风格" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="进度" width="160">
          <template #default="{ row }">
            <el-progress :percentage="row.progress" :status="row.status === 'FAILED' ? 'exception' : row.status === 'COMPLETED' ? 'success' : ''" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button link type="warning" @click="refreshTask(row)">刷新</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="detailVisible" title="任务详情" width="800px" destroy-on-close>
      <template v-if="currentTask">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="标题">{{ currentTask.title }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ statusLabel(currentTask.status) }}</el-descriptions-item>
          <el-descriptions-item label="风格">{{ currentTask.style }}</el-descriptions-item>
          <el-descriptions-item label="画幅">{{ currentTask.aspectRatio }}</el-descriptions-item>
        </el-descriptions>
        <el-divider content-position="left">脚本</el-divider>
        <div class="markdown-body" style="max-height: 150px; overflow-y: auto">{{ currentTask.script }}</div>
        <el-divider content-position="left" v-if="currentTask.storyboard">分镜</el-divider>
        <div v-if="currentTask.storyboard" class="markdown-body" style="max-height: 150px; overflow-y: auto">{{ currentTask.storyboard }}</div>
        <el-divider content-position="left" v-if="currentTask.subtitles">字幕</el-divider>
        <div v-if="currentTask.subtitles" class="markdown-body" style="max-height: 100px; overflow-y: auto">{{ currentTask.subtitles }}</div>

        <!-- 视频制作步骤 -->
        <el-divider content-position="left">制作步骤</el-divider>
        <div v-loading="stepsLoading" style="min-height: 100px">
          <el-timeline v-if="steps.length > 0">
            <el-timeline-item
              v-for="step in steps"
              :key="step.id"
              :type="stepStatusType(step.status)"
              :timestamp="step.startTime"
              placement="top"
            >
              <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 4px">
                <el-tag :type="stepStatusType(step.status)" size="small">{{ stepStatusLabel(step.status) }}</el-tag>
                <span style="font-weight: bold">{{ step.stepName }}</span>
                <span style="color: #999; font-size: 12px">{{ step.modelName }}</span>
                <span v-if="step.duration" style="color: #666; font-size: 12px">耗时: {{ formatDuration(step.duration) }}</span>
              </div>
              <div v-if="step.outputText" style="color: #666; font-size: 13px; background: #f5f5f5; padding: 8px; border-radius: 4px; max-height: 80px; overflow-y: auto">
                {{ step.outputText }}
              </div>
              <div v-if="step.errorMessage" style="color: #f56c6c; font-size: 13px; margin-top: 4px">
                {{ step.errorMessage }}
              </div>
            </el-timeline-item>
          </el-timeline>
          <div v-else style="text-align: center; color: #999; padding: 20px">暂无步骤记录</div>
        </div>

        <el-divider content-position="left" v-if="currentTask.status === 'COMPLETED' || currentTask.status === 'completed'">视频预览</el-divider>
        <div v-if="currentTask.status === 'COMPLETED' || currentTask.status === 'completed'" style="margin-bottom: 16px">
          <div v-if="currentTask.videoUrl" style="padding: 16px; background: #f5f5f5; border-radius: 8px">
            <p style="margin-bottom: 8px; color: #666">视频ID: {{ currentTask.videoUrl }}</p>
            <el-button type="primary" size="small" @click="refreshVideo(currentTask)">刷新状态</el-button>
            <el-button type="success" size="small" @click="downloadVideo(currentTask)">下载视频</el-button>
          </div>
          <div v-else style="padding: 16px; background: #fff7e6; border-radius: 8px; color: #fa8c16">
            视频生成中，请稍候...
          </div>
        </div>
        <el-divider content-position="left">迭代优化</el-divider>
        <el-input v-model="optimizeInstruction" placeholder="输入优化指令，如：加快节奏、增加特写镜头..." />
        <el-button type="primary" style="margin-top: 10px" :loading="optimizing" @click="handleOptimize">
          提交优化
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>
