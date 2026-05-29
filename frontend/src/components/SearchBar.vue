<template>
  <input
    type="text"
    :value="modelValue"
    :placeholder="placeholder"
    class="search-input"
    @input="onInput"
  />
</template>

<script setup>
defineProps({
  modelValue: { type: String, default: '' },
  placeholder: { type: String, default: '搜索...' }
})

const emit = defineEmits(['update:modelValue'])
let timer = null

function onInput(e) {
  clearTimeout(timer)
  timer = setTimeout(() => {
    emit('update:modelValue', e.target.value)
  }, 300)
}
</script>
