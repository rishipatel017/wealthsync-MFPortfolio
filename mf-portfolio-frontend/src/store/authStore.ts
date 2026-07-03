import { create } from 'zustand'
import { persist, createJSONStorage } from 'zustand/middleware'
import api from '../lib/api'
import type { User, LoginRequest, RegisterRequest, LoginResponse } from '../lib/types'

interface AuthState {
  user: User | null
  token: string | null
  isAuthenticated: boolean
  isLoading: boolean
  login: (credentials: LoginRequest) => Promise<void>
  register: (data: RegisterRequest) => Promise<void>
  logout: () => void
  refreshToken: () => Promise<void>
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      user: null,
      token: null,
      isAuthenticated: false,
      isLoading: false,
      
      login: async (credentials: LoginRequest) => {
        set({ isLoading: true })
        try {
          const response = await api.post<LoginResponse>('/auth/login', credentials)
          const { token, refreshToken, email, firstName, lastName, role } = response.data.data
          
          localStorage.setItem('token', token)
          localStorage.setItem('refreshToken', refreshToken)
          
          set({
            user: { id: 1, email, firstName, lastName, role },
            token,
            isAuthenticated: true,
            isLoading: false,
          })
        } catch (error) {
          set({ isLoading: false })
          throw error
        }
      },
      
      register: async (data: RegisterRequest) => {
        set({ isLoading: true })
        try {
          await api.post('/auth/register', data)
          set({ isLoading: false })
        } catch (error) {
          set({ isLoading: false })
          throw error
        }
      },
      
      logout: () => {
        localStorage.removeItem('token')
        localStorage.removeItem('refreshToken')
        set({
          user: null,
          token: null,
          isAuthenticated: false,
        })
      },
      
      refreshToken: async () => {
        const refreshToken = localStorage.getItem('refreshToken')
        if (!refreshToken) {
          throw new Error('No refresh token available')
        }
        
        try {
          const response = await api.post<LoginResponse>('/auth/refresh', refreshToken)
          const { token: newToken, refreshToken: newRefreshToken } = response.data.data
          
          localStorage.setItem('token', newToken)
          localStorage.setItem('refreshToken', newRefreshToken)
          
          set({ token: newToken })
        } catch (error) {
          set({ user: null, token: null, isAuthenticated: false })
          throw error
        }
      },
    }),
    {
      name: 'auth-storage',
      storage: createJSONStorage(() => localStorage),
      partialize: (state) => ({
        user: state.user,
        token: state.token,
        isAuthenticated: state.isAuthenticated,
      }),
    }
  )
)
