import { useCallback, useEffect, useRef, useState } from 'react'
import type { Message } from './types'

const HTTP_URL = 'http://localhost:8080'
const WS_URL = 'ws://localhost:8080/ws'

export type Status = 'connecting' | 'open' | 'reconnecting'

const keyOf = (m: Message) => `${m.timestampMs}|${m.sender}|${m.text}`

function merge(a: Message[], b: Message[]): Message[] {
    const seen = new Map<string, Message>()
    for (const m of [...a, ...b]) seen.set(keyOf(m), m)
    return [...seen.values()].sort((x, y) => x.timestampMs - y.timestampMs)
}

export function useChat(username: string | null) {
    const [messages, setMessages] = useState<Message[]>([])
    const [status, setStatus] = useState<Status>('connecting')
    const socketRef = useRef<WebSocket | null>(null)

    useEffect(() => {
        if (!username) return

        let stopped = false
        let attempt = 0
        let timer: number | undefined

        const loadHistory = async () => {
            try {
                const res = await fetch(`${HTTP_URL}/history?limit=50`)
                const history: Message[] = await res.json()
                if (!stopped) setMessages(prev => merge(history, prev))
            } catch (e) {
                console.error('Could not load history', e)
            }
        }

        const connect = () => {
            setStatus(attempt === 0 ? 'connecting' : 'reconnecting')
            const ws = new WebSocket(WS_URL)
            socketRef.current = ws

            ws.onopen = () => {
                attempt = 0
                setStatus('open')
                loadHistory()
            }

            ws.onmessage = e => {
                const msg: Message = JSON.parse(e.data)
                setMessages(prev => merge(prev, [msg]))
            }

            ws.onclose = () => {
                if (stopped) return
                setStatus('reconnecting')
                const delay = Math.min(1000 * 2 ** attempt, 10000)
                attempt++
                timer = window.setTimeout(connect, delay)
            }
        }

        connect()

        return () => {
            stopped = true
            window.clearTimeout(timer)
            socketRef.current?.close()
        }
    }, [username])

    const send = useCallback(
        (text: string): boolean => {
            const ws = socketRef.current
            if (!username || !text.trim() || ws?.readyState !== WebSocket.OPEN) return false
            ws.send(JSON.stringify({ sender: username, text }))
            return true
        },
        [username],
    )

    return { messages, status, send }
}