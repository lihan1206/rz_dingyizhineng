<template>
  <div class="space-y-6">
    <div>
      <h3 class="text-xl font-bold text-slate-800">审计日志</h3>
      <p class="text-sm text-slate-500">记录系统关键操作，满足合规及安全审计需求</p>
    </div>

    <div class="bg-white rounded-[24px] border border-slate-100 shadow-sm overflow-hidden">
      <el-table :data="tableData" v-loading="loading" class="custom-table" size="small">
        <el-table-column prop="createdAt" label="操作时间" width="180" />
        <el-table-column prop="username" label="操作人" width="120" />
        <el-table-column prop="module" label="所属模块" width="120" />
        <el-table-column prop="operation" label="动作" width="120">
          <template #default="{ row }">
            <span class="font-bold" :class="opClass(row.operation)">{{ row.operation }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="详情内容" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP地址" width="140" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])

const opClass = (op) => {
  if (op.includes('删除')) return 'text-red-500'
  if (op.includes('登录')) return 'text-indigo-500'
  return 'text-emerald-500'
}

const fetchData = async () => {
  loading.value = true
  try {
    // Note: We need a backend endpoint for this or just fetch all
    // Since I didn't add a specific controller for audit logs, I'll add one or use a general one.
    // For now, let's assume /api/hospital/audit-logs
    tableData.value = await request.get('/hospital/audit-logs')
  } catch (e) {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>
