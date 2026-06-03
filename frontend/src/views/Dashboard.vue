<template>
  <div class="dashboard">
    <el-row :gutter="16" class="page-card">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-value">{{ stats.totalRequests }}</div>
          <div class="stat-label">总请求数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-value">{{ stats.avgDuration }} ms</div>
          <div class="stat-label">慢接口平均耗时</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-value">{{ stats.slowCount }}</div>
          <div class="stat-label">慢接口总数（今日 {{ stats.todaySlowCount }}）</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="page-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>最近一小时 QPS 趋势</span>
          <el-button size="small" @click="loadData" :loading="loading">刷新</el-button>
        </div>
      </template>
      <div ref="chartRef" class="chart-box"></div>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span>最近慢接口</span>
      </template>
      <el-table :data="slowLogs" stripe v-loading="loading">
        <el-table-column prop="path" label="路径" min-width="180" />
        <el-table-column prop="method" label="方法" width="90" />
        <el-table-column prop="duration" label="耗时(ms)" width="110" />
        <el-table-column prop="threshold" label="阈值(ms)" width="110" />
        <el-table-column prop="createTime" label="时间" min-width="170" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getStats, getQpsTrend, getSlowLogs } from '@/api/monitor'

const loading = ref(false)
const stats = ref({
  totalRequests: 0,
  avgDuration: 0,
  slowCount: 0,
  todaySlowCount: 0
})
const slowLogs = ref([])
const chartRef = ref(null)
let chartInstance = null

const renderChart = (points) => {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }
  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: {
      type: 'category',
      data: points.map((p) => p.time),
      boundaryGap: false
    },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '请求数',
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.15 },
        data: points.map((p) => p.count),
        itemStyle: { color: '#409EFF' }
      }
    ]
  })
}

const loadData = async () => {
  loading.value = true
  try {
    const [statsRes, trendRes, logsRes] = await Promise.all([
      getStats(),
      getQpsTrend(60),
      getSlowLogs()
    ])
    stats.value = statsRes.data || stats.value
    renderChart(trendRes.data || [])
    slowLogs.value = logsRes.data || []
  } finally {
    loading.value = false
  }
}

const handleResize = () => chartInstance?.resize()

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped>
.chart-box {
  width: 100%;
  height: 360px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
