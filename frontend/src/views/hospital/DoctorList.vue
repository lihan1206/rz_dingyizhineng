<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <div>
        <h3 class="text-xl font-bold text-slate-800">医生管理</h3>
        <p class="text-sm text-slate-500">维护医师专业信息及排班岗位</p>
      </div>
      <div class="flex gap-4">
        <el-select v-model="deptFilter" placeholder="按科室筛选" clearable class="!w-48" @change="fetchData">
          <el-option v-for="d in depts" :key="d.id" :label="d.name" :value="d.id" />
        </el-select>
        <el-button type="primary" class="!rounded-xl" @click="handleAdd">
          <el-icon class="mr-1"><Plus /></el-icon>添加医生
        </el-button>
      </div>
    </div>

    <div class="bg-white rounded-[24px] border border-slate-100 shadow-sm overflow-hidden">
      <el-table :data="tableData" v-loading="loading" class="custom-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="dept_name" label="所属科室">
          <template #default="{ row }">{{ row.department?.name }}</template>
        </el-table-column>
        <el-table-column prop="title" label="职称" />
        <el-table-column prop="specialty" label="擅长领域" show-overflow-tooltip />
        <el-table-column label="操作" width="180" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="confirmDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑资料' : '录入医生'" width="500px" class="!rounded-[24px]">
      <el-form :model="form" label-width="80px" class="px-4">
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="所属科室">
          <el-select v-model="form.dept_id" class="w-full">
            <el-option v-for="d in depts" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职称">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="擅长领域">
          <el-input v-model="form.specialty" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex gap-3 px-4 pb-4">
          <el-button class="flex-1 !rounded-xl" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" class="flex-1 !rounded-xl" @click="submitForm">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <DeleteConfirm ref="deleteRef" type="医生" @confirm="handleDelete" />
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
const depts = ref([])
const deptFilter = ref(null)
const deleteRef = ref(null)
const curRow = ref(null)

const dialogVisible = ref(false)
const form = reactive({ id: null, name: '', dept_id: '', title: '', specialty: '' })

const fetchDepts = async () => {
  depts.value = await request.get('/hospital/departments')
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = deptFilter.value ? { deptId: deptFilter.value } : {}
    tableData.value = await request.get('/hospital/doctors', { params })
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  Object.assign(form, { id: null, name: '', dept_id: '', title: '', specialty: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, { ...row, dept_id: row.department?.id })
  dialogVisible.value = true
}

const submitForm = async () => {
  const payload = { ...form, department: { id: form.dept_id } }
  await request.post('/hospital/doctors', payload)
  ElMessage.success('操作成功')
  dialogVisible.value = false
  fetchData()
}

const confirmDelete = (row) => {
  curRow.value = row
  deleteRef.value.show()
}

const handleDelete = async ({ hide }) => {
  try {
    await request.delete(`/hospital/doctors/${curRow.value.id}`)
    ElMessage.success('已删除')
    fetchData()
  } finally {
    hide()
  }
}

onMounted(() => {
  fetchDepts()
  fetchData()
})
</script>
