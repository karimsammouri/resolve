<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '@/composables/useAuth'

const router = useRouter()
const { user, logout } = useAuth()

const isLoggingOut = ref(false)
const errorMessage = ref('')

async function submitLogout(): Promise<void> {
  if (isLoggingOut.value) {
    return
  }

  isLoggingOut.value = true
  errorMessage.value = ''

  try {
    await logout()

    await router.replace({ name: 'login-view' })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoggingOut.value = false
  }
}
</script>

<template>
  <header>
    <h1>Resolve</h1>

    <nav>
      <RouterLink v-bind:to="{ name: 'agent-tickets-view' }"> Tickets </RouterLink>

      <RouterLink v-bind:to="{ name: 'agent-documents-view' }"> Documents </RouterLink>
    </nav>

    <div v-if="user">
      <p>{{ user.name }} ({{ user.role }})</p>

      <button type="button" v-bind:disabled="isLoggingOut" v-on:click="submitLogout">
        {{ isLoggingOut ? 'Logging Out...' : 'Log Out' }}
      </button>

      <p v-if="errorMessage" role="alert">
        {{ errorMessage }}
      </p>
    </div>
  </header>

  <hr />

  <RouterView />
</template>
