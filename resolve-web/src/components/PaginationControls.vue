<script setup lang="ts">
import type { PageMetadata } from '@/types/page'

const props = defineProps<{
  page: PageMetadata
  disabled: boolean
}>()

const emit = defineEmits<{
  pageChange: [page: number]
}>()

function previousPage(): void {
  if (!props.disabled && props.page.number > 0) {
    emit('pageChange', props.page.number - 1)
  }
}

function nextPage(): void {
  if (!props.disabled && props.page.number < props.page.totalPages - 1) {
    emit('pageChange', props.page.number + 1)
  }
}
</script>

<template>
  <div v-if="page.totalPages > 0">
    <button type="button" v-bind:disabled="disabled || page.number === 0" v-on:click="previousPage">
      Previous
    </button>

    <span>Page {{ page.number + 1 }} of {{ page.totalPages }}</span>

    <button
      type="button"
      v-bind:disabled="disabled || page.number >= page.totalPages - 1"
      v-on:click="nextPage"
    >
      Next
    </button>
  </div>
</template>
