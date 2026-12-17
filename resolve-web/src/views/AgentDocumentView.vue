<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { fetchDocument, deleteDocument } from '@/api/agent'
import { useAuth } from '@/composables/useAuth'
import type { KnowledgeDocumentResponse } from '@/types/document'

const { getCsrfToken } = useAuth()
const router = useRouter()
const route = useRoute()
const documentId = Number(route.params.documentId)

const document = ref<KnowledgeDocumentResponse | null>(null)
const isLoading = ref(true)
const errorMessage = ref('')

const isDeleting = ref(false)
const deleteErrorMessage = ref('')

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

async function submitDeletion(): Promise<void> {
  if (isDeleting.value || !document.value) {
    return
  }

  const confirmed = window.confirm(
    `Are you sure you want to delete "${document.value.filename}"? This action cannot be undone.`,
  )

  if (!confirmed) {
    return
  }

  isDeleting.value = true
  deleteErrorMessage.value = ''

  try {
    const csrfToken = await getCsrfToken()

    await deleteDocument(document.value.id, csrfToken)

    await router.replace({ name: 'agent-documents-view' })
  } catch (error) {
    deleteErrorMessage.value =
      error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isDeleting.value = false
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

      <h3>
        Filename: <i>{{ document.filename }}</i>
      </h3>

      <p>Uploader: {{ document.uploadedByName }}</p>
      <p>Created: {{ formatDateTime(document.createdAt) }}</p>

      <hr />

      <section>
        <h3>Content</h3>

        <pre>{{ document.content }}</pre>
      </section>

      <hr />

      <section>
        <button type="button" v-bind:disabled="isDeleting" v-on:click="submitDeletion">
          {{ isDeleting ? 'Deleting...' : 'Delete Document' }}
        </button>

        <p v-if="deleteErrorMessage" role="alert">{{ deleteErrorMessage }}</p>
      </section>
    </div>
  </main>
</template>
