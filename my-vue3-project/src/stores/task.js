import { defineStore } from 'pinia'
import { ref } from 'vue'
import { taskApi } from '../api'

export const useTaskStore = defineStore('task', () => {
  const tasks = ref([])
  const loading = ref(false)

  async function fetchTasks() {
    loading.value = true
    try {
      tasks.value = await taskApi.list()
    } finally {
      loading.value = false
    }
  }

  return { tasks, loading, fetchTasks }
})
