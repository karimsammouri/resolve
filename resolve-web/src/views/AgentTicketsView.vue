<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { fetchTickets } from '@/api/agent'
import type { AgentTicketSummaryResponse } from '@/types/ticket'
import type { PageResponse } from '@/types/page'

const ticketPage = ref<PageResponse<AgentTicketSummaryResponse> | null>(null)

const isLoading = ref(true)
const errorMessage = ref('')

const searchInput = ref('')
const activeSearch = ref('')

async function loadTickets(page: number = 0, search: string = activeSearch.value): Promise<void> {
  isLoading.value = true
  errorMessage.value = ''

  try {
    ticketPage.value = await fetchTickets(page, 20, search)
    activeSearch.value = search
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoading.value = false
  }
}

function previousPage(): void {
  if (ticketPage.value && ticketPage.value.page.number > 0) {
    loadTickets(ticketPage.value.page.number - 1)
  }
}

function nextPage(): void {
  if (ticketPage.value && ticketPage.value.page.number < ticketPage.value.page.totalPages - 1) {
    loadTickets(ticketPage.value.page.number + 1)
  }
}

function submitSearch(): void {
  loadTickets(0, searchInput.value.trim())
}

function clearSearch(): void {
  searchInput.value = ''

  if (activeSearch.value) {
    loadTickets(0, '')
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

    <form v-on:submit.prevent="submitSearch">
      <fieldset v-bind:disabled="isLoading">
        <input
          v-model="searchInput"
          type="search"
          placeholder="Search tickets"
          aria-label="Search tickets"
          maxlength="100"
        />

        <button type="submit" v-bind:disabled="!searchInput.trim()">Search</button>
        <button
          type="button"
          v-bind:disabled="!searchInput.trim() && !activeSearch"
          v-on:click="clearSearch"
        >
          Clear
        </button>
      </fieldset>
    </form>

    <p v-if="activeSearch">Search results for "{{ activeSearch }}"</p>

    <p v-if="isLoading">Loading tickets...</p>

    <p v-if="errorMessage" role="alert">
      {{ errorMessage }}
    </p>

    <div v-if="ticketPage">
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
            <td>
              <RouterLink
                v-bind:to="{
                  name: 'agent-ticket-view',
                  params: { ticketId: ticket.ticketId },
                }"
              >
                {{ ticket.subject }}
              </RouterLink>
            </td>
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
          v-bind:disabled="isLoading || ticketPage.page.number === 0"
          v-on:click="previousPage"
        >
          Previous
        </button>

        <span> Page {{ ticketPage.page.number + 1 }} of {{ ticketPage.page.totalPages }} </span>

        <button
          type="button"
          v-bind:disabled="isLoading || ticketPage.page.number >= ticketPage.page.totalPages - 1"
          v-on:click="nextPage"
        >
          Next
        </button>
      </div>
    </div>
  </main>
</template>
