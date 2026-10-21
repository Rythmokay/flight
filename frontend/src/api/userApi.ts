import type { ChangePasswordRequest, UpdateProfileRequest, UserProfile } from '../types/user'
import client from './client'

export const userApi = {
  async me(): Promise<UserProfile> {
    const response = await client.get<UserProfile>('/users/me')
    return response.data
  },

  async update(request: UpdateProfileRequest): Promise<UserProfile> {
    const response = await client.put<UserProfile>('/users/me', request)
    return response.data
  },

  async changePassword(request: ChangePasswordRequest): Promise<void> {
    await client.put('/users/me/password', request)
  },
}
