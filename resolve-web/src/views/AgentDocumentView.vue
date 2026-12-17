<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { fetchDocument } from '@/api/agent'
import type { KnowledgeDocumentResponse } from '@/types/document'

const route = useRoute()
const documentId = Number(route.params.documentId)

const document = ref<KnowledgeDocumentResponse | null>(null)
const isLoading = ref(true)
const errorMessage = ref('')

async function loadDocument(): Promise<void> {
  isLoading.value = true
  errorMessage.value = ''

  try {
    document.value = await fetchDocument(documentId)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoading.value = false
  }
}

function formatDateTime(dateTime: string): string {
  return new Date(dateTime).toLocaleString()
}

onMounted(() => {
  loadDocument()
})
</script>

<template>
  <main>
    <RouterLink v-bind:to="{ name: 'agent-documents-view' }">Back to documents</RouterLink>

    <p v-if="isLoading">Loading document...</p>

    <p v-if="errorMessage" role="alert">{{ errorMessage }}</p>

    <div v-if="document">
      <h2>Document #{{ document.id }}</h2>

      <h3>Filename: <i>{{ document.filename }}</i></h3>

      <p>Uploader: {{ document.uploadedByName }}</p>
      <p>Created: {{ formatDateTime(document.createdAt) }}</p>

      <hr />

      <section>
        <h3>Content</h3>

        <pre>{{ document.content }}</pre>
      </section>
    </div>
  </main>
</template>
