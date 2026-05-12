import { defineStore } from 'pinia'
import { useStorage } from '@vueuse/core'

function normalizeRole(role) {
  return String(role || '').replace(/^ROLE_/i, '').toUpperCase()
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: useStorage('token', ''),
    user: useStorage('user', null),
  }),
  getters: {
    normalizedRole: (state) => normalizeRole(state.user?.role),
    isAdmin() {
      return this.normalizedRole === 'ADMIN'
    },
    isUser() {
      return this.normalizedRole === 'USER'
    },
  },
  actions: {
    setAuth(token, user) {
      this.token = token
      this.user = user
    },
    logout() {
      this.token = ''
      this.user = null
    },
  },
})
  