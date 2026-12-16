import { useState } from 'react'

interface Props {
    onJoin: (name: string) => void
}

export default function Login({ onJoin }: Props) {
    const [name, setName] = useState('')

    const submit = (e: React.FormEvent) => {
        e.preventDefault()
        const trimmed = name.trim()
        if (trimmed) onJoin(trimmed)
    }

    return (
        <div className="login">
            <form onSubmit={submit}>
                <h1>Chat App</h1>
                <input
                    autoFocus
                    maxLength={30}
                    placeholder="Pick a username"
                    value={name}
                    onChange={e => setName(e.target.value)}
                />
                <button type="submit" disabled={!name.trim()}>
                    Join
                </button>
            </form>
        </div>
    )
}