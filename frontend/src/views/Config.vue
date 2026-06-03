<template>
  <div class="config-page">
    <el-card shadow="never" class="config-card">
      <template #header>
        <span>慢接口阈值配置</span>
      </template>

      <el-descriptions :column="1" border v-loading="loading">
        <el-descriptions-item label="当前阈值">
          <el-tag type="warning" size="large">{{ currentThreshold }} ms</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="说明">
          接口耗时超过该值将记录为慢接口并触发告警
        </el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <el-form label-width="120px" style="max-width: 480px">
        <el-form-item label="新阈值(ms)">
          <el-input-number v-model="newThreshold" :min="1" :max="300000" :step="100" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleUpdate" :loading="saving">保存配置</el-button>
          <el-button @click="handleReset">恢复默认 (1000ms)</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="tips-card">
      <template #header>测试说明</template>
      <ul>
        <li>访问 <code>GET /test/slow</code> 可模拟 1.5s 慢接口</li>
        <li>访问 <code>GET /test/fast</code> 可产生正常流量用于 QPS 统计</li>
        <li>文档地址：<code>http://localhost:8080/doc.html</code></li>
      </ul>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getThreshold, updateThreshold } from '@/api/monitor'

const loading = ref(false)
const saving = ref(false)
const currentThreshold = ref(1000)
const newThreshold = ref(1000)

const loadThreshold = async () => {
  loading.value = true
  try {
    const res = await getThreshold()
    currentThreshold.value = res.data.currentThreshold
    newThreshold.value = res.data.currentThreshold
  } finally {
    loading.value = false
  }
}

const handleUpdate = async () => {
  saving.value = true
  try {
    await updateThreshold(newThreshold.value)
    ElMessage.success('阈值已更新')
    await loadThreshold()
  } finally {
    saving.value = false
  }
}

const handleReset = async () => {
  newThreshold.value = 1000
  await handleUpdate()
}

onMounted(loadThreshold)
</script>

<style scoped>
.config-card {
  max-width: 640px;
  margin-bottom: 16px;
}

.tips-card ul {
  padding-left: 20px;
  color: #606266;
  line-height: 2;
}

.tips-card code {
  background: #f4f4f5;
  padding: 2px 6px;
  border-radius: 4px;
}
</style>
