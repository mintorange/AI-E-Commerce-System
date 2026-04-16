<template>
  <div class="categories-page">
    <el-card>
      <div class="toolbar">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增分类</el-button>
      </div>
      <el-table :data="categories" v-loading="loading" row-key="id" :tree-props="{ children: 'children' }" style="width: 100%; margin-top: 20px">
        <el-table-column prop="name" label="分类名称" width="200" />
        <el-table-column prop="level" label="层级" width="80">
          <template #default="{ row }">
            <el-tag>{{ row.level === 1 ? '一级' : '二级' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="primary" @click="handleAddChild(row)" v-if="row.level === 1">添加子分类</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="父分类" v-if="form.parentId">
          <el-input :value="parentName" disabled />
        </el-form-item>
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="层级" prop="level">
          <el-radio-group v-model="form.level" :disabled="!!form.parentId">
            <el-radio :value="1">一级分类</el-radio>
            <el-radio :value="2">二级分类</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="父分类" prop="parentId" v-if="form.level === 2">
          <el-select v-model="form.parentId" placeholder="请选择父分类" style="width: 100%">
            <el-option v-for="cat in parentCategories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { adminCategoryApi } from '../../api'

const categories = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editingId = ref(null)
const parentName = ref('')

const form = ref({
  name: '',
  level: 1,
  parentId: null,
  sortOrder: 0
})

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const parentCategories = computed(() => categories.value.filter(c => c.level === 1))

const fetchCategories = async () => {
  loading.value = true
  try {
    const data = await adminCategoryApi.getList()
    categories.value = data?.list || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  editingId.value = null
  parentName.value = ''
  form.value = { name: '', level: 1, parentId: null, sortOrder: 0 }
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  isEdit.value = false
  editingId.value = null
  parentName.value = row.name
  form.value = { name: '', level: 2, parentId: row.id, sortOrder: 0 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editingId.value = row.id
  parentName.value = row.parentId ? (categories.value.find(c => c.id === row.parentId)?.name || '') : ''
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (isEdit.value) {
      await adminCategoryApi.update(editingId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await adminCategoryApi.add(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchCategories()
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？', '提示')
    await adminCategoryApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchCategories()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.categories-page {
  padding: 20px;
}

.toolbar {
  display: flex;
  gap: 12px;
}
</style>
