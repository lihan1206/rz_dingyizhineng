<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <div>
        <h3 class="text-xl font-bold text-slate-800">用户管理</h3>
        <p class="text-sm text-slate-500">配置系统访问权限及安全策略</p>
      </div>
      <el-button type="primary" class="!rounded-xl" @click="handleAdd">
        <el-icon class="mr-1"><Plus /></el-icon>添加用户
      </el-button>
    </div>

    <div class="bg-white rounded-[24px] border border-slate-100 shadow-sm overflow-hidden">
      <el-table :data="tableData" v-loading="loading" class="custom-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="role" label="权限角色">
          <template #default="{ row }">
            <el-tag :type="row.role === '管理员' ? 'danger' : 'info'" effect="dark" class="!rounded-lg">
              {{ row.role }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-switch v-model="row.status" active-value="启用" inactive-value="禁用" @change="fetchData" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" />
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <el-button link type="danger" @click="confirmDelete(row)" :disabled="row.username === 'admin'">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" title="创建新用户" width="500px" class="!rounded-[24px]">
      <el-form :model="form" label-width="80px" class="px-4">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="初始密码">
          <el-input v-model="form.password" type="password" show-password />
          <p class="text-[10px] text-slate-400 mt-1">需包含大小写字母、数字及特殊字符，长度≥8位</p>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" class="w-full">
            <el-option label="管理员" value="管理员" />
            <el-option label="操作员" value="操作员" />
            <el-option label="访客" value="访客" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex gap-3 px-4 pb-4">
          <el-button class="flex-1 !rounded-xl" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" class="flex-1 !rounded-xl" @click="submitForm">创建</el-button>
        </div>
      </template>
    </el-dialog>

    <DeleteConfirm ref="deleteRef" type="用户账户" @confirm="handleDelete" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import DeleteConfirm from '@/components/DeleteConfirm.vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const deleteRef = ref(null)
const curRow = ref(null)

const dialogVisible = ref(false)
const form = reactive({ username: '', password: '', role: '访客' })

const fetchData = async () => {
  loading.value = true
  try {
    tableData.value = await request.get('/auth/users')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  Object.assign(form, { username: '', password: '', role: '访客' })
  dialogVisible.value = true
}

const submitForm = async () => {
  try {
    await request.post('/auth/users', form)
    ElMessage.success('用户创建成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) {}
}

const confirmDelete = (row) => {
  curRow.value = row
  deleteRef.value.show()
}

const handleDelete = async ({ hide }) => {
  try {
    await request.delete(`/auth/users/${curRow.value.id}`)
    ElMessage.success('账户已注销')
    fetchData()
  } finally {
    hide()
  }
}

onMounted(fetchData)
</script>
