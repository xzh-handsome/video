import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 120000
})

request.interceptors.response.use(
  (res) => {
    const data = res.data
    if (data.code !== 200) {
      return Promise.reject(new Error(data.message || '请求失败'))
    }
    return data.data
  },
  (err) => Promise.reject(err)
)

export const aiApi = {
  chat: (message, context) => request.post('/ai/chat', { message, context }),
  generateScript: (data) => request.post('/ai/script/generate', data),
  splitStoryboard: (script, style) => request.post('/ai/storyboard/split', { script, style }),
  generateSubtitle: (script, language) => request.post('/ai/subtitle/generate', { script, language }),
  reviewContent: (content, type) => request.post('/ai/content/review', { content, type }),
  analyzeMultimodal: (data) => request.post('/ai/multimodal/analyze', data),
  generateVideo: (data) => request.post('/ai/video/generate', data),
  getVideoStatus: (taskId) => request.get(`/ai/video/status/${taskId}`)
}

export const taskApi = {
  list: () => request.get('/tasks'),
  get: (id) => request.get(`/tasks/${id}`),
  create: (data) => request.post('/tasks', data),
  delete: (id) => request.delete(`/tasks/${id}`),
  optimize: (taskId, instruction) => request.post('/tasks/optimize', { taskId, instruction }),
  batch: (topics, style, duration) => request.post('/tasks/batch', { topics, style, duration }),
  download: (id) => `/api/tasks/${id}/download`,
  getSteps: (id) => request.get(`/tasks/${id}/steps`)
}

export const materialApi = {
  list: (category) => request.get('/materials', { params: { category } }),
  stats: () => request.get('/materials/stats')
}

export const adminApi = {
  stats: () => request.get('/admin/stats')
}

export const uploadApi = {
  image: (file) => {
    const form = new FormData()
    form.append('file', file)
    return request.post('/upload/image', form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export default request
