<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRoute } from 'vue-router'
import type { CreateTicketRequest } from '../types/ticket';

const route = useRoute()

const form = reactive<CreateTicketRequest>({
    customerName: '',
    customerEmail: '',
    messageSubject: '',
    messageBody: '',
})

const isSubmitting = ref(false)
const errorMessage = ref('')

async function submitTicket() {
    if (isSubmitting.value) {
        return
    }

    isSubmitting.value = true
    errorMessage.value = ''

    try {
        const organizationSlug = route.params.organizationSlug as string

        const response = await fetch(
            `/api/public/organizations/${encodeURIComponent(organizationSlug)}/tickets`,
            {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(form),
            },

        )

        if (!response.ok) {
            throw new Error('Unable to create ticket. Please try again.')
        }

        alert(
            'Your support ticket has been created. You will receive an email shortly with a link to access your ticket.',
        )

        form.customerName = ''
        form.customerEmail = ''
        form.messageSubject = ''
        form.messageBody = ''
    } catch (error) {
        errorMessage.value = error instanceof Error ? error.message : 'An unexpected error occurred.'
    } finally {
        isSubmitting.value = false
    }
}
</script>

<template>
    <main>
        <h1>Submit a support ticket</h1>

        <p>Complete the form below to contact our support team.</p>

        <form v-on:submit.prevent="submitTicket">
            <fieldset v-bind:disabled="isSubmitting">
                <div>
                    <label for="customerName">Customer name</label>
                    <input id="customerName" v-model="form.customerName" type="text" required />
                </div>

                <div>
                    <label for="customerEmail">Customer email</label>
                    <input id="customerEmail" v-model="form.customerEmail" type="email" required />
                </div>

                <div>
                    <label for="subject">Subject</label>
                    <input id="subject" v-model="form.messageSubject" type="text" required />
                </div>

                <div>
                    <label for="body">Message</label>
                    <textarea id="body" v-model="form.messageBody" rows="5" required />
                </div>

                <button type="submit">
                    {{ isSubmitting ? 'Submitting...' : 'Submit ticket' }}
                </button>
            </fieldset>

            <p v-if="errorMessage" role="alert">
                {{ errorMessage }}
            </p>
        </form>
    </main>
</template>
