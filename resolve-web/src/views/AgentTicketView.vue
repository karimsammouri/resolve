<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { fetchTicket, addMessage, changeStatus } from '@/api/agent'
import { useAuth } from '@/composables/useAuth'
import type { TicketStatus, AgentTicketResponse, AgentMessageRequest } from '@/types/ticket'

const route = useRoute()
const { getCsrfToken } = useAuth()

const ticketId = route.params.ticketId as string

const ticket = ref<AgentTicketResponse | null>(null)
const isLoading = ref(true)
const errorMessage = ref('')

const messageForm = reactive<AgentMessageRequest>({
  body: '',
  isInternalNote: false,
})

const isSubmitting = ref(false)
const submitErrorMessage = ref('')

const ticketStatuses: TicketStatus[] = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'ARCHIVED']

const targetStatus = ref<TicketStatus>('OPEN')
const isChangingStatus = ref(false)
const statusErrorMessage = ref('')

async function loadTicket(): Promise<void> {
  isLoading.value = true
  errorMessage.value = ''

  try {
    ticket.value = await fetchTicket(ticketId)
    targetStatus.value = ticket.value.status
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoading.value = false
  }
}

async function submitMessage(): Promise<void> {
  if (
    isSubmitting.value ||
    isChangingStatus.value ||
    isLoading.value ||
    !ticket.value ||
    ticket.value.status === 'ARCHIVED' ||
    !messageForm.body.trim()
  ) {
    return
  }

  isSubmitting.value = true
  submitErrorMessage.value = ''

  try {
    const csrfToken = await getCsrfToken()

    await addMessage(ticket.value.ticketId, messageForm, csrfToken)

    messageForm.body = ''
    messageForm.isInternalNote = false

    await loadTicket()
  } catch (error) {
    submitErrorMessage.value =
      error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isSubmitting.value = false
  }
}

async function submitStatusChange(): Promise<void> {
  if (
    isChangingStatus.value ||
    isSubmitting.value ||
    isLoading.value ||
    !ticket.value ||
    targetStatus.value === ticket.value.status
  ) {
    return
  }

  isChangingStatus.value = true
  statusErrorMessage.value = ''

  try {
    const csrfToken = await getCsrfToken()

    await changeStatus(ticket.value.ticketId, targetStatus.value, csrfToken)

    await loadTicket()
  } catch (error) {
    statusErrorMessage.value =
      error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isChangingStatus.value = false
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

    <p v-if="isLoading && !ticket">Loading ticket...</p>

    <p v-else-if="errorMessage" role="alert">
      {{ errorMessage }}
    </p>

    <div v-else-if="ticket">
      <h2>Ticket #{{ ticket.ticketId }}</h2>

      <h3>
        Subject: <i>{{ ticket.subject }}</i>
      </h3>

      <section>
        <form v-on:submit.prevent="submitStatusChange">
          <fieldset v-bind:disabled="isChangingStatus || isSubmitting || isLoading">
            <label for="ticketStatus">Status: </label>

            <select id="ticketStatus" v-model="targetStatus">
              <option v-for="status in ticketStatuses" v-bind:key="status" v-bind:value="status">
                {{ formatEnum(status) }}
              </option>
            </select>

            <button type="submit" v-bind:disabled="targetStatus === ticket.status">
              {{ isChangingStatus ? 'Updating...' : 'Update Status' }}
            </button>

            <p v-if="statusErrorMessage" role="alert">
              {{ statusErrorMessage }}
            </p>
          </fieldset>
        </form>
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
            <i>*** INTERNAL NOTE ***</i>
          </p>

          <p>{{ message.body }}</p>
          <hr />
        </article>
      </section>

      <section v-if="ticket.status !== 'ARCHIVED'">
        <h3>Add Message</h3>

        <form v-on:submit.prevent="submitMessage">
          <fieldset v-bind:disabled="isSubmitting || isChangingStatus || isLoading">
            <div>
              <label for="messageBody">Message</label>
              <textarea id="messageBody" v-model="messageForm.body" rows="5" required />
            </div>

            <div>
              <label>
                <input v-model="messageForm.isInternalNote" type="checkbox" />
                Internal Note
              </label>
            </div>

            <p v-if="messageForm.isInternalNote">
              <i>This message will only be visible to staff.</i>
            </p>

            <button type="submit" v-bind:disabled="!messageForm.body.trim()">
              {{
                isSubmitting
                  ? 'Sending...'
                  : messageForm.isInternalNote
                    ? 'Add Internal Note'
                    : 'Send Reply'
              }}
            </button>

            <p v-if="submitErrorMessage" role="alert">
              {{ submitErrorMessage }}
            </p>
          </fieldset>
        </form>
      </section>

      <p v-else>
        <i>This ticket is archived. New messages cannot be added.</i>
      </p>
    </div>
  </main>
</template>
