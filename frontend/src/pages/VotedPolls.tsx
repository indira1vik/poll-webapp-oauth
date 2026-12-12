import { useEffect, useState } from 'react'
import { getVotedPolls, type Poll } from '../api/polls'
import PollCard from '../components/PollCard'

export default function VotedPolls() {
  const [polls, setPolls] = useState<Poll[]>([])

  useEffect(() => {
    getVotedPolls().then(setPolls)
  }, [])

  return (
    <div className="space-y-3">
      <h2 className="text-xl font-semibold">Polls I voted on</h2>
      {polls.length === 0 && <p>You haven't voted on any polls yet.</p>}
      {polls.map((poll) => (
        <PollCard key={poll.id} poll={poll} />
      ))}
    </div>
  )
}