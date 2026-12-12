import { useEffect, useState } from 'react'
import { Routes, Route } from 'react-router-dom'
import { getMe, type User } from './api/auth'
import Layout from './components/Layout'
import PollList from './pages/PollList'
import CreatePoll from './pages/CreatePoll'
import MyPolls from './pages/MyPolls'
import VotedPolls from './pages/VotedPolls'
import PollDetail from './pages/PollDetail'
import LoginPage from './pages/LoginPage'
import EditPoll from './pages/EditPoll'
import NotFound from './pages/NotFound'

export default function App() {
  // undefined = loading, null = logged out, object = logged in
  const [user, setUser] = useState<User | null | undefined>(undefined)

  useEffect(() => {
    getMe()
      .then(setUser)
      .catch(() => setUser(null))
  }, [])

  if (user === undefined) return <p className="p-4">Loading...</p>

  if (user === null) return <LoginPage />

  return (
    <Routes>
      <Route element={<Layout user={user} />}>
        <Route path="/" element={<PollList />} />
        <Route path="/create" element={<CreatePoll />} />
        <Route path="/mine" element={<MyPolls />} />
        <Route path="/polls/:id" element={<PollDetail />} />
        <Route path="/voted" element={<VotedPolls />} />
        <Route path="/polls/:id/edit" element={<EditPoll />} />
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  )
}