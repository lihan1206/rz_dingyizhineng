<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <div>
        <h3 class="text-xl font-bold text-slate-800">手术管理</h3>
        <p class="text-sm text-slate-500">安排与跟踪临床手术进展状态</p>
      </div>
      <el-button type="primary" class="!rounded-xl" @click="handleAdd">
        <el-icon class="mr-1"><Plus /></el-icon>安排手术
      </el-button>
    </div>

    <div class="bg-white rounded-[24px] border border-slate-100 shadow-sm overflow-hidden">
      <el-table :data="tableData" v-loading="loading" class="custom-table">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="患者姓名">
          <template #default="{ row }">{{ row.patient?.name }}</template>
        </el-table-column>
        <el-table-column label="主刀医生">
          <template #default="{ row }">{{ row.doctor?.name }}</template>
        </el-table-column>
        <el-table-column prop="surgery_name" label="手术名称" />
        <el-table-column prop="surgery_date" label="手术日期" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light" class="!rounded-lg">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="confirmDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑手术' : '安排新手术'" width="500px" class="!rounded-[24px]">
      <el-form :model="form" label-width="80px" class="px-4">
        <el-form-item label="手术名称">
          <el-input v-model="form.surgery_name" />
        </el-form-item>
        <el-form-item label="患者">
          <el-select v-model="form.patient_id" class="w-full">
            <el-option v-for="p in patients" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="主刀医生">
          <el-select v-model="form.doctor_id" class="w-full">
            <el-option v-for="d in doctors" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="手术日期">
          <el-date-picker v-model="form.surgery_date" type="date" class="!w-full" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" class="w-full">
            <el-option label="待进行" value="待进行" />
            <el-option label="进行中" value="进行中" />
            <el-option label="已完成" value="已完成" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex gap-3 px-4 pb-4">
          <el-button class="flex-1 !rounded-xl" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" class="flex-1 !rounded-xl" @click="submitForm">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <DeleteConfirm ref="deleteRef" type="手术记录" @confirm="handleDelete" />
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
const patients = ref([])
const doctors = ref([])
const deleteRef = ref(null)
const curRow = ref(null)

const dialogVisible = ref(false)
const form = reactive({ id: null, surgery_name: '', patient_id: '', doctor_id: '', surgery_date: '', status: '待进行' })

const statusType = (s) => ({ '已完成': 'success', '进行中': 'warning', '待进行': 'info' }[s])

const fetchData = async () => {
  loading.value = true
  try {
    tableData.value = await request.get('/hospital/surgeries')
  } finally {
    loading.value = false
  }
}

const fetchOptions = async () => {
  patients.value = await request.get('/hospital/patients')
  doctors.value = await request.get('/hospital/doctors')
}

const handleAdd = () => {
  Object.assign(form, { id: null, surgery_name: '', patient_id: '', doctor_id: '', surgery_date: '', status: '待进行' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, { ...row, patient_id: row.patient?.id, doctor_id: row.doctor?.id })
  dialogVisible.value = true
}

const submitForm = async () => {
  const payload = { 
    ...form, 
    patient: { id: form.patient_id }, 
    doctor: { id: form.doctor_id } 
  }
  await request.post('/hospital/surgeries', payload)
  ElMessage.success('更新成功')
  dialogVisible.value = false
  fetchData()
}

const confirmDelete = (row) => {
  curRow.value = row
  deleteRef.value.show()
}

const handleDelete = async ({ hide }) => {
  try {
    await request.delete(`/hospital/surgeries/${curRow.value.id}`)
    ElMessage.success('已移除')
    fetchData()
  } finally {
    hide()
  }
}

onMounted(() => {
  fetchData()
  fetchOptions()
})
</script>
