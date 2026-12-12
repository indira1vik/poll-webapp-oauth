import { Link } from 'react-router-dom'
import type { Poll } from '../api/polls'
import { formatDate } from '../utils/date'

export default function PollCard({ poll }: { poll: Poll }) {
  return (
    <Link to={`/polls/${poll.id}`} className="block border border-line p-3 hover:bg-white">
      <h3 className="font-semibold">{poll.question}</h3>
      <p className="text-sm">
        {poll.closed ? 'Closed' : 'Open'}
        {poll.closesAt && ` · closes ${formatDate(poll.closesAt)}`}
      </p>
    </Link>
  )
}