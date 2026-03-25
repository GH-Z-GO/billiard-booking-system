<template>
  <div class="stats-manage">
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-title">会员总数</p>
            <p class="stat-value">{{ stats.userCount || 0 }}</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
            <el-icon><Grid /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-title">台球桌总数</p>
            <p class="stat-value">{{ stats.tableCount || 0 }}</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-title">可用台球桌</p>
            <p class="stat-value">{{ stats.availableTableCount || 0 }}</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-title">今日预约</p>
            <p class="stat-value">{{ stats.todayReservationCount || 0 }}</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="stat-cards">
      <el-col :span="12">
        <el-card class="stat-card full">
          <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-title">今日营收</p>
            <p class="stat-value large">¥{{ stats.todayRevenue || 0 }}</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="stat-card full">
          <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <el-icon><Coin /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-title">本月营收</p>
            <p class="stat-value large">¥{{ stats.monthRevenue || 0 }}</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>📊 近7天预约趋势</span>
          </template>
          <div ref="reservationChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>💰 近7天营收趋势</span>
          </template>
          <div ref="revenueChartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>🍩 消费类型分布</span>
          </template>
          <div ref="consumptionChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>📈 预约状态分布</span>
          </template>
          <div ref="statusChartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getStatsOverview } from '../api/stats'
import { User, Grid, Calendar, Clock, Money, Coin } from '@element-plus/icons-vue'

const stats = ref({})
const reservationChartRef = ref(null)
const revenueChartRef = ref(null)
const consumptionChartRef = ref(null)
const statusChartRef = ref(null)
let reservationChart = null
let revenueChart = null
let consumptionChart = null
let statusChart = null

const fetchStats = async () => {
  try {
    const res = await getStatsOverview()
    stats.value = res.data
    
    nextTick(() => {
      initCharts()
    })
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const initCharts = () => {
  // 预约趋势图
  if (reservationChartRef.value) {
    reservationChart = echarts.init(reservationChartRef.value)
    const data = stats.value.reservationTrend || {}
    const dates = Object.keys(data)
    const values = Object.values(data)
    
    reservationChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: dates, axisLabel: { rotate: 45 } },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{
        name: '预约数',
        type: 'bar',
        data: values,
        itemStyle: { color: '#409EFF' },
        barWidth: '50%'
      }],
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true }
    })
  }

  // 营收趋势图
  if (revenueChartRef.value) {
    revenueChart = echarts.init(revenueChartRef.value)
    const data = stats.value.revenueTrend || {}
    const dates = Object.keys(data)
    const values = Object.values(data).map(v => Number(v) || 0)
    
    revenueChart.setOption({
      tooltip: { trigger: 'axis', formatter: '{b}: ¥{c}' },
      xAxis: { type: 'category', data: dates, axisLabel: { rotate: 45 } },
      yAxis: { type: 'value' },
      series: [{
        name: '营收',
        type: 'line',
        data: values,
        smooth: true,
        itemStyle: { color: '#67C23A' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
          { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
        ]) }
      }],
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true }
    })
  }

  // 消费分布图
  if (consumptionChartRef.value) {
    consumptionChart = echarts.init(consumptionChartRef.value)
    const data = stats.value.consumptionByType || {}
    const typeMap = { table: '台球桌费', coach: '教练费', drink: '饮品', snack: '零食', other: '其他' }
    const chartData = Object.entries(data).map(([key, value]) => ({
      name: typeMap[key] || key,
      value: value
    })).filter(item => item.value > 0)
    
    consumptionChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: chartData.length > 0 ? chartData : [{ name: '暂无数据', value: 1 }],
        emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
      }],
      legend: { bottom: 0 }
    })
  }

  // 预约状态分布图
  if (statusChartRef.value) {
    statusChart = echarts.init(statusChartRef.value)
    const data = stats.value.reservationStatusDistribution || {}
    const statusMap = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
    const chartData = Object.entries(data).map(([key, value]) => ({
      name: statusMap[key] || key,
      value: value
    }))
    
    statusChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: chartData.length > 0 ? chartData : [{ name: '暂无数据', value: 1 }],
        emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
      }],
      legend: { bottom: 0 },
      color: ['#E6A23C', '#409EFF', '#67C23A', '#909399']
    })
  }
}

onMounted(() => {
  fetchStats()
  
  window.addEventListener('resize', () => {
    reservationChart?.resize()
    revenueChart?.resize()
    consumptionChart?.resize()
    statusChart?.resize()
  })
})
</script>

<style scoped>
.stats-manage { padding: 0; }

.stat-cards { margin-bottom: 20px; }

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-card.full {
  margin-bottom: 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
  margin-right: 20px;
}

.stat-info {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-value.large {
  font-size: 36px;
  color: #67C23A;
}

.charts { margin-bottom: 20px; }

.chart-card {
  height: 350px;
}

.chart {
  width: 100%;
  height: 280px;
}
</style>
