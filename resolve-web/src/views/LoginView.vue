<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '@/composables/useAuth'
import type { LoginRequest } from '@/types/auth'

const router = useRouter()
const { login } = useAuth()

const form = reactive<LoginRequest>({
  email: '',
  password: '',
})

const isSubmitting = ref(false)
const errorMessage = ref('')

async function submitLogin(): Promise<void> {
  if (isSubmitting.value) {
    return
  }

  isSubmitting.value = true
  errorMessage.value = ''

  try {
    await login(form)

    form.password = ''

    await router.replace({ name: 'agent-tickets-view' })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <main>
    <h1>Resolve</h1>
    <h2>Staff Login</h2>

    <form v-on:submit.prevent="submitLogin">
      <fieldset v-bind:disabled="isSubmitting">
        <div>
          <label for="email">Email</label>
          <input id="email" v-model="form.email" type="email" autocomplete="username" required />
        </div>

        <div>
          <label for="password">Password</label>
          <input
            id="password"
            v-model="form.password"
            type="password"
            autocomplete="current-password"
            required
          />
        </div>

        <button type="submit">{{ isSubmitting ? 'Logging In...' : 'Log In' }}</button>

        <p v-if="errorMessage" role="alert">
          {{ errorMessage }}
        </p>
      </fieldset>
    </form>
  </main>
</template>
