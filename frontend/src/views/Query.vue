<template>
  <div class="h-full flex flex-col overflow-hidden relative">
    <!-- Background Decor -->
    <div class="absolute top-0 left-0 w-full h-full overflow-hidden pointer-events-none -z-10">
      <div class="absolute -top-24 -right-24 w-96 h-96 bg-indigo-50 rounded-full blur-3xl opacity-50"></div>
      <div class="absolute top-1/2 -left-24 w-72 h-72 bg-blue-50 rounded-full blur-3xl opacity-50"></div>
    </div>

    <div class="max-w-4xl mx-auto w-full h-full flex flex-col overflow-hidden">
      <!-- Messages Area -->
      <div 
        ref="messageContainer"
        class="flex-1 overflow-y-auto mb-6 space-y-8 pr-2 scrollbar-thin scrollbar-thumb-slate-200"
      >
        <div v-for="(msg, index) in messages" :key="index" 
             :class="['flex w-full animate-in fade-in slide-in-from-bottom-4 duration-500', 
                      msg.role === 'user' ? 'justify-end' : 'justify-start']">
          
          <div :class="[
            'max-w-[90%] md:max-w-[80%] rounded-2xl px-5 py-4 shadow-sm relative group',
            msg.role === 'user' 
              ? 'bg-indigo-600 text-white rounded-tr-none shadow-indigo-100' 
              : 'bg-white text-slate-700 rounded-tl-none border border-slate-100 shadow-slate-100'
          ]">
            <!-- Role Badge -->
            <div :class="[
              'absolute -top-6 flex items-center gap-1.5 text-[10px] font-bold uppercase tracking-tight',
              msg.role === 'user' ? 'right-0 text-indigo-400' : 'left-0 text-slate-400'
            ]">
              <el-icon v-if="msg.role === 'assistant'"><Monitor /></el-icon>
              <el-icon v-else><UserFilled /></el-icon>
              <span>{{ msg.role === 'user' ? 'Client' : 'AI Assistant' }}</span>
            </div>

            <!-- Content -->
            <div class="whitespace-pre-wrap leading-relaxed text-[15px]">{{ msg.content }}</div>
            
            <!-- Result Data if any -->
            <div v-if="msg.data && msg.data.length" class="mt-4 overflow-hidden rounded-xl border border-slate-100 bg-slate-50/50">
               <el-table 
                :data="msg.data" 
                size="small" 
                stripe
                class="custom-table"
                header-cell-class-name="bg-slate-100! text-slate-600 font-bold"
               >
                 <el-table-column 
                  v-for="col in msg.columns" 
                  :key="col.prop" 
                  :prop="col.prop" 
                  :label="col.label"
                  show-overflow-tooltip
                 />
               </el-table>
            </div>

            <!-- Empty state if no data -->
            <div v-if="msg.data && !msg.data.length && msg.role === 'assistant' && !msg.content.includes('抱歉')" 
                 class="mt-3 p-4 bg-slate-50 rounded-xl border border-dashed border-slate-200 text-center">
               <el-icon class="text-slate-300" size="24"><Search /></el-icon>
               <p class="text-xs text-slate-400 mt-1">未找到匹配的记录</p>
            </div>

            <!-- Time -->
            <div :class="[
              'text-[9px] mt-2 opacity-50',
              msg.role === 'user' ? 'text-right' : 'text-left'
            ]">
              {{ new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) }}
            </div>
          </div>
        </div>
        
        <!-- Loading indicator -->
        <div v-if="loading" class="flex justify-start animate-pulse">
          <div class="bg-white rounded-2xl px-5 py-4 shadow-sm border border-slate-100 rounded-tl-none">
            <div class="flex gap-3 items-center">
              <div class="flex space-x-1">
                <div class="w-1.5 h-1.5 bg-indigo-400 rounded-full animate-bounce"></div>
                <div class="w-1.5 h-1.5 bg-indigo-400 rounded-full animate-bounce [animation-delay:0.2s]"></div>
                <div class="w-1.5 h-1.5 bg-indigo-400 rounded-full animate-bounce [animation-delay:0.4s]"></div>
              </div>
              <span class="text-xs font-medium text-slate-400">正在检索医院数据库...</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Suggestion Chips -->
      <div v-if="messages.length === 1 && !loading" class="flex flex-wrap gap-2 mb-4 animate-in fade-in slide-in-from-bottom-2 duration-700">
        <button 
          v-for="suggest in suggestions" 
          :key="suggest"
          @click="quickQuery(suggest)"
          class="px-3 py-1.5 bg-white border border-slate-200 rounded-full text-xs text-slate-600 hover:border-indigo-400 hover:text-indigo-600 hover:bg-indigo-50 transition-all shadow-sm active:scale-95"
        >
          {{ suggest }}
        </button>
      </div>

      <!-- Input Area -->
      <div class="relative">
        <div class="bg-white rounded-2xl shadow-xl shadow-slate-200/60 border border-slate-200 p-2.5 focus-within:ring-2 focus-within:ring-indigo-100 focus-within:border-indigo-300 transition-all duration-300 group">
          <div class="flex items-end gap-3">
            <div class="flex-1 bg-slate-50/50 rounded-xl px-1">
              <el-input
                v-model="userInput"
                type="textarea"
                :rows="2"
                placeholder="请输入您想查询的医学统计问题..."
                resize="none"
                class="custom-textarea"
                @keydown.enter.prevent="handleSend"
              />
            </div>
            <el-button 
              type="primary" 
              class="h-12 w-12 flex-shrink-0 !rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-lg shadow-indigo-100 active:scale-95 transition-all"
              :loading="loading"
              @click="handleSend"
            >
              <el-icon size="20" v-if="!loading"><Promotion /></el-icon>
            </el-button>
          </div>
        </div>
        <div class="absolute -bottom-6 left-0 w-full text-center">
          <p class="text-[10px] text-slate-400 font-medium">💡 提示：支持自然语言查询，如“查询外科医生名单”</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import request from '@/utils/request'
import { Monitor, UserFilled, Search, Promotion } from '@element-plus/icons-vue'

const userInput = ref('')
const loading = ref(false)
const messageContainer = ref(null)
const suggestions = [
  '查询所有科室',
  '有哪些医生？',
  '查看最近的手术记录',
  '患者基本信息统计',
  '挂号预约情况'
]

const messages = ref([
  {
    role: 'assistant',
    content: '您好！我是鼎医智能问数助手。我可以帮您快速调取医院各科室、医生、患者及手术等核心业务数据。请告诉我您想了解的内容。'
  }
])

const scrollToBottom = async () => {
  await nextTick()
  if (messageContainer.value) {
    messageContainer.value.scrollTo({
      top: messageContainer.value.scrollHeight,
      behavior: 'smooth'
    })
  }
}

watch(messages, () => {
  scrollToBottom()
}, { deep: true })

const quickQuery = (text) => {
  userInput.value = text
  handleSend()
}

const handleSend = async () => {
  if (!userInput.value.trim() || loading.value) return

  const userMsg = userInput.value
  messages.value.push({
    role: 'user',
    content: userMsg
  })
  userInput.value = ''
  loading.value = true

  try {
    const data = await request.post('/query', { query: userMsg })
    messages.value.push({
      role: 'assistant',
      content: data.answer,
      data: data.results,
      columns: data.columns
    })
  } catch (error) {
    messages.value.push({
      role: 'assistant',
      content: '抱歉，系统暂时无法连接到数据库。请检查后端服务是否已启动。'
    })
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style>
.custom-textarea .el-textarea__inner {
  border: none !important;
  box-shadow: none !important;
  background: transparent !important;
  padding: 12px;
  font-size: 14px;
  color: #475569;
}

.custom-table {
  --el-table-header-bg-color: #f8fafc;
  --el-table-row-hover-bg-color: #f1f5f9;
}

.animate-in {
  animation: slide-in-bottom 0.5s ease-out forwards;
}

@keyframes slide-in-bottom {
  from { transform: translateY(20px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}
</style>
