<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <div>
        <h3 class="text-xl font-bold text-slate-800">患者管理</h3>
        <p class="text-sm text-slate-500">查询及维护患者病案基础信息</p>
      </div>
      <div class="flex gap-4">
        <el-input 
          v-model="searchKey" 
          placeholder="姓名 / 身份证号搜索..." 
          class="!w-64" 
          clearable
          @input="fetchData"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" class="!rounded-xl" @click="handleAdd">
          <el-icon class="mr-1"><Plus /></el-icon>录入患者
        </el-button>
      </div>
    </div>

    <div class="bg-white rounded-[24px] border border-slate-100 shadow-sm overflow-hidden">
      <el-table :data="tableData" v-loading="loading" class="custom-table">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column prop="id_card" label="身份证号" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="confirmDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑信息' : '新患者录入'" width="500px" class="!rounded-[24px]">
      <el-form :model="form" label-width="80px" class="px-4">
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="form.age" :min="0" :max="150" class="!w-full" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="form.id_card" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex gap-3 px-4 pb-4">
          <el-button class="flex-1 !rounded-xl" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" class="flex-1 !rounded-xl" @click="submitForm">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <DeleteConfirm ref="deleteRef" type="患者档案" @confirm="handleDelete" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import DeleteConfirm from '@/components/DeleteConfirm.vue'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const searchKey = ref('')
const deleteRef = ref(null)
const curRow = ref(null)

const dialogVisible = ref(false)
const form = reactive({ id: null, name: '', gender: '男', age: 30, id_card: '', phone: '' })

const fetchData = async () => {
  loading.value = true
  try {
    const params = searchKey.value ? { keyword: searchKey.value } : {}
    tableData.value = await request.get('/hospital/patients', { params })
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  Object.assign(form, { id: null, name: '', gender: '男', age: 30, id_card: '', phone: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const submitForm = async () => {
  await request.post('/hospital/patients', form)
  ElMessage.success('记录已保存')
  dialogVisible.value = false
  fetchData()
}

const confirmDelete = (row) => {
  curRow.value = row
  deleteRef.value.show()
}

const handleDelete = async ({ hide }) => {
  try {
    await request.delete(`/hospital/patients/${curRow.value.id}`)
    ElMessage.success('档案已删除')
    fetchData()
  } finally {
    hide()
  }
}

onMounted(fetchData)
</script>
