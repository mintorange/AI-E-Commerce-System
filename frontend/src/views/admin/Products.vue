<template>
  <div class="products-page">
    <el-card>
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索商品名称" style="width: 200px" @keyup.enter="handleSearch" />
        <el-select v-model="categoryId" placeholder="选择分类" clearable style="width: 150px">
          <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>
        <el-select v-model="isActive" placeholder="商品状态" clearable style="width: 120px">
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-button :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增商品</el-button>
      </div>
      <el-table :data="products" v-loading="loading" style="width: 100%; margin-top: 20px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="image" label="图片" width="80">
          <template #default="{ row }">
            <el-image :src="row.image" fit="cover" style="width: 50px; height: 50px" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="200" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="salesCount" label="销量" width="80" />
        <el-table-column prop="isFeatured" label="推荐" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isFeatured ? 'success' : 'info'">{{ row.isFeatured ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isActive" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isActive ? 'success' : 'danger'">{{ row.isActive ? '上架' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" :type="row.isFeatured ? 'warning' : 'success'" @click="handleToggleFeatured(row)">
              {{ row.isFeatured ? '取消推荐' : '首页推荐' }}
            </el-button>
            <el-button size="small" :type="row.isActive ? 'danger' : 'primary'" @click="handleToggleActive(row)">
              {{ row.isActive ? '下架' : '上架' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top: 20px; text-align: right"
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchProducts"
        @current-change="fetchProducts"
      />
    </el-card>
    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="首页推荐">
              <el-switch v-model="form.isFeatured" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品图片">
          <el-input v-model="form.image" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入商品描述" />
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
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { adminProductApi, adminCategoryApi } from '../../api'

const products = ref([])
const categories = ref([])
const loading = ref(false)
const keyword = ref('')
const categoryId = ref(null)
const isActive = ref(null)
const pagination = ref({ page: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editingId = ref(null)

const form = ref({
  name: '',
  categoryId: null,
  price: 0,
  originalPrice: null,
  stock: 0,
  image: '',
  description: '',
  isFeatured: false
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const data = await adminProductApi.getList({
      page: pagination.value.page,
      size: pagination.value.size,
      keyword: keyword.value,
      categoryId: categoryId.value,
      isActive: isActive.value
    })
    products.value = data?.list || []
    pagination.value.total = data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const data = await adminCategoryApi.getList()
    categories.value = data?.list || []
  } catch (e) {
    console.error(e)
  }
}

const handleSearch = () => {
  pagination.value.page = 1
  fetchProducts()
}

const handleAdd = () => {
  isEdit.value = false
  editingId.value = null
  form.value = {
    name: '',
    categoryId: null,
    price: 0,
    originalPrice: null,
    stock: 0,
    image: '',
    description: '',
    isFeatured: false
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editingId.value = row.id
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (isEdit.value) {
      await adminProductApi.update(editingId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await adminProductApi.add(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchProducts()
  } catch (e) {
    console.error(e)
  }
}

const handleToggleFeatured = async (row) => {
  try {
    await adminProductApi.updateFeatured(row.id, !row.isFeatured)
    ElMessage.success(row.isFeatured ? '已取消推荐' : '已设为推荐')
    fetchProducts()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleToggleActive = async (row) => {
  try {
    await adminProductApi.updateStatus(row.id, !row.isActive)
    ElMessage.success(row.isActive ? '已下架' : '已上架')
    fetchProducts()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示')
    await adminProductApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchProducts()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchProducts()
  fetchCategories()
})
</script>

<style scoped>
.products-page {
  padding: 20px;
}

.toolbar {
  display: flex;
  gap: 12px;
}
</style>
