<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <div>
        <h3 class="text-xl font-bold text-slate-800">挂号预约</h3>
        <p class="text-sm text-slate-500">处理患者门诊预约及挂号费收缴</p>
      </div>
      <el-button type="primary" class="!rounded-xl" @click="handleAdd">
        <el-icon class="mr-1"><Plus /></el-icon>新增预约
      </el-button>
    </div>

    <div class="bg-white rounded-[24px] border border-slate-100 shadow-sm overflow-hidden">
      <el-table :data="tableData" v-loading="loading" class="custom-table">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="患者">
          <template #default="{ row }">{{ row.patient?.name }}</template>
        </el-table-column>
        <el-table-column label="挂号医生">
          <template #default="{ row }">{{ row.doctor?.name }} ({{ row.department?.name }})</template>
        </el-table-column>
        <el-table-column prop="appointmentDate" label="预约日期" />
        <el-table-column prop="fee" label="挂号费 (元)">
          <template #default="{ row }">¥{{ row.fee?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="confirmDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑预约' : '新预约挂号'" width="500px" class="!rounded-[24px]">
      <el-form :model="form" label-width="80px" class="px-4">
        <el-form-item label="患者">
          <el-select v-model="form.patient_id" class="w-full">
            <el-option v-for="p in patients" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择医生">
          <el-select v-model="form.doctor_id" class="w-full">
            <el-option v-for="d in doctors" :key="d.id" :label="`${d.name} (${d.department?.name})`" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="form.appointmentDate" type="date" class="!w-full" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="挂号费">
          <el-input-number v-model="form.fee" :min="0" :precision="2" class="!w-full" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex gap-3 px-4 pb-4">
          <el-button class="flex-1 !rounded-xl" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" class="flex-1 !rounded-xl" @click="submitForm">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <DeleteConfirm ref="deleteRef" type="预约记录" @confirm="handleDelete" />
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
const form = reactive({ id: null, patient_id: '', doctor_id: '', appointmentDate: '', fee: 0 })

const fetchData = async () => {
  loading.value = true
  try {
    tableData.value = await request.get('/hospital/appointments')
  } finally {
    loading.value = false
  }
}

const fetchOptions = async () => {
  patients.value = await request.get('/hospital/patients')
  doctors.value = await request.get('/hospital/doctors')
}

const handleAdd = () => {
  Object.assign(form, { id: null, patient_id: '', doctor_id: '', appointmentDate: '', fee: 0 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, { 
    ...row, 
    patient_id: row.patient?.id, 
    doctor_id: row.doctor?.id 
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  const doc = doctors.value.find(d => d.id === form.doctor_id)
  const payload = { 
    ...form, 
    patient: { id: form.patient_id }, 
    doctor: { id: form.doctor_id },
    department: { id: doc?.department?.id }
  }
  await request.post('/hospital/appointments', payload)
  ElMessage.success('登记成功')
  dialogVisible.value = false
  fetchData()
}

const confirmDelete = (row) => {
  curRow.value = row
  deleteRef.value.show()
}

const handleDelete = async ({ hide }) => {
  try {
    await request.delete(`/hospital/appointments/${curRow.value.id}`)
    ElMessage.success('已注销')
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
