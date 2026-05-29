<template>
  <div class="pagination" v-if="totalPages > 0">
    <span class="page-info">共 {{ total }} 条记录</span>
    <button :disabled="page <= 1" @click="$emit('update:page', 1)">首页</button>
    <button :disabled="page <= 1" @click="$emit('update:page', page - 1)">上一页</button>
    <template v-for="p in visiblePages" :key="p">
      <button v-if="p === page" class="active">{{ p }}</button>
      <button v-else @click="$emit('update:page', p)">{{ p }}</button>
    </template>
    <button :disabled="page >= totalPages" @click="$emit('update:page', page + 1)">下一页</button>
    <button :disabled="page >= totalPages" @click="$emit('update:page', totalPages)">末页</button>
    <span class="page-info">{{ page }} / {{ totalPages }}</span>
    <select :value="size" @change="$emit('update:size', Number($event.target.value))">
      <option v-for="s in pageSizes" :key="s" :value="s">{{ s }} 条/页</option>
    </select>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  page: { type: Number, required: true },
  size: { type: Number, required: true },
  total: { type: Number, required: true },
  totalPages: { type: Number, required: true },
  pageSizes: { type: Array, default: () => [10, 20, 50, 100] }
})

defineEmits(['update:page', 'update:size'])

const visiblePages = computed(() => {
  const pages = []
  const start = Math.max(1, props.page - 2)
  const end = Math.min(props.totalPages, props.page + 2)
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
})
</script>
