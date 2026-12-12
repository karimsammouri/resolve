<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { fetchTickets } from '@/api/agent'
import type { AgentTicketSummaryResponse } from '@/types/ticket'
import type { PageResponse } from '@/types/page'

const ticketPage = ref<PageResponse<AgentTicketSummaryResponse> | null>(null)

const isLoading = ref(false)
const errorMessage = ref('')

async function loadTickets(page: number = 0): Promise<void> {
  if (isLoading.value) {
    return
  }

  isLoading.value = true
  errorMessage.value = ''

  try {
    ticketPage.value = await fetchTickets(page)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoading.value = false
  }
}

function previousPage() {
  if (ticketPage.value && ticketPage.value.page.number > 0) {
    loadTickets(ticketPage.value.page.number - 1)
  }
}

function nextPage() {
  if (ticketPage.value && ticketPage.value.page.number < ticketPage.value.page.totalPages - 1) {
    loadTickets(ticketPage.value.page.number + 1)
  }
}

function formatEnum(value: string): string {
  return value.replaceAll('_', ' ')
}

function formatDateTime(dateTime: string): string {
  return new Date(dateTime).toLocaleString()
}

onMounted(() => {
  loadTickets()
})
</script>

<template>
  <main>
    <h2>Tickets</h2>

    <p v-if="isLoading">Loading tickets...</p>

    <p v-else-if="errorMessage" role="alert">
      {{ errorMessage }}
    </p>

    <div v-else-if="ticketPage">
      <p>Total tickets: {{ ticketPage.page.totalElements }}</p>

      <p v-if="ticketPage.content.length === 0">No tickets found.</p>

      <table v-else>
        <thead>
          <tr>
            <th>ID</th>
            <th>Subject</th>
            <th>Status</th>
            <th>Customer</th>
            <th>Assigned Agent</th>
            <th>Unread</th>
            <th>Created</th>
            <th>Updated</th>
          </tr>
        </thead>

        <tbody>
          <tr v-for="ticket in ticketPage.content" v-bind:key="ticket.ticketId">
            <td>{{ ticket.ticketId }}</td>
            <td>{{ ticket.subject }}</td>
            <td>{{ formatEnum(ticket.status) }}</td>
            <td>{{ ticket.customerName }}</td>
            <td>{{ ticket.assignedAgentName ?? 'None' }}</td>
            <td>{{ ticket.hasUnreadCustomerMessage ? 'Yes' : 'No' }}</td>
            <td>{{ formatDateTime(ticket.createdAt) }}</td>
            <td>{{ formatDateTime(ticket.updatedAt) }}</td>
          </tr>
        </tbody>
      </table>

      <div v-if="ticketPage.page.totalPages > 0">
        <button
          type="button"
          v-bind:disabled="ticketPage.page.number === 0"
          v-on:click="previousPage"
        >
          Previous
        </button>

        <span> Page {{ ticketPage.page.number + 1 }} of {{ ticketPage.page.totalPages }} </span>

        <button
          type="button"
          v-bind:disabled="ticketPage.page.number >= ticketPage.page.totalPages - 1"
          v-on:click="nextPage"
        >
          Next
        </button>
      </div>
    </div>
  </main>
</template>
