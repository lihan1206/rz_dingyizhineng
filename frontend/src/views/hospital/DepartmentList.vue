<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <div>
        <h3 class="text-xl font-bold text-slate-800">科室列表</h3>
        <p class="text-sm text-slate-500">管理全院各医疗及行政科室基础信息</p>
      </div>
      <el-button type="primary" class="!rounded-xl" @click="handleAdd">
        <el-icon class="mr-1"><Plus /></el-icon>添加科室
      </el-button>
    </div>

    <div class="bg-white rounded-[24px] border border-slate-100 shadow-sm overflow-hidden">
      <el-table :data="tableData" v-loading="loading" class="custom-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="科室名称" />
        <el-table-column prop="leader" label="负责人" />
        <el-table-column prop="location" label="位置" />
        <el-table-column label="操作" width="180" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="confirmDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑科室' : '添加科室'" width="500px" class="!rounded-[24px]">
      <el-form :model="form" label-width="80px" class="px-4">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="请输入科室名称" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.leader" placeholder="请输入负责人姓名" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" placeholder="请输入地理位置" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex gap-3 px-4 pb-4">
          <el-button class="flex-1 !rounded-xl" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" class="flex-1 !rounded-xl" @click="submitForm">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <DeleteConfirm ref="deleteRef" type="科室" @confirm="handleDelete" />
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
const form = reactive({ id: null, name: '', leader: '', location: '' })

const fetchData = async () => {
  loading.value = true
  try {
    tableData.value = await request.get('/hospital/departments')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  Object.assign(form, { id: null, name: '', leader: '', location: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const submitForm = async () => {
  await request.post('/hospital/departments', form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  fetchData()
}

const confirmDelete = (row) => {
  curRow.value = row
  deleteRef.value.show()
}

const handleDelete = async ({ hide }) => {
  try {
    await request.delete(`/hospital/departments/${curRow.value.id}`)
    ElMessage.success('删除成功')
    fetchData()
  } finally {
    hide()
  }
}

onMounted(fetchData)
</script>
