<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { fetchDocuments } from '@/api/agent'
import type { KnowledgeDocumentSummaryResponse } from '@/types/document'
import type { PageResponse } from '@/types/page'

const documentPage = ref<PageResponse<KnowledgeDocumentSummaryResponse> | null>(null)

const isLoading = ref(false)
const errorMessage = ref('')

async function loadDocuments(page: number = 0): Promise<void> {
  if (isLoading.value) {
    return
  }

  isLoading.value = true
  errorMessage.value = ''

  try {
    documentPage.value = await fetchDocuments(page)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoading.value = false
  }
}

function previousPage(): void {
  if (documentPage.value && documentPage.value.page.number > 0) {
    loadDocuments(documentPage.value.page.number - 1)
  }
}

function nextPage(): void {
  if (
    documentPage.value &&
    documentPage.value.page.number < documentPage.value.page.totalPages - 1
  ) {
    loadDocuments(documentPage.value.page.number + 1)
  }
}

function formatDateTime(dateTime: string): string {
  return new Date(dateTime).toLocaleString()
}

onMounted(() => {
  loadDocuments()
})
</script>

<template>
  <main>
    <h2>Knowledge Base</h2>

    <p v-if="isLoading">Loading documents...</p>

    <p v-if="errorMessage" role="alert">
      {{ errorMessage }}
    </p>

    <div v-if="documentPage">
      <p>Total documents: {{ documentPage.page.totalElements }}</p>

      <p v-if="documentPage.content.length === 0">No documents found.</p>

      <table v-else>
        <thead>
          <tr>
            <th>ID</th>
            <th>Filename</th>
            <th>Uploader</th>
            <th>Created</th>
          </tr>
        </thead>

        <tbody>
          <tr v-for="document in documentPage.content" v-bind:key="document.id">
            <td>{{ document.id }}</td>
            <td>{{ document.filename }}</td>
            <td>{{ document.uploadedByName }}</td>
            <td>{{ formatDateTime(document.createdAt) }}</td>
          </tr>
        </tbody>
      </table>

      <div v-if="documentPage.page.totalPages > 0">
        <button
          type="button"
          v-bind:disabled="isLoading || documentPage.page.number === 0"
          v-on:click="previousPage"
        >
          Previous
        </button>

        <span> Page {{ documentPage.page.number + 1 }} of {{ documentPage.page.totalPages }} </span>

        <button
          type="button"
          v-bind:disabled="
            isLoading || documentPage.page.number >= documentPage.page.totalPages - 1
          "
          v-on:click="nextPage"
        >
          Next
        </button>
      </div>
    </div>
  </main>
</template>
