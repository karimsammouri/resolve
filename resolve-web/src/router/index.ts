import { createRouter, createWebHistory } from 'vue-router'
import PublicTicketCreateView from '@/views/PublicTicketCreateView.vue'
import PublicTicketView from '@/views/PublicTicketView.vue'
import LoginView from '@/views/LoginView.vue'
import AgentTicketsView from '@/views/AgentTicketsView.vue'
import { useAuth } from '@/composables/useAuth'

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
      name: 'login',
      component: LoginView,
      meta: {
        guestOnly: true,
      },
    },
    {
      path: '/agent/tickets',
      name: 'agent-tickets',
      component: AgentTicketsView,
      meta: {
        requiresAuth: true,
      },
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
    return { name: 'login' }
  }

  if (to.meta.requiresAdmin && !isAdministrator.value) {
    return { name: 'agent-tickets' }
  }

  if (to.meta.guestOnly && isAuthenticated.value) {
    return { name: 'agent-tickets' }
  }

  return true
})

export default router
