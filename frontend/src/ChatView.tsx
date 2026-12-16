import { useEffect, useRef, useState } from 'react'
import { useChat } from './useChat'

interface Props {
    username: string
    onLeave: () => void
}

const formatTime = (ms: number) =>
    new Date(ms).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })

export default function ChatView({ username, onLeave }: Props) {
    const { messages, status, send } = useChat(username)
    const [text, setText] = useState('')
    const bottomRef = useRef<HTMLDivElement>(null)

    useEffect(() => {
        bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
    }, [messages.length])

    const submit = (e: React.FormEvent) => {
        e.preventDefault()
        if (send(text)) setText('')
    }

    return (
        <div className="chat">
            <header>
                <strong>Chat App</strong>
                <span className={`status ${status}`}>{status}</span>
                <span className="who">{username}</span>
                <button className="leave" onClick={onLeave}>
                    Leave
                </button>
            </header>

            <main>
                {messages.map(m => (
                    <div
                        key={`${m.timestampMs}|${m.sender}|${m.text}`}
                        className={`msg ${m.sender === username ? 'mine' : 'theirs'}`}
                    >
                        <div className="meta">
                            {m.sender} · {formatTime(m.timestampMs)}
                        </div>
                        <div className="bubble">{m.text}</div>
                    </div>
                ))}
                <div ref={bottomRef} />
            </main>

            <form className="composer" onSubmit={submit}>
                <input
                    autoFocus
                    maxLength={2000}
                    placeholder={status === 'open' ? 'Type a message' : 'Connecting...'}
                    disabled={status !== 'open'}
                    value={text}
                    onChange={e => setText(e.target.value)}
                />
                <button type="submit" disabled={status !== 'open' || !text.trim()}>
                    Send
                </button>
            </form>
        </div>
    )
}