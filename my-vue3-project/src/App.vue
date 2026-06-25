<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  DataAnalysis, Upload, VideoCamera, Edit, FolderOpened,
  Download, List, Setting
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const menus = [
  { path: '/dashboard', title: '系统概览', icon: DataAnalysis },
  { path: '/multimodal', title: '多模态输入', icon: Upload },
  { path: '/generate', title: 'AI视频生成', icon: VideoCamera },
  { path: '/edit', title: '智能编辑', icon: Edit },
  { path: '/materials', title: '素材库', icon: FolderOpened },
  { path: '/export', title: '导出分发', icon: Download },
  { path: '/tasks', title: '任务队列', icon: List },
  { path: '/admin', title: '后台管理', icon: Setting }
]

const activeMenu = computed(() => route.path)
</script>

<template>
  <el-container class="layout">
    <el-aside width="240px" class="aside">
      <div class="logo">
        <el-icon :size="28" color="#667eea"><VideoCamera /></el-icon>
        <div>
          <div class="logo-title">多模态AI视频</div>
          <div class="logo-sub">智能生成系统</div>
        </div>
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#1a1f2e"
        text-color="#b0b8c4"
        active-text-color="#667eea"
        router
      >
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.title }}</span>
        </el-menu-item>
      </el-menu>
      <div class="aside-footer">
        <el-tag type="success" size="small">Doubao-Seed-2.0-Code</el-tag>
      </div>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span>{{ route.meta.title || '多模态融合AI视频智能生成系统' }}</span>
        <el-button type="primary" size="small" @click="router.push('/generate')">
          开始创作
        </el-button>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout { height: 100vh; }
.aside {
  background: #1a1f2e;
  border-right: 1px solid rgba(255,255,255,0.06);
  display: flex;
  flex-direction: column;
}
.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255,255,255,0.06);
}
.logo-title { font-size: 16px; font-weight: 700; color: #fff; }
.logo-sub { font-size: 11px; color: #667eea; margin-top: 2px; }
.aside-footer { padding: 16px 20px; margin-top: auto; }
.header {
  background: #161b26;
  border-bottom: 1px solid rgba(255,255,255,0.06);
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #e8eaed;
  font-size: 18px;
  font-weight: 500;
}
.main {
  background: #0f1419;
  overflow-y: auto;
}
.el-menu { border-right: none; }
</style>
