<template>
  <div class="reservation-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
          <el-button type="primary" @click="handleAdd">创建预约</el-button>
        </div>
      </template>
      
      <!-- 搜索 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="用户">
          <el-select v-model="searchForm.userId" placeholder="选择用户" clearable filterable>
            <el-option v-for="u in userList" :key="u.id" :label="u.nickname || u.username" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="台球桌">
          <el-select v-model="searchForm.tableId" placeholder="选择台球桌" clearable filterable>
            <el-option v-for="t in tableList" :key="t.id" :label="t.tableNo + ' - ' + t.type" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable>
            <el-option label="待确认" :value="0" />
            <el-option label="已确认" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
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
        <el-table-column prop="tableNo" label="台球桌" width="100" />
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">{{ formatDate(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">{{ formatDate(row.endTime) }}</template>
        </el-table-column>
        <el-table-column prop="totalFee" label="费用" width="100">
          <template #default="{ row }">
            <span style="color: #E6A23C; font-weight: bold;">¥{{ row.totalFee }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="success" size="small" v-if="row.status === 0" @click="changeStatus(row, 1)">确认</el-button>
            <el-button type="warning" size="small" v-if="row.status === 1" @click="changeStatus(row, 2)">完成</el-button>
            <el-button type="info" size="small" v-if="row.status !== 2 && row.status !== 3" @click="changeStatus(row, 3)">取消</el-button>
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
        @size-change="fetchData" @current-change="fetchData"
      />
    </el-card>
    
    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑预约' : '创建预约'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="用户" prop="userId">
          <el-select v-model="form.userId" placeholder="选择用户" filterable>
            <el-option v-for="u in userList" :key="u.id" :label="u.nickname || u.username" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="台球桌" prop="tableId">
          <el-select v-model="form.tableId" placeholder="选择台球桌" filterable @change="onTableChange">
            <el-option v-for="t in tableList.filter(t => t.status === 1)" :key="t.id" :label="t.tableNo + ' - ' + t.type + ' ¥' + t.hourlyRate + '/h'" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="选择状态">
            <el-option label="待确认" :value="0" />
            <el-option label="已确认" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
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
import { getReservationList, addReservation, updateReservation, deleteReservation } from '../api/reservation'
import { getUserAll } from '../api/user'
import { getTableAll } from '../api/table'

const tableData = ref([])
const userList = ref([])
const tableList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const searchForm = reactive({ userId: null, tableId: null, status: null })
const form = reactive({ id: null, userId: null, tableId: null, startTime: '', endTime: '', status: 0 })

const rules = {
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  tableId: [{ required: true, message: '请选择台球桌', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const fetchData = async () => {
  try {
    const params = { pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm }
    const res = await getReservationList(params)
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
const handleReset = () => { searchForm.userId = null; searchForm.tableId = null; searchForm.status = null; handleSearch() }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, userId: null, tableId: null, startTime: '', endTime: '', status: 0 })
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
        if (isEdit.value) { await updateReservation(form); ElMessage.success('更新成功') }
        else { await addReservation(form); ElMessage.success('创建成功') }
        dialogVisible.value = false
        fetchData()
      } catch (error) { console.error('操作失败:', error) }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该预约吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await deleteReservation(row.id); ElMessage.success('删除成功'); fetchData() }
      catch (error) { console.error('删除失败:', error) }
    }).catch(() => {})
}

const changeStatus = async (row, status) => {
  try {
    await updateReservation({ ...row, status })
    ElMessage.success('状态更新成功')
    fetchData()
  } catch (error) { console.error('更新失败:', error) }
}

const onTableChange = () => {}

const getStatusName = (s) => ({ 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' })[s] || s
const getStatusType = (s) => ({ 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' })[s] || ''
const formatDate = (d) => d ? new Date(d).toLocaleString('zh-CN') : ''

onMounted(() => { fetchData(); fetchUsers(); fetchTables() })
</script>

<style scoped>
.reservation-manage { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
</style>
