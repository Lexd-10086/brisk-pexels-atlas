<template>
  <div class="image-card" @click="goToDetail">
    <div
      class="image-wrapper"
      :style="{ backgroundColor: image.avgColor || '#e0e0e0', paddingBottom: aspectRatio + '%' }"
    >
      <img
        :src="image.urlSmall || image.urlMedium"
        :alt="image.title || image.photographer"
        loading="lazy"
        @load="onLoad"
        :class="{ loaded: isLoaded }"
      />
      <div class="overlay" :class="{ visible: isLoaded }">
        <div class="photographer">
          <el-icon><User /></el-icon>
          <span>{{ image.photographer }}</span>
        </div>
        <button class="download-btn" @click.stop="handleDownload" :disabled="downloading">
          <el-icon v-if="!downloading"><Download /></el-icon>
          <el-icon v-else class="spinning"><Loading /></el-icon>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { triggerDownload } from '../utils/download'

const props = defineProps({
  image: { type: Object, required: true }
})

const router = useRouter()
const isLoaded = ref(false)
const downloading = ref(false)

const aspectRatio = computed(() => {
  if (props.image.width && props.image.height) {
    return (props.image.height / props.image.width * 100).toFixed(2)
  }
  return 75
})

function onLoad() {
  isLoaded.value = true
}

function goToDetail() {
  router.push(`/photo/${props.image.id}`)
}

async function handleDownload() {
  downloading.value = true
  await triggerDownload(props.image.id, 'large')
  downloading.value = false
}
</script>

<style scoped>
.image-card {
  cursor: pointer;
  /* 列间距由 Waterfall 的 gap 负责，这里不再留外边距 */
  border-radius: 8px;
  overflow: hidden;
}

.image-wrapper {
  position: relative;
  width: 100%;
  overflow: hidden;
  border-radius: 8px;
}

img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0;
  transition: opacity 0.3s ease;
}

img.loaded {
  opacity: 1;
}

.overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.5) 0%, transparent 50%);
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: 12px;
  opacity: 0;
  transition: opacity 0.25s ease;
}

.overlay.visible:hover {
  opacity: 1;
}

.image-card:hover .overlay.visible {
  opacity: 1;
}

.photographer {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #ffffff;
  font-size: 13px;
  font-weight: 500;
  text-shadow: 0 1px 3px rgba(0,0,0,0.5);
}

.download-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: none;
  background: rgba(255,255,255,0.9);
  color: #111111;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s, transform 0.2s;
}

.download-btn:hover {
  background: #ffffff;
  transform: scale(1.08);
}

.spinning {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
