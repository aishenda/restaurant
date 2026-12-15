<template>
  <div class="pagination" v-if="totalPages > 1">
    <button :disabled="page <= 1" @click="go(page - 1)">上一页</button>
    <template v-for="p in displayPages" :key="p">
      <button v-if="p === '...'" disabled>...</button>
      <button v-else :class="{ active: p === page }" @click="go(p)">{{ p }}</button>
    </template>
    <button :disabled="page >= totalPages" @click="go(page + 1)">下一页</button>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  page: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  total: { type: Number, default: 0 }
})

const emit = defineEmits(['change'])

const totalPages = computed(() => Math.ceil(props.total / props.pageSize))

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
</script>
