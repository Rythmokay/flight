import client from './client'

export const authApi = {
  login: (identifier, password) =>
    client.post('/auth/login', { identifier, password }).then((r) => r.data),
  register: (payload) => client.post('/auth/register', payload).then((r) => r.data),
}
