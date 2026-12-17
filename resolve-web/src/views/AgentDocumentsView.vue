<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { fetchDocuments, uploadDocument } from '@/api/agent'
import { useAuth } from '@/composables/useAuth'
import type { KnowledgeDocumentSummaryResponse } from '@/types/document'
import type { PageResponse } from '@/types/page'

const documentPage = ref<PageResponse<KnowledgeDocumentSummaryResponse> | null>(null)

const isLoading = ref(true)
const errorMessage = ref('')

const { getCsrfToken } = useAuth()

const MAX_FILE_SIZE = 1024 * 1024

const fileInput = ref<HTMLInputElement | null>(null)
const selectedFile = ref<File | null>(null)

const isUploading = ref(false)
const uploadErrorMessage = ref('')

async function loadDocuments(page: number = 0): Promise<void> {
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

async function submitDocument(): Promise<void> {
  if (isUploading.value || !selectedFile.value) {
    return
  }

  isUploading.value = true
  uploadErrorMessage.value = ''

  try {
    const file = selectedFile.value

    validateFile(file)

    const csrfToken = await getCsrfToken()

    await uploadDocument(file, csrfToken)

    selectedFile.value = null

    if (fileInput.value) {
      fileInput.value.value = ''
    }

    await loadDocuments()
  } catch (error) {
    uploadErrorMessage.value =
      error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isUploading.value = false
  }
}

function handleFileChange(): void {
  selectedFile.value = fileInput.value?.files?.[0] ?? null
  uploadErrorMessage.value = ''
}

function validateFile(file: File): void {
  if (file.size === 0) {
    throw new Error('File is empty.')
  }

  if (file.size > MAX_FILE_SIZE) {
    throw new Error('File exceeds 1 MB limit.')
  }

  const filename = file.name

  if (
    !filename.trim() ||
    filename.length > 255 ||
    filename.includes('/') ||
    filename.includes('\\')
  ) {
    throw new Error('Invalid filename.')
  }

  const lowerFilename = filename.toLowerCase()

  if (!lowerFilename.endsWith('.txt') && !lowerFilename.endsWith('.md')) {
    throw new Error('Only .txt and .md files are supported.')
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

    <section>
      <h3>Upload Document</h3>

      <form v-on:submit.prevent="submitDocument">
        <fieldset v-bind:disabled="isUploading">
          <div>
            <label for="documentFile">Document: </label>

            <input
              id="documentFile"
              ref="fileInput"
              type="file"
              accept=".txt,.md"
              v-on:change="handleFileChange"
              required
            />
          </div>

          <p>Accepted formats: .txt and .md. Maximum size: 1 MB.</p>

          <button type="submit" v-bind:disabled="!selectedFile">
            {{ isUploading ? 'Uploading...' : 'Upload' }}
          </button>

          <p v-if="uploadErrorMessage" role="alert">
            {{ uploadErrorMessage }}
          </p>
        </fieldset>
      </form>
    </section>

    <hr />

    <h3>Documents</h3>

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
            <td>
              <RouterLink
                v-bind:to="{
                  name: 'agent-document-view',
                  params: { documentId: document.id },
                }"
              >
                {{ document.filename }}
              </RouterLink>
            </td>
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
