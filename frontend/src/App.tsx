import { useState } from 'react'
import Login from './Login'
import ChatView from './ChatView'

export default function App() {
  const [username, setUsername] = useState<string | null>(
      () => sessionStorage.getItem('username'),
  )

  const join = (name: string) => {
    sessionStorage.setItem('username', name)
    setUsername(name)
  }

  const leave = () => {
    sessionStorage.removeItem('username')
    setUsername(null)
  }

  return username ? (
      <ChatView username={username} onLeave={leave} />
  ) : (
      <Login onJoin={join} />
  )
}