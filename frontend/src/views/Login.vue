<template>
  <div class="h-screen w-full flex items-center justify-center bg-slate-900 overflow-hidden font-sans relative">
    <!-- Background Decor -->
    <div class="absolute inset-0 overflow-hidden">
      <div class="absolute -top-[10%] -left-[10%] w-[40%] h-[40%] bg-indigo-500/10 rounded-full blur-[120px]"></div>
      <div class="absolute top-[60%] left-[60%] w-[50%] h-[50%] bg-blue-500/10 rounded-full blur-[120px]"></div>
    </div>

    <div class="w-full max-w-md p-8 bg-white/5 backdrop-blur-3xl rounded-[32px] border border-white/10 shadow-2xl relative z-10 animate-in fade-in zoom-in duration-700">
      <div class="text-center mb-10">
        <div class="inline-flex p-4 rounded-2xl bg-indigo-600 shadow-xl shadow-indigo-500/20 mb-6">
          <el-icon size="42" color="white"><Monitor /></el-icon>
        </div>
        <h1 class="text-3xl font-extrabold text-white tracking-tight mb-2">鼎医智能问数</h1>
        <p class="text-slate-400 text-sm font-medium tracking-widest uppercase">Intelligent Medical Analytics</p>
      </div>

      <el-form :model="loginForm" class="space-y-6">
        <el-form-item>
          <div class="w-full relative group">
            <div class="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500 transition-colors group-focus-within:text-indigo-400">
              <el-icon size="20"><User /></el-icon>
            </div>
            <input 
              v-model="loginForm.username"
              type="text" 
              placeholder="用户名"
              class="w-full bg-white/5 border border-white/10 rounded-2xl py-4 pl-12 pr-4 text-white placeholder:text-slate-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/50 focus:border-indigo-500/50 transition-all"
            />
          </div>
        </el-form-item>

        <el-form-item>
          <div class="w-full relative group">
            <div class="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500 transition-colors group-focus-within:text-indigo-400">
              <el-icon size="20"><Lock /></el-icon>
            </div>
            <input 
              v-model="loginForm.password"
              type="password" 
              placeholder="密码"
              class="w-full bg-white/5 border border-white/10 rounded-2xl py-4 pl-12 pr-4 text-white placeholder:text-slate-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/50 focus:border-indigo-500/50 transition-all"
              @keyup.enter="handleLogin"
            />
          </div>
        </el-form-item>

        <el-button 
          type="primary" 
          class="!w-full !h-14 !rounded-2xl !bg-indigo-600 hover:!bg-indigo-500 !border-none !text-lg !font-bold shadow-xl shadow-indigo-600/30 active:scale-[0.98] transition-all"
          :loading="loading"
          @click="handleLogin"
        >
          即刻开启
        </el-button>
      </el-form>

      <div class="mt-8 pt-8 border-t border-white/5 text-center">
        <p class="text-slate-500 text-xs">默认管理员账户: admin / Admin@123</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { Monitor, User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    return ElMessage.warning('请输入用户名和密码')
  }

  loading.value = true
  try {
    const user = await request.post('/auth/login', loginForm)
    userStore.setUser(user)
    ElMessage.success('欢迎回来，' + user.username)
    router.push('/')
  } catch (error) {
    // Error is handled by request interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.animate-in {
  animation: zoom-in 0.6s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

@keyframes zoom-in {
  from { opacity: 0; transform: scale(0.95) translateY(10px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}
</style>
