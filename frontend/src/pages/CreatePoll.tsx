import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { createPoll } from '../api/polls'

export default function CreatePoll() {
  const navigate = useNavigate()
  const [question, setQuestion] = useState('')
  const [options, setOptions] = useState(['', ''])
  const [closesAt, setClosesAt] = useState('')
  const [error, setError] = useState('')

  function changeOption(index: number, value: string) {
    setOptions(options.map((o, i) => (i === index ? value : o)))
  }

  function addOption() {
    if (options.length < 6) setOptions([...options, ''])
  }

  function removeOption(index: number) {
    if (options.length > 2) setOptions(options.filter((_, i) => i !== index))
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    setError('')
    try {
      await createPoll({
        question,
        options,
        closesAt: closesAt ? new Date(closesAt).toISOString() : null,
      })
      navigate('/mine')
    } catch {
      setError('Could not create the poll. Check the fields and try again.')
    }
  }

  const input = 'w-full border border-line bg-white p-2'
  const button = 'bg-panel px-3 py-2 text-white'

  return (
    <form onSubmit={handleSubmit} className="max-w-xl space-y-3">
      <h2 className="text-xl font-semibold">Create a poll</h2>

      <input
        className={input}
        placeholder="Question"
        value={question}
        onChange={(e) => setQuestion(e.target.value)}
      />

      {options.map((option, i) => (
        <div key={i} className="flex gap-2">
          <input
            className={input}
            placeholder={`Option ${i + 1}`}
            value={option}
            onChange={(e) => changeOption(i, e.target.value)}
          />
          <button type="button" className={button} onClick={() => removeOption(i)}>
            X
          </button>
        </div>
      ))}

      <button type="button" className={button} onClick={addOption}>
        Add option
      </button>

      <div>
        <label className="block text-sm">Closes at (optional)</label>
        <input
          type="datetime-local"
          className={input}
          value={closesAt}
          onChange={(e) => setClosesAt(e.target.value)}
        />
      </div>

      {error && <p>{error}</p>}

      <button type="submit" className="bg-accent px-4 py-2 text-white">
        Create poll
      </button>
    </form>
  )
}