<template>
  <aside class="w-64 bg-slate-900 text-slate-300 flex flex-col h-full shadow-2xl relative z-40">
    <!-- Logo Section -->
    <div class="p-6 border-b border-slate-800/50 flex items-center gap-3">
      <div class="bg-indigo-600 p-2 rounded-xl shadow-lg shadow-indigo-900/50">
        <el-icon size="24" color="white"><DataAnalysis /></el-icon>
      </div>
      <div>
        <h1 class="text-lg font-extrabold text-white tracking-tight">鼎医智能</h1>
        <p class="text-[10px] text-slate-500 font-medium tracking-wider uppercase">Data Intelligence</p>
      </div>
    </div>

    <!-- Navigation -->
    <nav class="flex-1 p-4 space-y-1 overflow-y-auto scrollbar-none">
      <router-link 
        v-for="item in menuItems" 
        :key="item.path"
        :to="item.path"
        class="flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-200 group relative"
        :class="[
          $route.path === item.path 
            ? 'bg-indigo-600/10 text-indigo-400 font-bold' 
            : 'hover:bg-slate-800 hover:text-white'
        ]"
      >
        <el-icon size="20" class="transition-transform group-hover:scale-110">
          <component :is="item.icon" />
        </el-icon>
        <span class="text-sm">{{ item.name }}</span>
        
        <!-- Active Indicator -->
        <div v-if="$route.path === item.path" class="absolute left-0 w-1 h-6 bg-indigo-500 rounded-r-full"></div>
      </router-link>
    </nav>

    <!-- Footer -->
    <div class="p-4 border-t border-slate-800/50">
      <div class="bg-slate-800/50 rounded-xl p-3 flex items-center gap-3">
        <div class="w-2 h-2 rounded-full bg-emerald-500"></div>
        <span class="text-xs font-medium text-slate-400 uppercase tracking-widest">Version v1.0</span>
      </div>
    </div>
  </aside>
</template>

<script setup>
import { 
  DataAnalysis, 
  OfficeBuilding, 
  UserFilled, 
  User, 
  Files, 
  Calendar, 
  Lock,
  Document
} from '@element-plus/icons-vue'

const menuItems = [
  { name: '智能问数', path: '/query', icon: DataAnalysis },
  { name: '科室管理', path: '/departments', icon: OfficeBuilding },
  { name: '医生管理', path: '/doctors', icon: UserFilled },
  { name: '患者管理', path: '/patients', icon: User },
  { name: '手术管理', path: '/surgeries', icon: Files },
  { name: '预约管理', path: '/appointments', icon: Calendar },
  { name: '用户管理', path: '/users', icon: Lock },
  { name: '审计日志', path: '/audit-logs', icon: Document }
]
</script>

<style scoped>
.scrollbar-none::-webkit-scrollbar {
  display: none;
}
</style>
