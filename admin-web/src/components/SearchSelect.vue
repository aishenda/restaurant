<template>
  <div class="ss" ref="el">
    <input
      class="ss-input"
      type="text"
      :placeholder="placeholder"
      v-model="kw"
      :readonly="!searchable"
      @focus="open"
      @input="open"
    />
    <div class="ss-list" v-show="visible">
      <div
        class="ss-item"
        :class="{ on: o.value === modelValue }"
        v-for="o in filtered"
        :key="o.value"
        @mousedown.prevent="pick(o)"
      >{{ o.label }}</div>
      <div v-if="!filtered.length" class="ss-empty">无匹配</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'

const props = defineProps({
  modelValue: { type: [String, Number], default: '' },
  options: { type: Array, default: () => [] },
  placeholder: { type: String, default: '请选择' },
  searchable: { type: Boolean, default: true }
})

const emit = defineEmits(['update:modelValue'])
const el = ref(null)
const visible = ref(false)
const kw = ref('')

const filtered = computed(() => {
  if (!kw.value) return props.options
  return props.options.filter(o => (o.label || '').toLowerCase().includes(kw.value.toLowerCase()))
})

function open() {
  visible.value = true
  kw.value = ''
}

function pick(o) {
  emit('update:modelValue', o.value)
  kw.value = o.label
  visible.value = false
}

function close(e) {
  // Use setTimeout to not block other click handlers
  setTimeout(() => {
    if (el.value && !el.value.contains(e.target)) {
      visible.value = false
      const m = props.options.find(o => o.value === props.modelValue)
      kw.value = m ? m.label : ''
    }
  }, 0)
}

onMounted(() => {
  const m = props.options.find(o => o.value === props.modelValue)
  if (m) kw.value = m.label
  document.addEventListener('mousedown', close)
})

onBeforeUnmount(() => {
  document.removeEventListener('mousedown', close)
})
</script>

<style scoped>
.ss {
  position: relative;
  width: 100%;
}
.ss-input {
  width: 100%;
  height: 42px;
  border: 1.5px solid var(--border);
  border-radius: 12px;
  padding: 0 14px;
  font-size: 14px;
  background: var(--bg-white);
  color: var(--text);
  outline: none;
  cursor: pointer;
  transition: border-color 0.2s;
}
.ss-input:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(201, 123, 74, 0.1);
}
.ss-list {
  position: absolute;
  top: calc(100% + 4px);
  left: 0;
  right: 0;
  background: var(--bg-white);
  border: 1.5px solid var(--border);
  border-radius: 12px;
  max-height: 220px;
  overflow-y: auto;
  z-index: 999;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}
.ss-item {
  padding: 11px 16px;
  cursor: pointer;
  font-size: 14px;
}
.ss-item:hover {
  background: var(--primary-bg);
}
.ss-item.on {
  background: var(--primary-light);
  color: var(--primary);
  font-weight: 500;
}
.ss-empty {
  padding: 14px;
  text-align: center;
  color: var(--text-hint);
  font-size: 13px;
}
</style>
