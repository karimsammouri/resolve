<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '@/composables/useAuth'

const router = useRouter()

const { user, isAuthenticated, isAdministrator, logout } = useAuth()

const isLoggingOut = ref(false)
const errorMessage = ref('')

async function submitLogout() {
  if (isLoggingOut.value) {
    return
  }

  isLoggingOut.value = true
  errorMessage.value = ''

  try {
    await logout()

    await router.replace({ name: 'login' })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoggingOut.value = false
  }
}
</script>

<template>
  <main>
    <h1>Tickets</h1>

    <div v-if="user">
      <p>Welcome, {{ user.name }}</p>
      <p>Email: {{ user.email }}</p>
      <p>Role: {{ user.role }}</p>
    </div>

    <p>Authenticated: {{ isAuthenticated }}</p>
    <p>Administrator: {{ isAdministrator }}</p>

    <button type="button" v-bind:disabled="isLoggingOut" v-on:click="submitLogout">
      {{ isLoggingOut ? 'Logging Out...' : 'Log Out' }}
    </button>

    <p v-if="errorMessage" role="alert">
      {{ errorMessage }}
    </p>
  </main>
</template>
