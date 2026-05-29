<template>
  <div>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th
              v-for="col in columns"
              :key="col.key"
              :class="{ sortable: col.sortable }"
              @click="col.sortable && $emit('sort', col.key)"
            >
              {{ col.label }}
              <template v-if="sortKey === col.key">
                {{ sortOrder === 'asc' ? ' ▲' : ' ▼' }}
              </template>
            </th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td :colspan="columns.length" class="empty-row">加载中...</td>
          </tr>
          <tr v-else-if="!data || data.length === 0">
            <td :colspan="columns.length" class="empty-row">{{ emptyText }}</td>
          </tr>
          <tr v-for="(row, idx) in data" :key="row.id || idx">
            <td v-for="col in columns" :key="col.key">
              <slot :name="'cell-' + col.key" :row="row" :value="row[col.key]">
                {{ row[col.key] != null ? row[col.key] : '-' }}
              </slot>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
defineProps({
  columns: { type: Array, required: true },
  data: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  emptyText: { type: String, default: '暂无数据' },
  sortKey: { type: String, default: '' },
  sortOrder: { type: String, default: '' }
})

defineEmits(['sort'])
</script>
