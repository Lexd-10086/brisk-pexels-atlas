<template>
  <div class="stat-card">
    <div class="accent" :style="{ background: color }"></div>
    <div class="body">
      <p class="label">{{ label }}</p>
      <p class="value">{{ formattedValue }}</p>
    </div>
    <el-icon class="icon" :style="{ color }">
      <component :is="icon" />
    </el-icon>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: String,
  value: { type: Number, default: 0 },
  icon: String,
  color: { type: String, default: '#111111' }
})

const formattedValue = computed(() =>
  props.value >= 10000
    ? (props.value / 10000).toFixed(1) + 'w'
    : props.value.toLocaleString()
)
</script>

<style scoped>
.stat-card {
  background: #ffffff;
  border-radius: 10px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  position: relative;
  overflow: hidden;
}

.accent {
  width: 4px;
  height: 48px;
  border-radius: 2px;
  flex-shrink: 0;
}

.body {
  flex: 1;
}

.label {
  font-size: 13px;
  color: #767676;
  margin-bottom: 6px;
}

.value {
  font-size: 28px;
  font-weight: 700;
  color: #111111;
  line-height: 1;
}

.icon {
  font-size: 32px;
  opacity: 0.12;
}
</style>
