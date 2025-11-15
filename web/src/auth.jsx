import React, { createContext, useContext, useState, useEffect } from 'react'
import { api, getToken, setToken } from './api'

const AuthContext = createContext()

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const token = getToken()
    if (token) {
      // Simple decode to get user info (in real app, validate token)
      try {
        const payload = JSON.parse(atob(token.split('.')[1]))
        setUser({ id: payload.sub, role: payload.role, username: payload.username })
      } catch (e) {
        setToken(null)
      }
    }
    setLoading(false)
  }, [])

  const login = async (loginValue, password) => {
    const res = await api.login(loginValue, password)
    const payload = JSON.parse(atob(res.accessToken.split('.')[1]))
    setUser({ id: payload.sub, role: payload.role, username: payload.username })
    return res
  }

  const logout = () => {
    api.logout()
    setUser(null)
  }

  const register = async (email, username, password) => {
    await api.register(email, username, password)
    return login(email, password)
  }

  return (
    <AuthContext.Provider value={{ user, login, logout, register, loading }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)

export function LoginForm({ onSuccess }) {
  const [login, setLogin] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const { login: doLogin } = useAuth()

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      await doLogin(login, password)
      onSuccess?.()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <form onSubmit={handleSubmit} style={{maxWidth:300}}>
      <h3>Вход</h3>
      {error && <div style={{color:'red',marginBottom:8}}>{error}</div>}
      <div style={{marginBottom:8}}>
        <input 
          placeholder="Email или username" 
          value={login} 
          onChange={e=>setLogin(e.target.value)}
          required
        />
      </div>
      <div style={{marginBottom:8}}>
        <input 
          type="password" 
          placeholder="Пароль" 
          value={password} 
          onChange={e=>setPassword(e.target.value)}
          required
        />
      </div>
      <button type="submit">Войти</button>
    </form>
  )
}

export function RegisterForm({ onSuccess }) {
  const [email, setEmail] = useState('')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const { register: doRegister } = useAuth()

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      await doRegister(email, username, password)
      onSuccess?.()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <form onSubmit={handleSubmit} style={{maxWidth:300}}>
      <h3>Регистрация</h3>
      {error && <div style={{color:'red',marginBottom:8}}>{error}</div>}
      <div style={{marginBottom:8}}>
        <input 
          type="email" 
          placeholder="Email" 
          value={email} 
          onChange={e=>setEmail(e.target.value)}
          required
        />
      </div>
      <div style={{marginBottom:8}}>
        <input 
          placeholder="Username" 
          value={username} 
          onChange={e=>setUsername(e.target.value)}
          required
        />
      </div>
      <div style={{marginBottom:8}}>
        <input 
          type="password" 
          placeholder="Пароль" 
          value={password} 
          onChange={e=>setPassword(e.target.value)}
          required
        />
      </div>
      <button type="submit">Зарегистрироваться</button>
    </form>
  )
}




