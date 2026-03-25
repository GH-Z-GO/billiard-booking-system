<template>
  <div class="table-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>台球桌管理</span>
          <el-button type="primary" @click="handleAdd">添加台球桌</el-button>
        </div>
      </template>
      
      <!-- 搜索 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索桌号" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="选择类型" clearable>
            <el-option label="中式台球" value="中式台球" />
            <el-option label="美式台球" value="美式台球" />
            <el-option label="斯诺克" value="斯诺克" />
            <el-option label="花式台球" value="花式台球" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable>
            <el-option label="空闲" :value="1" />
            <el-option label="使用中" :value="2" />
            <el-option label="维护中" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table :data="tableData" stripe border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="tableNo" label="桌号" width="100" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hourlyRate" label="时租(元/小时)" width="120">
          <template #default="{ row }">
            <span style="color: #E6A23C; font-weight: bold;">¥{{ row.hourlyRate }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end;"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </el-card>
    
    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑台球桌' : '添加台球桌'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="桌号" prop="tableNo">
          <el-input v-model="form.tableNo" placeholder="如: A01" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="选择类型">
            <el-option label="中式台球" value="中式台球" />
            <el-option label="美式台球" value="美式台球" />
            <el-option label="斯诺克" value="斯诺克" />
            <el-option label="花式台球" value="花式台球" />
          </el-select>
        </el-form-item>
        <el-form-item label="时租(元/小时)" prop="hourlyRate">
          <el-input-number v-model="form.hourlyRate" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">维护中</el-radio>
            <el-radio :label="1">空闲</el-radio>
            <el-radio :label="2">使用中</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTableList, addTable, updateTable, deleteTable } from '../api/table'

const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const searchForm = reactive({ keyword: '', type: '', status: null })
const form = reactive({ id: null, tableNo: '', type: '中式台球', hourlyRate: 30, status: 1, description: '' })

const rules = {
  tableNo: [{ required: true, message: '请输入桌号', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  hourlyRate: [{ required: true, message: '请输入时租价格', trigger: 'blur' }]
}

const fetchData = async () => {
  try {
    const params = { pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm }
    const res = await getTableList(params)
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) { console.error('获取数据失败:', error) }
}

const handleSearch = () => { pagination.pageNum = 1; fetchData() }
const handleReset = () => { searchForm.keyword = ''; searchForm.type = ''; searchForm.status = null; handleSearch() }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, tableNo: '', type: '中式台球', hourlyRate: 30, status: 1, description: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) { await updateTable(form); ElMessage.success('更新成功') }
        else { await addTable(form); ElMessage.success('添加成功') }
        dialogVisible.value = false
        fetchData()
      } catch (error) { console.error('操作失败:', error) }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该台球桌吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await deleteTable(row.id); ElMessage.success('删除成功'); fetchData() }
      catch (error) { console.error('删除失败:', error) }
    }).catch(() => {})
}

const getStatusName = (status) => ({ 0: '维护中', 1: '空闲', 2: '使用中' })[status] || status
const getStatusType = (status) => ({ 0: 'info', 1: 'success', 2: 'warning' })[status] || ''
const formatDate = (dateStr) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

onMounted(() => { fetchData() })
</script>

<style scoped>
.table-manage { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
</style>
