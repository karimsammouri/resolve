<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { fetchTicket } from '@/api/agent'
import type { AgentTicketResponse } from '@/types/ticket'

const route = useRoute()

const ticketId = route.params.ticketId as string

const ticket = ref<AgentTicketResponse | null>(null)
const isLoading = ref(true)
const errorMessage = ref('')

async function loadTicket() {
  isLoading.value = true
  errorMessage.value = ''

  try {
    ticket.value = await fetchTicket(ticketId)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoading.value = false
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
    <RouterLink v-bind:to="{ name: 'agent-tickets-view' }"> Back to tickets </RouterLink>

    <p v-if="isLoading">Loading ticket...</p>

    <p v-else-if="errorMessage" role="alert">
      {{ errorMessage }}
    </p>

    <div v-else-if="ticket">
      <h2>Ticket #{{ ticket.ticketId }}</h2>

      <h3>
        Subject: <i>{{ ticket.subject }}</i>
      </h3>

      <section>
        <p>Status: {{ formatEnum(ticket.status) }}</p>
        <p>Customer: {{ ticket.customerName }}</p>
        <p>Email: {{ ticket.customerEmail }}</p>
        <p>Assigned agent: {{ ticket.assignedAgentName ?? 'None' }}</p>
        <p>Created: {{ formatDateTime(ticket.createdAt) }}</p>
        <p>Updated: {{ formatDateTime(ticket.updatedAt) }}</p>
      </section>

      <hr />

      <section>
        <h3>Conversation</h3>

        <article v-for="message in ticket.messages" v-bind:key="message.messageId">
          <p>
            <strong>{{ message.senderName }}</strong>
            ({{ message.senderType }}) –
            <i>{{ formatDateTime(message.createdAt) }}</i>
          </p>

          <p v-if="message.isInternalNote">
            <I>*** INTERNAL NOTE ***</I>
          </p>

          <p>{{ message.body }}</p>
          <hr />
        </article>
      </section>
    </div>
  </main>
</template>
