import { Link } from 'react-router-dom'

export default function NotFound() {
  return (
    <div className="space-y-2">
      <h2 className="text-xl font-semibold">Page not found</h2>
      <Link to="/" className="underline">Back to all polls</Link>
    </div>
  )
}