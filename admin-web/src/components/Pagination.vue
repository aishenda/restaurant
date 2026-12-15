<template>
  <div class="pagination-bar">
    <div class="pagination-left">
      <span class="pagination-label">共 {{ total }} 条</span>
    </div>
    <div class="pagination-center">
      <button class="page-btn" :disabled="page <= 1" @click="go(page - 1)">上一页</button>
      <template v-for="p in displayPages" :key="p">
        <button v-if="p === '...'" class="page-btn ellipsis" disabled>...</button>
        <button v-else class="page-btn" :class="{ active: p === page }" @click="go(p)">{{ p }}</button>
      </template>
      <button class="page-btn" :disabled="page >= totalPages" @click="go(page + 1)">下一页</button>
    </div>
    <div class="pagination-right">
      <select v-model="currentSize" @change="onSizeChange" class="page-size-select">
        <option v-for="s in sizeOptions" :key="s" :value="s">{{ s }}条/页</option>
      </select>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  page: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  total: { type: Number, default: 0 }
})

const emit = defineEmits(['change', 'sizeChange'])

const sizeOptions = [10, 20, 50, 100]
const currentSize = ref(props.pageSize)

watch(() => props.pageSize, v => currentSize.value = v)

const totalPages = computed(() => Math.ceil(props.total / currentSize.value))

const displayPages = computed(() => {
  const pages = []
  const p = props.page
  const tp = totalPages.value
  if (tp <= 7) {
    for (let i = 1; i <= tp; i++) pages.push(i)
  } else {
    pages.push(1)
    if (p > 3) pages.push('...')
    for (let i = Math.max(2, p - 1); i <= Math.min(tp - 1, p + 1); i++) pages.push(i)
    if (p < tp - 2) pages.push('...')
    pages.push(tp)
  }
  return pages
})

function go(p) {
  if (p >= 1 && p <= totalPages.value && p !== props.page) {
    emit('change', p)
  }
}

function onSizeChange() {
  emit('sizeChange', currentSize.value)
}
</script>

<style scoped>
.pagination-bar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  margin-top: var(--space-lg);
  padding-top: 20px;
  border-top: 1px solid var(--border);
}

.pagination-left {
  order: 3;
}

.pagination-label {
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.pagination-center {
  order: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination-right {
  order: 2;
}

.page-btn {
  height: 36px;
  min-width: 36px;
  padding: 0 14px;
  border: 1.5px solid var(--border);
  border-radius: 10px;
  background: var(--bg-white);
  cursor: pointer;
  font-size: var(--font-sm);
  transition: all 0.15s;
  white-space: nowrap;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.page-btn:hover:not(:disabled) {
  border-color: var(--primary);
  color: var(--primary);
}

.page-btn.active {
  background: var(--primary);
  color: #fff;
  border-color: var(--primary);
  font-weight: 600;
}

.page-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.page-btn.ellipsis {
  border: none;
  background: transparent;
  cursor: default;
}

.page-size-select {
  height: 36px;
  border: 1.5px solid var(--border);
  border-radius: 10px;
  padding: 0 12px;
  font-size: var(--font-sm);
  outline: none;
  background: var(--bg-white);
  color: var(--text-secondary);
  cursor: pointer;
}
</style>
