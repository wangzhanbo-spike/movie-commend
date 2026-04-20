<template>
  <div v-if="visible" class="overlay" @click.self="close">
    <div class="modal">
      <button class="close" @click="close">✕</button>

      <!-- 登录 -->
      <template v-if="mode === 'login'">
        <h2>登录</h2>
        <div class="form-group">
          <label>邮箱</label>
          <input v-model="form.email" type="email" placeholder="请输入邮箱" />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="form.password" type="password" placeholder="请输入密码" />
        </div>
        <div class="form-actions">
          <button class="btn-primary" @click="handleLogin" :disabled="loading">
            {{ loading ? '登录中...' : '登 录' }}
          </button>
        </div>
        <div class="switch-text">
          <span @click="mode = 'reset'">忘记密码？</span>
           · 还没有账号？<span @click="mode = 'register'">立即注册</span>
        </div>
      </template>

      <!-- 注册 -->
      <template v-else-if="mode === 'register'">
        <h2>注册</h2>
        <div class="form-group">
          <label>邮箱</label>
          <input v-model="form.email" type="email" placeholder="请输入邮箱" />
        </div>
        <div class="form-group">
          <label>验证码</label>
          <div class="code-row">
            <input v-model="form.code" placeholder="输入验证码" />
            <button @click="sendRegCode" :disabled="countdown > 0">
              {{ countdown > 0 ? countdown + 's' : '获取验证码' }}
            </button>
          </div>
        </div>
        <div class="form-group">
          <label>用户名</label>
          <input v-model="form.username" placeholder="请输入用户名" />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="form.password" type="password" placeholder="字母+数字，至少6位" />
        </div>
        <div class="form-actions">
          <button class="btn-primary" @click="handleRegister" :disabled="loading">
            {{ loading ? '注册中...' : '注 册' }}
          </button>
        </div>
        <div class="switch-text">
          已有账号？<span @click="mode = 'login'">去登录</span>
        </div>
      </template>

      <!-- 找回密码 -->
      <template v-else>
        <h2>找回密码</h2>
        <div class="form-group">
          <label>邮箱</label>
          <input v-model="form.email" type="email" placeholder="请输入注册邮箱" />
        </div>
        <div class="form-group">
          <label>验证码</label>
          <div class="code-row">
            <input v-model="form.code" placeholder="输入验证码" />
            <button @click="sendResetCode" :disabled="countdown > 0">
              {{ countdown > 0 ? countdown + 's' : '获取验证码' }}
            </button>
          </div>
        </div>
        <div class="form-group">
          <label>新密码</label>
          <input v-model="form.password" type="password" placeholder="字母+数字，至少6位" />
        </div>
        <div class="form-actions">
          <button class="btn-primary" @click="handleReset" :disabled="loading">
            {{ loading ? '重置中...' : '重置密码' }}
          </button>
        </div>
        <div class="switch-text">
          想起密码了？<span @click="mode = 'login'">去登录</span>
        </div>
      </template>

      <!-- 错误提示 -->
      <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import api from '../utils/api'
import { useUserStore } from '../stores/user'

const props = defineProps({ visible: Boolean })
const emit = defineEmits(['close'])
const userStore = useUserStore()

const mode = ref('login') // login | register | reset
const loading = ref(false)
const errorMsg = ref('')
const countdown = ref(0)

const form = reactive({ email: '', password: '', username: '', code: '' })

watch(() => props.visible, (v) => {
  if (v) { errorMsg.value = ''; Object.keys(form).forEach(k => form[k] = '') }
})

function close() { emit('close') }

let timer = null
function startCountdown() {
  countdown.value = 60
  timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) clearInterval(timer)
  }, 1000)
}

async function sendRegCode() {
  try {
    errorMsg.value = ''
    await api.post('/user/sendCode', { email: form.email })
    startCountdown()
  } catch (e) { errorMsg.value = e.message }
}

async function sendResetCode() {
  try {
    errorMsg.value = ''
    await api.post('/user/sendResetCode', { email: form.email })
    startCountdown()
  } catch (e) { errorMsg.value = e.message }
}

async function handleLogin() {
  try {
    loading.value = true; errorMsg.value = ''
    const res = await api.post('/user/login', { email: form.email, password: form.password })
    if (!res?.data) throw new Error('登录失败，请稍后重试')
    userStore.setLogin(res.data.token, res.data.user)
    close()
  } catch (e) { errorMsg.value = e.message }
  finally { loading.value = false }
}

async function handleRegister() {
  try {
    loading.value = true; errorMsg.value = ''
    await api.post('/user/register', {
      email: form.email, username: form.username,
      password: form.password, code: form.code
    })
    errorMsg.value = ''
    mode.value = 'login'
    // 注册成功后切到登录
  } catch (e) { errorMsg.value = e.message }
  finally { loading.value = false }
}

async function handleReset() {
  try {
    loading.value = true; errorMsg.value = ''
    await api.post('/user/resetPassword', {
      email: form.email, newPassword: form.password, code: form.code
    })
    errorMsg.value = ''
    mode.value = 'login'
  } catch (e) { errorMsg.value = e.message }
  finally { loading.value = false }
}
</script>

<style scoped>
.error-msg {
  color: #ef4444;
  font-size: 0.85rem;
  text-align: center;
  margin-top: 12px;
}
</style>
