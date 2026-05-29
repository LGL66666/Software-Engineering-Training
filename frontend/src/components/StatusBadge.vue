<template>
  <span class="badge" :class="cls">{{ label }}</span>
</template>

<script setup>
import { computed } from 'vue'
import { statusLabel, badgeClass } from '../utils/format.js'

const props = defineProps({
  status: { type: String, default: '' },
  type: { type: String, required: true }
})

const label = computed(() => statusLabel(props.type, props.status))
const cls = computed(() => badgeClass(props.type, props.status))
</script>
