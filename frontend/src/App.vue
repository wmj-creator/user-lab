<script setup>
import { ref } from 'vue'
import axios from 'axios'

const api = axios.create({ baseURL: 'http://localhost:8080/api/users' })
const aiApi = axios.create({ baseURL: 'http://localhost:8080/api/ai' })
const token = ref('')
const username = ref('')
const password = ref('')
const users = ref([])
const form = ref({ name: '', email: '' })
const editingId = ref(null)
const error = ref('')
const question = ref('')
const answer = ref('')
const sources = ref([])
const asking = ref(false)

api.interceptors.request.use(config => {
  if (token.value) config.headers.Authorization = `Bearer ${token.value}`
  return config
})

aiApi.interceptors.request.use(config => {
  if (token.value) config.headers.Authorization = `Bearer ${token.value}`
  return config
})

function reset() {
  editingId.value = null
  form.value = { name: '', email: '' }
}

function showError(e) {
  error.value = `请求失败：${e.response?.status ?? '网络错误'}，请检查输入和服务状态`
}

async function login() {
  try {
    const response = await axios.post(
      'http://localhost:8080/api/auth/login',
      { username: username.value, password: password.value }
    )
    token.value = response.data.token
    password.value = ''
    await load()
  } catch (e) {
    password.value = ''
    showError(e)
  }
}

function logout() {
  token.value = ''
  users.value = []
  reset()
  error.value = ''
  question.value = ''
  answer.value = ''
  sources.value = []
}

async function load() {
  try {
    users.value = (await api.get('')).data
    error.value = ''
  } catch (e) {
    showError(e)
  }
}

function edit(u) {
  editingId.value = u.id
  form.value = { name: u.name, email: u.email }
}

async function save() {
  try {
    if (editingId.value === null) await api.post('', form.value)
    else await api.put(`/${editingId.value}`, form.value)
    reset()
    await load()
  } catch (e) {
    showError(e)
  }
}

async function remove(id) {
  if (!confirm('确定删除该用户吗？')) return
  try {
    await api.delete(`/${id}`)
    if (editingId.value === id) reset()
    await load()
  } catch (e) {
    showError(e)
  }
}

async function askAI() {
  if (!question.value.trim()) return
  asking.value = true
  answer.value = ''
  sources.value = []
  error.value = ''
  try {
    const response = await aiApi.post('/ask', { question: question.value.trim() })
    answer.value = response.data.answer
    sources.value = response.data.sources || []
  } catch (e) {
    showError(e)
  } finally {
    asking.value = false
  }
}
</script>

<template>
  <main>
    <h1>用户管理</h1>
    <p>在此维护用户信息</p>
    <p v-if="error" role="alert">{{ error }}</p>

    <form v-if="!token" @submit.prevent="login">
      <input
        v-model="username"
        autocomplete="username"
        placeholder="账号"
        required
      >
      <input
        v-model="password"
        type="password"
        autocomplete="current-password"
        placeholder="密码"
        required
      >
      <button type="submit">登录</button>
    </form>
    <button v-else type="button" @click="logout">退出登录</button>

    <form @submit.prevent="save">
      <label>姓名 <input v-model.trim="form.name" maxlength="50" required></label>
      <label>邮箱 <input v-model.trim="form.email" type="email" maxlength="100" required></label>
      <button type="submit">{{ editingId === null ? '新增' : '保存修改' }}</button>
      <button type="button" @click="reset">清空</button>
    </form>

    <section v-if="token" class="ai-panel">
      <h2>课程问答助手</h2>
      <form @submit.prevent="askAI">
        <label>问题
          <textarea v-model.trim="question" rows="3" maxlength="500" placeholder="例如：删除用户后如何验证？" required></textarea>
        </label>
        <button type="submit" :disabled="asking">{{ asking ? '回答中…' : '提问' }}</button>
      </form>
      <div v-if="answer" class="answer-box">
        <p>{{ answer }}</p>
        <p v-if="sources.length">来源：{{ sources.join('、') }}</p>
      </div>
    </section>

    <table>
      <thead>
        <tr>
          <th>ID</th>
          <th>姓名</th>
          <th>邮箱</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="u in users" :key="u.id">
          <td>{{ u.id }}</td>
          <td>{{ u.name }}</td>
          <td>{{ u.email }}</td>
          <td>
            <button @click="edit(u)">编辑</button>
            <button @click="remove(u.id)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
  </main>
</template>

<style scoped>
main {
  max-width: 850px;
  margin: 2rem auto;
  font-family: sans-serif;
}

form {
  display: flex;
  flex-wrap: wrap;
  gap: 0.7rem;
  margin-bottom: 1rem;
}

table {
  border-collapse: collapse;
  width: 100%;
}

th,
td {
  border: 1px solid #ccc;
  padding: 0.5rem;
  text-align: left;
}

button {
  margin-right: 0.3rem;
}

.ai-panel {
  border: 1px solid #ccc;
  border-radius: 6px;
  padding: 1rem;
  margin-bottom: 1rem;
}

.ai-panel label {
  flex: 1;
}

textarea {
  width: 100%;
  box-sizing: border-box;
}

.answer-box {
  background: #f6f6f6;
  border-radius: 6px;
  padding: 0.8rem;
  white-space: pre-wrap;
}
</style>
