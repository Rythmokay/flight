import client from './client'

export const userApi = {
  me: () => client.get('/users/me').then((r) => r.data),
  update: (payload) => client.put('/users/me', payload).then((r) => r.data),
  changePassword: (payload) => client.put('/users/me/password', payload),
}
