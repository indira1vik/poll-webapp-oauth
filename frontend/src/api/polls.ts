import axios from 'axios'

export type Poll = {
  id: number
  question: string
  closesAt: string | null
  closed: boolean
  creatorId: number
}

export async function getMyPolls(): Promise<Poll[]> {
  const res = await axios.get<Poll[]>('/api/polls/mine')
  return res.data
}

export async function getVotedPolls(): Promise<Poll[]> {
  const res = await axios.get<Poll[]>('/api/polls/voted')
  return res.data
}

export type CreatePollInput = {
  question: string
  options: string[]
  closesAt: string | null
}

export async function createPoll(input: CreatePollInput): Promise<Poll> {
  const res = await axios.post<Poll>('/api/polls', input)
  return res.data
}

export type Result = { 
    optionId: number; 
    text: string; 
    votes: number
}

export async function getPoll(id: number): Promise<Poll> {
  const res = await axios.get<Poll>(`/api/polls/${id}`)
  return res.data
}

export async function getResults(id: number): Promise<Result[]> {
  const res = await axios.get<Result[]>(`/api/polls/${id}/results`)
  return res.data
}

export async function vote(pollId: number, optionId: number): Promise<void> {
  await axios.post(`/api/polls/${pollId}/votes`, { optionId })
}

export async function getAllPolls(): Promise<Poll[]> {
  const res = await axios.get<Poll[]>('/api/polls')
  return res.data
}

export async function deletePoll(id: number): Promise<void> {
  await axios.delete(`/api/polls/${id}`)
}

export async function updatePoll(
  id: number,
  input: { question: string; newOptions: string[] },
): Promise<Poll> {
  const res = await axios.put<Poll>(`/api/polls/${id}`, input)
  return res.data
}