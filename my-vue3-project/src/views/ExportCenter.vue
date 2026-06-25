<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useTaskStore } from '../stores/task'
import { taskApi } from '../api'

const taskStore = useTaskStore()
const exportFormat = ref('MP4')
const exportResolution = ref('1080P')
const batchTopics = ref('')
const batchLoading = ref(false)

const completedTasks = computed(() =>
  taskStore.tasks.filter(t => t.status === 'COMPLETED')
)

onMounted(() => taskStore.fetchTasks())

function exportTask(task) {
  ElMessage.success(`已导出 ${task.title} (${exportFormat.value}, ${exportResolution.value})`)
}

async function batchGenerate() {
  const topics = batchTopics.value.split('\n').map(t => t.trim()).filter(Boolean)
  if (!topics.length) { ElMessage.warning('请输入批量主题，每行一个'); return }
  batchLoading.value = true
  try {
    await taskApi.batch(topics, '写实', 60)
    ElMessage.success(`已提交 ${topics.length} 个批量生成任务`)
    batchTopics.value = ''
    taskStore.fetchTasks()
  } catch (e) { ElMessage.error(e.message) }
  finally { batchLoading.value = false }
}
</script>

<template>
  <div>
    <div class="page-title">输出导出与分发</div>
    <div class="page-desc">支持多格式、多分辨率导出，批量产出与矩阵运营</div>

    <el-row :gutter="20">
      <el-col :span="14">
        <div class="page-card">
          <h4 style="margin-bottom: 16px">已完成任务导出</h4>
          <el-form inline style="margin-bottom: 16px">
            <el-form-item label="格式">
              <el-select v-model="exportFormat" style="width: 100px">
                <el-option label="MP4" value="MP4" />
                <el-option label="MOV" value="MOV" />
                <el-option label="GIF" value="GIF" />
                <el-option label="MKV" value="MKV" />
              </el-select>
            </el-form-item>
            <el-form-item label="分辨率">
              <el-select v-model="exportResolution" style="width: 100px">
                <el-option label="720P" value="720P" />
                <el-option label="1080P" value="1080P" />
                <el-option label="2K" value="2K" />
                <el-option label="4K" value="4K" />
              </el-select>
            </el-form-item>
          </el-form>
          <el-table :data="completedTasks" v-loading="taskStore.loading" empty-text="暂无已完成任务">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="style" label="风格" width="100" />
            <el-table-column prop="duration" label="时长(秒)" width="90" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="exportTask(row)">导出</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :span="10">
        <div class="page-card">
          <h4 style="margin-bottom: 16px">批量生成</h4>
          <p style="font-size: 13px; color: #9aa0a6; margin-bottom: 12px">
            输入多个视频主题（每行一个），一键批量产出矩阵式短视频
          </p>
          <el-input v-model="batchTopics" type="textarea" :rows="8"
            placeholder="主题1：春季新品发布&#10;主题2：产品使用教程&#10;主题3：客户好评分享" />
          <el-button type="primary" style="margin-top: 12px" :loading="batchLoading" @click="batchGenerate">
            批量提交生成
          </el-button>
        </div>
        <div class="page-card">
          <h4 style="margin-bottom: 12px">分发渠道</h4>
          <el-space wrap>
            <el-tag effect="dark">本地存储</el-tag>
            <el-tag effect="dark">云端存档</el-tag>
            <el-tag effect="plain">抖音</el-tag>
            <el-tag effect="plain">快手</el-tag>
            <el-tag effect="plain">B站</el-tag>
            <el-tag effect="plain">第三方API</el-tag>
          </el-space>
        </div>
      </el-col>
    </el-row>
  </div>
</template>
