<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import type { ViewTicketResponse, ViewMessageResponse, AddMessageRequest } from '@/types/ticket'

const route = useRoute()

const ticketId = route.params.ticketId as string
const token = route.query.token

const ticket = ref<ViewTicketResponse | null>(null)
const isLoading = ref(true)
const errorMessage = ref('')

const messageBody = ref('')
const isSubmitting = ref(false)
const submitErrorMessage = ref('')

async function loadTicket(): Promise<void> {
  isLoading.value = true
  errorMessage.value = ''

  try {
    if (typeof token !== 'string' || !token) {
      throw new Error('Invalid ticket access link.')
    }

    const response = await fetch(
      `/api/public/tickets/${encodeURIComponent(ticketId)}?token=${encodeURIComponent(token)}`,
    )

    if (!response.ok) {
      throw new Error('Unable to access ticket. Please check your access link.')
    }

    ticket.value = await response.json()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoading.value = false
  }
}

async function submitMessage(): Promise<void> {
  if (isSubmitting.value || !ticket.value || !messageBody.value.trim()) {
    return
  }

  isSubmitting.value = true
  submitErrorMessage.value = ''

  try {
    if (typeof token !== 'string' || !token) {
      throw new Error('Invalid ticket access link.')
    }

    const request: AddMessageRequest = {
      body: messageBody.value,
    }

    const response = await fetch(
      `/api/public/tickets/${encodeURIComponent(ticketId)}/messages?token=${encodeURIComponent(token)}`,
      {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(request),
      },
    )

    if (!response.ok) {
      throw new Error('Unable to send message. Please try again.')
    }

    const newMessage: ViewMessageResponse = await response.json()

    ticket.value.messages.push(newMessage)

    messageBody.value = ''
  } catch (error) {
    submitErrorMessage.value =
      error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isSubmitting.value = false
  }
}

function formatEnum(value: string): string {
  return value.replaceAll('_', ' ')
}

function formatDateTime(dateTime: string): string {
  return new Date(dateTime).toLocaleString()
}

onMounted(() => {
  loadTicket()
})
</script>

<template>
  <main>
    <p v-if="isLoading">Loading ticket...</p>

    <p v-else-if="errorMessage" role="alert">{{ errorMessage }}</p>

    <div v-else-if="ticket">
      <h1>Ticket #{{ ticket.ticketId }}</h1>

      <h2>
        Subject: <i>{{ ticket.subject }}</i>
      </h2>

      <p>
        Status: <i>{{ formatEnum(ticket.status) }}</i>
      </p>

      <hr />

      <section>
        <h2>Conversation</h2>

        <article v-for="message in ticket.messages" v-bind:key="message.messageId">
          <p>
            <strong> {{ message.senderName }}</strong>
            ({{ message.senderType }}) –
            <i>{{ formatDateTime(message.createdAt) }}</i>
          </p>

          <p>{{ message.body }}</p>
          <hr />
        </article>
      </section>

      <section>
        <h2>Add a Message</h2>

        <form v-on:submit.prevent="submitMessage">
          <fieldset v-bind:disabled="isSubmitting">
            <div>
              <label for="messageBody">Message</label>
              <textarea id="messageBody" v-model="messageBody" rows="5" required />
            </div>

            <button type="submit" v-bind:disabled="!messageBody.trim()">
              {{ isSubmitting ? 'Sending...' : 'Send Message' }}
            </button>

            <p v-if="submitErrorMessage" role="alert">
              {{ submitErrorMessage }}
            </p>
          </fieldset>
        </form>
      </section>
    </div>
  </main>
</template>
