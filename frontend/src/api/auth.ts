import axios from 'axios'

export type User = { id: number; name: string; email: string }

export async function getMe(): Promise<User> {
  const res = await axios.get<User>('/api/me')
  return res.data
}

export async function logout(): Promise<void> {
  await axios.post('/api/logout')
}