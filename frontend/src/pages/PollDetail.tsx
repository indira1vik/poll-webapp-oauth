import { useEffect, useState } from 'react'
import { Link, useNavigate, useOutletContext, useParams } from 'react-router-dom'
import { deletePoll, getPoll, getResults, vote, type Poll, type Result } from '../api/polls'
import type { User } from '../api/auth'
import { formatDate } from '../utils/date'

export default function PollDetail() {
  const { id } = useParams()
  const pollId = Number(id)

  const user = useOutletContext<User>()
  const navigate = useNavigate()

  const [poll, setPoll] = useState<Poll | null>(null)
  const [results, setResults] = useState<Result[]>([])
  const [message, setMessage] = useState('')
  const [notFound, setNotFound] = useState(false)

  useEffect(() => {
    getPoll(pollId).then(setPoll).catch(() => setNotFound(true))

    const load = () => getResults(pollId).then(setResults)
    load()
    const timer = setInterval(load, 3000)
    return () => clearInterval(timer)
  }, [pollId])

  async function handleVote(optionId: number) {
    setMessage('')
    try {
      await vote(pollId, optionId)
      setResults(await getResults(pollId))
      setMessage('Vote recorded.')
    } catch {
      setMessage('Could not vote. You may have already voted, or the poll is closed.')
    }
  }

  async function handleDelete() {
    if (!window.confirm('Delete this poll?')) return
    try {
      await deletePoll(pollId)
      navigate('/mine')
    } catch {
      setMessage('Could not delete the poll.')
    }
  }

  if (notFound) return <p>Poll not found.</p>
  if (poll === null) return <p>Loading...</p>

  const total = results.reduce((sum, r) => sum + r.votes, 0)

  return (
    <div className="max-w-xl space-y-3">
      <h2 className="text-xl font-semibold">{poll.question}</h2>
      {poll.closesAt && <p className="text-sm">Closes {formatDate(poll.closesAt)}</p>}

      {poll.creatorId === user.id && (
        <div className="flex gap-2">
          <Link className="bg-panel px-3 py-1 text-white" to={`/polls/${pollId}/edit`}>
            Edit poll
          </Link>
          <button className="bg-panel px-3 py-1 text-white" onClick={handleDelete}>
            Delete poll
          </button>
        </div>
      )}

      {results.map((r) => {
        const percent = total === 0 ? 0 : (r.votes / total) * 100
        return (
          <div key={r.optionId} className="border border-line p-2">
            <div className="flex items-center justify-between">
              <span>{r.text}</span>
              <span>{r.votes} votes</span>
            </div>
            <div className="mt-1 h-2 bg-line">
              <div className="h-2 bg-accent" style={{ width: `${percent}%` }} />
            </div>
            {!poll.closed && (
              <button
                className="mt-2 bg-panel px-3 py-1 text-white"
                onClick={() => handleVote(r.optionId)}
              >
                Vote
              </button>
            )}
          </div>
        )
      })}

      {message && <p>{message}</p>}
    </div>
  )
}