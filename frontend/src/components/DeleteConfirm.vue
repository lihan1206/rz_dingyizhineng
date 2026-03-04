<template>
  <el-dialog
    v-model="visible"
    title="安全确认"
    width="400px"
    class="delete-dialog"
    destroy-on-close
    center
    align-center
  >
    <div class="text-center py-4">
      <div class="inline-flex p-4 rounded-full bg-red-100 mb-4">
        <el-icon size="32" class="text-red-600"><Warning /></el-icon>
      </div>
      <h3 class="text-lg font-bold text-slate-800 mb-2">确认删除该记录？</h3>
      <p class="text-sm text-slate-500 px-4">
        此操作将永久删除该{{ type }}，且删除行为<strong>不可撤销</strong>。请确保您已充分核对相关业务数据。
      </p>
    </div>
    <template #footer>
      <div class="flex gap-3 px-4 pb-4">
        <el-button class="flex-1 !rounded-xl" @click="visible = false">取消</el-button>
        <el-button 
          type="danger" 
          class="flex-1 !rounded-xl !bg-red-600 hover:!bg-red-700 !border-none" 
          :loading="loading"
          @click="handleConfirm"
        >
          确认删除
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { Warning } from '@element-plus/icons-vue'

const props = defineProps({
  type: {
    type: String,
    default: '记录'
  }
})

const emit = defineEmits(['confirm'])
const visible = ref(false)
const loading = ref(false)

const show = () => {
  visible.value = true
}

const hide = () => {
  visible.value = false
  loading.value = false
}

const handleConfirm = () => {
  loading.value = true
  emit('confirm', { hide })
}

defineExpose({ show, hide })
</script>

<style>
.delete-dialog {
  border-radius: 24px !important;
  overflow: hidden;
}
.delete-dialog .el-dialog__header {
  margin-right: 0;
  padding-top: 24px;
}
.delete-dialog .el-dialog__title {
  font-weight: 800;
  color: #1e293b;
}
</style>
