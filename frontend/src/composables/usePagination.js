import { ref, reactive } from 'vue'

export function usePagination(fetchFn) {
  const page = ref(1)
  const size = ref(20)
  const total = ref(0)
  const totalPages = ref(0)
  const records = ref([])
  const loading = ref(false)
  const error = ref('')

  async function load() {
    loading.value = true
    error.value = ''
    try {
      const result = await fetchFn(page.value, size.value)
      records.value = result.records
      total.value = result.total
      totalPages.value = result.totalPages
    } catch (e) {
      error.value = e.message
      records.value = []
      total.value = 0
      totalPages.value = 0
    } finally {
      loading.value = false
    }
  }

  function go(p) {
    page.value = p
    load()
  }

  function setSize(s) {
    size.value = s
    page.value = 1
    load()
  }

  return { page, size, total, totalPages, records, loading, error, load, go, setSize }
}
