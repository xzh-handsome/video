import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/dashboard' },
  { path: '/dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '系统概览' } },
  { path: '/multimodal', name: 'Multimodal', component: () => import('../views/MultimodalInput.vue'), meta: { title: '多模态输入' } },
  { path: '/generate', name: 'Generate', component: () => import('../views/VideoGenerate.vue'), meta: { title: 'AI视频生成' } },
  { path: '/edit', name: 'Edit', component: () => import('../views/VideoEdit.vue'), meta: { title: '智能编辑' } },
  { path: '/materials', name: 'Materials', component: () => import('../views/MaterialLibrary.vue'), meta: { title: '素材库' } },
  { path: '/export', name: 'Export', component: () => import('../views/ExportCenter.vue'), meta: { title: '导出分发' } },
  { path: '/tasks', name: 'Tasks', component: () => import('../views/TaskList.vue'), meta: { title: '任务队列' } },
  { path: '/admin', name: 'Admin', component: () => import('../views/AdminPanel.vue'), meta: { title: '后台管理' } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
