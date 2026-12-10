import { createRouter, createWebHistory } from 'vue-router'
import PublicTicketCreateView from '@/views/PublicTicketCreateView.vue'
import PublicTicketView from '@/views/PublicTicketView.vue'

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
  ],
})

export default router
