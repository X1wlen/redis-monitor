<template>
  <div class="slow-logs">
    <el-card shadow="never" class="page-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="路径">
          <el-input v-model="query.path" placeholder="按路径搜索" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="query.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadLogs" :loading="loading">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="logs" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="path" label="路径" min-width="200" />
        <el-table-column prop="method" label="方法" width="90" />
        <el-table-column prop="duration" label="耗时(ms)" width="110">
          <template #default="{ row }">
            <el-tag type="danger">{{ row.duration }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="threshold" label="阈值(ms)" width="110" />
        <el-table-column prop="createTime" label="记录时间" min-width="180" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleAnalyze(row)">AI 分析</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="analyzeVisible" title="AI 优化建议" width="640px" destroy-on-close>
      <div v-loading="analyzeLoading" class="analyze-content">
        <el-alert
          v-if="analyzeError"
          type="error"
          :closable="false"
          show-icon
          class="analyze-alert"
        >
          <template #title>{{ analyzeError }}</template>
          <p v-if="isKeyMissing" class="analyze-hint">
            在 <code>backend/src/main/resources/</code> 下配置
            <code>application-local.yml</code>，设置
            <code>spring.alibaba.ai.api-key</code> 后重启后端。
          </p>
        </el-alert>
        <pre v-else-if="analyzeResult">{{ analyzeResult }}</pre>
        <el-empty v-else description="暂无分析结果" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { searchSlowLogs } from '@/api/monitor'
import { analyzeSlow } from '@/api/ai'

const loading = ref(false)
const logs = ref([])
const query = ref({ path: '', timeRange: [] })

const analyzeVisible = ref(false)
const analyzeLoading = ref(false)
const analyzeResult = ref('')
const analyzeError = ref('')
const isKeyMissing = ref(false)

const loadLogs = async () => {
  loading.value = true
  try {
    const params = { limit: 100 }
    if (query.value.path) params.path = query.value.path
    if (query.value.timeRange?.length === 2) {
      params.startTime = query.value.timeRange[0]
      params.endTime = query.value.timeRange[1]
    }
    const res = await searchSlowLogs(params)
    logs.value = res.data || []
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.value = { path: '', timeRange: [] }
  loadLogs()
}

const handleAnalyze = async (row) => {
  analyzeVisible.value = true
  analyzeResult.value = ''
  analyzeError.value = ''
  isKeyMissing.value = false
  analyzeLoading.value = true
  try {
    const res = await analyzeSlow(row.id)
    analyzeResult.value = res.data
  } catch (err) {
    const msg = err.message || 'AI 分析失败'
    analyzeError.value = msg
    isKeyMissing.value = /API Key|DEEPSEEK|SILICONFLOW|application-local/i.test(msg)
  } finally {
    analyzeLoading.value = false
  }
}

onMounted(loadLogs)
</script>

<style scoped>
.analyze-content {
  min-height: 120px;
}

.analyze-alert {
  margin-bottom: 0;
}

.analyze-hint {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.6;
  color: #606266;
}

.analyze-hint code {
  background: #f4f4f5;
  padding: 2px 4px;
  border-radius: 3px;
}

.analyze-content pre {
  white-space: pre-wrap;
  word-break: break-word;
  font-family: inherit;
  line-height: 1.6;
  color: #303133;
}
</style>
