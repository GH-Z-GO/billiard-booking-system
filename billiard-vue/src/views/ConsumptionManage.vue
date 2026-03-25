<template>
  <div class="consumption-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>消费记录</span>
          <el-button type="primary" @click="handleAdd">添加消费</el-button>
        </div>
      </template>
      
      <!-- 搜索 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="用户">
          <el-select v-model="searchForm.userId" placeholder="选择用户" clearable filterable>
            <el-option v-for="u in userList" :key="u.id" :label="u.nickname || u.username" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="消费类型">
          <el-select v-model="searchForm.type" placeholder="选择类型" clearable>
            <el-option label="台球桌费" value="table" />
            <el-option label="教练费" value="coach" />
            <el-option label="饮品" value="drink" />
            <el-option label="零食" value="snack" />
            <el-option label="其他" value="other" />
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
        <el-table-column prop="userName" label="用户" width="120" />
        <el-table-column prop="tableNo" label="台球桌" width="100">
          <template #default="{ row }">{{ row.tableNo || '-' }}</template>
        </el-table-column>
        <el-table-column prop="type" label="消费类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ getTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            <span style="color: #E6A23C; font-weight: bold;">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="createTime" label="消费时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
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
        @size-change="fetchData" @current-change="fetchData"
      />
    </el-card>
    
    <!-- 添加弹窗 -->
    <el-dialog v-model="dialogVisible" title="添加消费" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="用户" prop="userId">
          <el-select v-model="form.userId" placeholder="选择用户" filterable>
            <el-option v-for="u in userList" :key="u.id" :label="u.nickname || u.username" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="台球桌">
          <el-select v-model="form.tableId" placeholder="选择台球桌(可选)" clearable filterable>
            <el-option v-for="t in tableList" :key="t.id" :label="t.tableNo + ' - ' + t.type" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="消费类型" prop="type">
          <el-select v-model="form.type" placeholder="选择类型">
            <el-option label="台球桌费" value="table" />
            <el-option label="教练费" value="coach" />
            <el-option label="饮品" value="drink" />
            <el-option label="零食" value="snack" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" />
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
import { getConsumptionList, addConsumption, deleteConsumption } from '../api/consumption'
import { getUserAll } from '../api/user'
import { getTableAll } from '../api/table'

const tableData = ref([])
const userList = ref([])
const tableList = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const searchForm = reactive({ userId: null, type: '' })
const form = reactive({ userId: null, tableId: null, type: 'table', amount: 0, description: '' })

const rules = {
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  type: [{ required: true, message: '请选择消费类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

const fetchData = async () => {
  try {
    const params = { pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm }
    const res = await getConsumptionList(params)
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) { console.error('获取数据失败:', error) }
}

const fetchUsers = async () => {
  try { const res = await getUserAll(); userList.value = res.data || [] } catch (e) { console.error(e) }
}

const fetchTables = async () => {
  try { const res = await getTableAll(); tableList.value = res.data || [] } catch (e) { console.error(e) }
}

const handleSearch = () => { pagination.pageNum = 1; fetchData() }
const handleReset = () => { searchForm.userId = null; searchForm.type = ''; handleSearch() }

const handleAdd = () => {
  Object.assign(form, { userId: null, tableId: null, type: 'table', amount: 0, description: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await addConsumption(form)
        ElMessage.success('添加成功')
        dialogVisible.value = false
        fetchData()
      } catch (error) { console.error('操作失败:', error) }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该消费记录吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await deleteConsumption(row.id); ElMessage.success('删除成功'); fetchData() }
      catch (error) { console.error('删除失败:', error) }
    }).catch(() => {})
}

const getTypeName = (t) => ({ table: '台球桌费', coach: '教练费', drink: '饮品', snack: '零食', other: '其他' })[t] || t
const getTypeTag = (t) => ({ table: '', coach: 'warning', drink: 'success', snack: 'info', other: 'danger' })[t] || ''
const formatDate = (d) => d ? new Date(d).toLocaleString('zh-CN') : ''

onMounted(() => { fetchData(); fetchUsers(); fetchTables() })
</script>

<style scoped>
.consumption-manage { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
</style>
