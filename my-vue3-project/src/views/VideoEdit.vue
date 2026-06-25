<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { aiApi } from '../api'

const script = ref('')
const subtitleResult = ref('')
const reviewResult = ref('')
const loading = ref(false)

const editModules = [
  { key: 'subtitle', title: '智能字幕', desc: '文本/语音自动转字幕，多语种支持' },
  { key: 'audio', title: '音频处理', desc: 'AI配音、配乐匹配、音效添加、降噪混缩' },
  { key: 'effect', title: '特效包装', desc: '贴纸、滤镜、转场、片头片尾、水印' },
  { key: 'enhance', title: '画质增强', desc: '超分放大、色彩矫正、HDR、防抖修复' },
  { key: 'adapt', title: '画幅适配', desc: '9:16/16:9/1:1互转，AI补边，补帧至60fps' }
]

const subtitleLang = ref('简体中文')
const reviewType = ref('视频脚本')

async function genSubtitle() {
  if (!script.value) { ElMessage.warning('请输入脚本'); return }
  loading.value = true
  try {
    const res = await aiApi.generateSubtitle(script.value, subtitleLang.value)
    subtitleResult.value = res.subtitles
    ElMessage.success('字幕生成完成')
  } catch (e) { ElMessage.error(e.message) }
  finally { loading.value = false }
}

async function reviewContent() {
  if (!script.value) { ElMessage.warning('请输入待审核内容'); return }
  loading.value = true
  try {
    const res = await aiApi.reviewContent(script.value, reviewType.value)
    reviewResult.value = res.result
    ElMessage.success('合规审核完成')
  } catch (e) { ElMessage.error(e.message) }
  finally { loading.value = false }
}
</script>

<template>
  <div>
    <div class="page-title">AI智能编辑与画质增强</div>
    <div class="page-desc">依托 AI 全自动完成字幕制作、音频处理、特效包装、画质优化</div>

    <el-row :gutter="16" style="margin-bottom: 20px">
      <el-col :span="4" v-for="m in editModules" :key="m.key">
        <div class="edit-module">
          <div class="edit-title">{{ m.title }}</div>
          <div class="edit-desc">{{ m.desc }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-card">
          <h4 style="margin-bottom: 12px">输入内容</h4>
          <el-input v-model="script" type="textarea" :rows="8" placeholder="输入视频脚本或待处理文本..." />
          <div style="margin-top: 16px">
            <el-form inline>
              <el-form-item label="字幕语言">
                <el-select v-model="subtitleLang" style="width: 120px">
                  <el-option label="简体中文" value="简体中文" />
                  <el-option label="繁体中文" value="繁体中文" />
                  <el-option label="English" value="English" />
                  <el-option label="双语" value="中英双语" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="loading" @click="genSubtitle">生成字幕</el-button>
              </el-form-item>
            </el-form>
            <el-form inline style="margin-top: 8px">
              <el-form-item label="审核类型">
                <el-select v-model="reviewType" style="width: 120px">
                  <el-option label="视频脚本" value="视频脚本" />
                  <el-option label="字幕文本" value="字幕文本" />
                  <el-option label="音频内容" value="音频内容" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="warning" :loading="loading" @click="reviewContent">合规审核</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <el-tabs>
          <el-tab-pane label="字幕结果">
            <div class="page-card" style="min-height: 200px">
              <div v-if="subtitleResult" class="markdown-body">{{ subtitleResult }}</div>
              <el-empty v-else description="点击生成字幕" :image-size="60" />
            </div>
          </el-tab-pane>
          <el-tab-pane label="合规审核">
            <div class="page-card" style="min-height: 200px">
              <div v-if="reviewResult" class="markdown-body">{{ reviewResult }}</div>
              <el-empty v-else description="点击合规审核" :image-size="60" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.edit-module {
  background: rgba(255,255,255,0.03);
  border-radius: 8px;
  padding: 14px;
  text-align: center;
  margin-bottom: 12px;
  border: 1px solid rgba(255,255,255,0.06);
}
.edit-title { font-size: 14px; font-weight: 600; color: #667eea; margin-bottom: 6px; }
.edit-desc { font-size: 11px; color: #9aa0a6; line-height: 1.4; }
</style>
