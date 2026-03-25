<template>
  <div class="reservation-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isAdmin ? '预约管理' : '我的预约' }}</span>
          <el-button 
            v-if="isAdmin" 
            type="primary" 
            @click="handleAdd"
          >
            新增预约
          </el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="台球桌">
          <el-select 
            v-model="searchForm.tableId" 
            placeholder="请选择台球桌" 
            clearable
            @change="handleSearch"
          >
            <el-option
              v-for="table in tables"
              :key="table.id"
              :label="`${table.tableNo}号桌`"
              :value="table.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="searchForm.date"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 预约列表 -->
      <el-table :data="filteredReservations" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userName" label="用户" width="120">
          <template #default="{ row }">
            {{ row.userName || getUserName(row.userId) }}
          </template>
        </el-table-column>
        <el-table-column prop="tableNo" label="台球桌" width="120">
          <template #default="{ row }">
            {{ row.tableNo || getTableNo(row.tableId) }}号桌
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <!-- 普通用户只能操作自己的预约 -->
            <el-button 
              @click="handleEdit(row)" 
              type="primary" 
              size="small"
              :disabled="!canOperate(row)"
            >
              编辑
            </el-button>
            <el-button 
              @click="handleDelete(row)" 
              type="danger" 
              size="small"
              :disabled="!canOperate(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 预约表单对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="500px"
      @close="handleDialogClose"
    >
      <el-form 
        ref="formRef" 
        :model="formData" 
        :rules="formRules" 
        label-width="100px"
      >
        <el-form-item label="用户" prop="userId" v-if="isAdmin">
          <el-select 
            v-model="formData.userId" 
            placeholder="请选择用户"
            filterable
          >
            <el-option
              v-for="user in users"
              :key="user.id"
              :label="user.name"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="台球桌" prop="tableId">
          <el-select v-model="formData.tableId" placeholder="请选择台球桌">
            <el-option
              v-for="table in tables"
              :key="table.id"
              :label="`${table.tableNo}号桌`"
              :value="table.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="formData.startTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="formData.endTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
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
import request from '@/utils/request'

// 当前用户信息
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))
const isAdmin = computed(() => ['boss', 'admin'].includes(user.value.role))

// 列表数据
const reservations = ref([])
const users = ref([])
const tables = ref([])

// 搜索表单
const searchForm = ref({
  tableId: null,
  date: ''
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增预约')
const formRef = ref(null)

// 表单数据
const formData = ref({
  id: null,
  userId: user.value.id,
  tableId: null,
  startTime: '',
  endTime: ''
})

// 表单验证规则
const formRules = {
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  tableId: [{ required: true, message: '请选择台球桌', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

// 计算属性：过滤后的预约列表
const filteredReservations = computed(() => {
  return reservations.value
})

// 判断当前用户是否可以操作该预约
const canOperate = (row) => {
  if (isAdmin.value) {
    return true
  }
  return row.userId === user.value.id
}

// 获取用户名
const getUserName = (userId) => {
  const found = users.value.find(u => u.id === userId)
  return found ? found.name : userId
}

// 获取桌号
const getTableNo = (tableId) => {
  const found = tables.value.find(t => t.id === tableId)
  return found ? found.tableNo : tableId
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    pending: 'warning',
    confirmed: 'success',
    cancelled: 'info',
    completed: ''
  }
  return typeMap[status] || ''
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    pending: '待确认',
    confirmed: '已确认',
    cancelled: '已取消',
    completed: '已完成'
  }
  return textMap[status] || status
}

// 加载数据
const loadReservations = async () => {
  try {
    const res = await request.get('/reservation/list')
    reservations.value = res.data || []
  } catch (error) {
    console.error('加载预约列表失败', error)
  }
}

const loadUsers = async () => {
  try {
    const res = await request.get('/user/list')
    users.value = res.data || []
  } catch (error) {
    console.error('加载用户列表失败', error)
  }
}

const loadTables = async () => {
  try {
    const res = await request.get('/table/list')
    tables.value = res.data || []
  } catch (error) {
    console.error('加载台球桌列表失败', error)
  }
}

// 搜索
const handleSearch = () => {
  loadReservations()
}

// 重置
const handleReset = () => {
  searchForm.value = {
    tableId: null,
    date: ''
  }
  loadReservations()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增预约'
  formData.value = {
    id: null,
    userId: isAdmin.value ? null : user.value.id,
    tableId: null,
    startTime: '',
    endTime: ''
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑预约'
  formData.value = {
    id: row.id,
    userId: row.userId,
    tableId: row.tableId,
    startTime: row.startTime,
    endTime: row.endTime
  }
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await request.delete(`/reservation/${row.id}`)
    ElMessage.success('删除成功')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除预约失败', error)
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (isAdmin.value) {
      // 管理员创建预约时设置用户ID
      if (!formData.value.userId) {
        ElMessage.error('请选择用户')
        return
      }
    } else {
      // 普通用户只能给自己预约
      formData.value.userId = user.value.id
    }
    
    if (formData.value.id) {
      // 更新
      await request.put(`/reservation/${formData.value.id}`, formData.value)
      ElMessage.success('更新成功')
    } else {
      // 创建
      await request.post('/reservation', formData.value)
      ElMessage.success('预约成功')
    }
    
    dialogVisible.value = false
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交表单失败', error)
    }
  }
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 初始化
onMounted(() => {
  loadReservations()
  if (isAdmin.value) {
    loadUsers()
    loadTables()
  } else {
    loadTables()
  }
})
</script>

<style scoped>
.reservation-manage {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
