import { useEffect, useState } from 'react'
import { getMyPolls, type Poll } from '../api/polls'
import PollCard from '../components/PollCard'

export default function MyPolls() {
  const [polls, setPolls] = useState<Poll[]>([])

  useEffect(() => {
    getMyPolls().then(setPolls)
  }, [])

  return (
    <div className="space-y-3">
      <h2 className="text-xl font-semibold">My polls</h2>
      {polls.length === 0 && <p>No polls yet.</p>}
      {polls.map((poll) => (
        <PollCard key={poll.id} poll={poll} />
      ))}
    </div>
  )
}