import { useEffect, useState } from 'react'
import { getAllPolls, type Poll } from '../api/polls'
import PollCard from '../components/PollCard'

export default function PollList() {
  const [polls, setPolls] = useState<Poll[]>([])

  useEffect(() => {
    getAllPolls().then(setPolls)
  }, [])

  return (
    <div className="space-y-3">
      <h2 className="text-xl font-semibold">All polls</h2>
      {polls.length === 0 && <p>No polls yet.</p>}
      {polls.map((poll) => (
        <PollCard key={poll.id} poll={poll} />
      ))}
    </div>
  )
}