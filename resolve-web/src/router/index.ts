import { createRouter, createWebHistory } from 'vue-router'
import PublicTicketCreateView from '../views/PublicTicketCreateView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/support/:organizationSlug',
      name: 'public-ticket-create',
      component: PublicTicketCreateView
    }
  ],
})

export default router
