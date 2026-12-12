import { useEffect, useState } from 'react'
import { useNavigate, useOutletContext, useParams } from 'react-router-dom'
import { getPoll, getResults, updatePoll, type Result } from '../api/polls'
import type { User } from '../api/auth'

const MAX_OPTIONS = 6

export default function EditPoll() {
  const { id } = useParams()
  const pollId = Number(id)
  const user = useOutletContext<User>()
  const navigate = useNavigate()

  const [question, setQuestion] = useState('')
  const [existing, setExisting] = useState<Result[]>([])
  const [newOptions, setNewOptions] = useState<string[]>([])
  const [creatorId, setCreatorId] = useState<number | null>(null)
  const [error, setError] = useState('')

  useEffect(() => {
    getPoll(pollId).then((poll) => {
      setQuestion(poll.question)
      setCreatorId(poll.creatorId)
    })
    getResults(pollId).then(setExisting)
  }, [pollId])

  function changeNewOption(index: number, value: string) {
    setNewOptions(newOptions.map((o, i) => (i === index ? value : o)))
  }

  function addNewOption() {
    if (existing.length + newOptions.length < MAX_OPTIONS) {
      setNewOptions([...newOptions, ''])
    }
  }

  function removeNewOption(index: number) {
    setNewOptions(newOptions.filter((_, i) => i !== index))
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    setError('')
    try {
      await updatePoll(pollId, {
        question,
        newOptions: newOptions.filter((o) => o.trim() !== ''),
      })
      navigate(`/polls/${pollId}`)
    } catch {
      setError('Could not save. Check the fields and try again.')
    }
  }

  if (creatorId === null) return <p>Loading...</p>
  if (creatorId !== user.id) return <p>Only the creator can edit this poll.</p>

  const input = 'w-full border border-line bg-white p-2'
  const button = 'bg-panel px-3 py-2 text-white'
  const canAdd = existing.length + newOptions.length < MAX_OPTIONS

  return (
    <form onSubmit={handleSubmit} className="max-w-xl space-y-3">
      <h2 className="text-xl font-semibold">Edit poll</h2>

      <input
        className={input}
        value={question}
        onChange={(e) => setQuestion(e.target.value)}
      />

      <p className="text-sm">Existing options (can't be changed):</p>
      {existing.map((o) => (
        <div key={o.optionId} className="border border-line p-2">
          {o.text}
        </div>
      ))}

      {newOptions.map((option, i) => (
        <div key={i} className="flex gap-2">
          <input
            className={input}
            placeholder="New option"
            value={option}
            onChange={(e) => changeNewOption(i, e.target.value)}
          />
          <button type="button" className={button} onClick={() => removeNewOption(i)}>
            X
          </button>
        </div>
      ))}

      {canAdd && (
        <button type="button" className={button} onClick={addNewOption}>
          Add option
        </button>
      )}

      {error && <p>{error}</p>}

      <button type="submit" className="bg-accent px-4 py-2 text-white">
        Save
      </button>
    </form>
  )
}