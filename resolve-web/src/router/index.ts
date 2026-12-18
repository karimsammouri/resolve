import { createRouter, createWebHistory } from 'vue-router'
import { useAuth } from '@/composables/useAuth'
import PublicTicketCreateView from '@/views/PublicTicketCreateView.vue'
import PublicTicketView from '@/views/PublicTicketView.vue'
import LoginView from '@/views/LoginView.vue'
import StaffLayout from '@/layouts/StaffLayout.vue'
import AgentTicketsView from '@/views/AgentTicketsView.vue'
import AgentTicketView from '@/views/AgentTicketView.vue'
import AgentDocumentsView from '@/views/AgentDocumentsView.vue'
import AgentDocumentView from '@/views/AgentDocumentView.vue'
import NotFoundView from '@/views/NotFoundView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/support/:organizationSlug',
      name: 'public-ticket-create',
      component: PublicTicketCreateView,
    },
    {
      path: '/tickets/:ticketId',
      name: 'public-ticket-view',
      component: PublicTicketView,
    },
    {
      path: '/login',
      name: 'login-view',
      component: LoginView,
      meta: {
        guestOnly: true,
      },
    },
    {
      path: '/',
      component: StaffLayout,
      meta: {
        requiresAuth: true,
      },
      children: [
        {
          path: '',
          redirect: { name: 'agent-tickets-view' },
        },
        {
          path: 'agent/tickets',
          name: 'agent-tickets-view',
          component: AgentTicketsView,
        },
        {
          path: 'agent/tickets/:ticketId',
          name: 'agent-ticket-view',
          component: AgentTicketView,
        },
        {
          path: 'agent/documents',
          name: 'agent-documents-view',
          component: AgentDocumentsView,
        },
        {
          path: 'agent/documents/:documentId',
          name: 'agent-document-view',
          component: AgentDocumentView,
        },
      ],
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found-view',
      component: NotFoundView,
    },
  ],
})

router.beforeEach(async (to) => {
  const { initializeAuth, isAuthenticated, isAdministrator } = useAuth()

  if (!to.meta.requiresAuth && !to.meta.requiresAdmin && !to.meta.guestOnly) {
    return true
  }

  await initializeAuth()

  if ((to.meta.requiresAuth || to.meta.requiresAdmin) && !isAuthenticated.value) {
    return { name: 'login-view' }
  }

  if (to.meta.requiresAdmin && !isAdministrator.value) {
    return { name: 'agent-tickets-view' }
  }

  if (to.meta.guestOnly && isAuthenticated.value) {
    return { name: 'agent-tickets-view' }
  }

  return true
})

export default router
