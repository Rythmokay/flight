import type { AuthResponse, RegisterRequest } from '../types/user'
import client from './client'

export const authApi = {
  async login(identifier: string, password: string): Promise<AuthResponse> {
    const response = await client.post<AuthResponse>('/auth/login', { identifier, password })
    return response.data
  },

  async register(request: RegisterRequest): Promise<AuthResponse> {
    const response = await client.post<AuthResponse>('/auth/register', request)
    return response.data
  },
}
