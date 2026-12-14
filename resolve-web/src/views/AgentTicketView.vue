<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import {
  fetchTicket,
  addMessage,
  changeStatus,
  fetchAssignableAgents,
  assignAgent,
  markAsRead,
} from '@/api/agent'
import { useAuth } from '@/composables/useAuth'
import type {
  TicketStatus,
  AgentTicketResponse,
  AgentMessageRequest,
  AssignableAgentResponse,
} from '@/types/ticket'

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

const assignableAgents = ref<AssignableAgentResponse[]>([])
const isLoadingAgents = ref(true)
const loadAgentsErrorMessage = ref('')

const targetAgentId = ref<number | null>(null)
const isAssigningAgent = ref(false)
const assignmentErrorMessage = ref('')

const isMutating = computed(
  () => isSubmitting.value || isChangingStatus.value || isAssigningAgent.value,
)

async function loadTicket(): Promise<void> {
  isLoading.value = true
  errorMessage.value = ''

  try {
    ticket.value = await fetchTicket(ticketId)

    targetStatus.value = ticket.value.status
    targetAgentId.value = ticket.value.assignedAgentId

    await markTicketAsRead()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isLoading.value = false
  }
}

async function submitMessage(): Promise<void> {
  if (
    isMutating.value ||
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
    isMutating.value ||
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

async function loadAssignableAgents(): Promise<void> {
  isLoadingAgents.value = true
  loadAgentsErrorMessage.value = ''

  try {
    assignableAgents.value = await fetchAssignableAgents()
  } catch (error) {
    loadAgentsErrorMessage.value =
      error instanceof Error ? error.message : 'An unexpected error .'
  } finally {
    isLoadingAgents.value = false
  }
}

async function submitAssignmentChange(): Promise<void> {
  if (
    isMutating.value ||
    isLoading.value ||
    isLoadingAgents.value ||
    loadAgentsErrorMessage.value ||
    !ticket.value ||
    targetAgentId.value === ticket.value.assignedAgentId
  ) {
    return
  }

  isAssigningAgent.value = true
  assignmentErrorMessage.value = ''

  try {
    const csrfToken = await getCsrfToken()

    await assignAgent(ticket.value.ticketId, targetAgentId.value, csrfToken)

    await loadTicket()
  } catch (error) {
    assignmentErrorMessage.value =
      error instanceof Error ? error.message : 'An unexpected error occurred.'
  } finally {
    isAssigningAgent.value = false
  }
}

async function markTicketAsRead(): Promise<void> {
  if (!ticket.value?.hasUnreadCustomerMessage) {
    return
  }

  try {
    const csrfToken = await getCsrfToken()

    await markAsRead(ticket.value.ticketId, csrfToken)

    ticket.value.hasUnreadCustomerMessage = false
  } catch (error) {
    console.error('Unable to mark ticket as read.', error)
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
  loadAssignableAgents()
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
          <fieldset v-bind:disabled="isMutating || isLoading">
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
        <form v-on:submit.prevent="submitAssignmentChange">
          <fieldset
            v-bind:disabled="isMutating || isLoading || isLoadingAgents || !!loadAgentsErrorMessage"
          >
            <label for="assignedAgent">Assigned Agent: </label>

            <select id="assignedAgent" v-model="targetAgentId">
              <option v-bind:value="null">None</option>

              <option
                v-for="agent in assignableAgents"
                v-bind:key="agent.userId"
                v-bind:value="agent.userId"
              >
                {{ agent.name }}
              </option>

              <option
                v-if="
                  ticket.assignedAgentId !== null &&
                  !assignableAgents.some((agent) => agent.userId === ticket?.assignedAgentId)
                "
                v-bind:value="ticket.assignedAgentId"
                disabled
              >
                {{ ticket.assignedAgentName }} (Unavailable)
              </option>
            </select>

            <button type="submit" v-bind:disabled="targetAgentId === ticket.assignedAgentId">
              {{ isAssigningAgent ? 'Updating...' : 'Update Assignee' }}
            </button>

            <p v-if="isLoadingAgents">Loading agents...</p>

            <p v-if="loadAgentsErrorMessage" role="alert">
              {{ loadAgentsErrorMessage }}
            </p>

            <p v-if="assignmentErrorMessage" role="alert">
              {{ assignmentErrorMessage }}
            </p>
          </fieldset>
        </form>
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
          <fieldset v-bind:disabled="isMutating || isLoading">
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
