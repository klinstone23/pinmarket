import { useCallback, useEffect, useState } from 'react'
import { MessageCircle, Send, ArrowLeft, RefreshCw } from 'lucide-react'
import { api } from './api.js'
import './Messages.css'

export default function Messages({ account, initialContact, initialStory, onClearContact }) {
  const [conversations, setConversations] = useState([])
  const [activeId, setActiveId] = useState(null)
  const [messages, setMessages] = useState([])
  const [draft, setDraft] = useState('')
  const [story, setStory] = useState(null)
  const [loading, setLoading] = useState(false)
  const [sending, setSending] = useState(false)
  const [starting, setStarting] = useState(false)
  const [error, setError] = useState('')

  const myId = account?.id ? String(account.id) : ''
  const active = conversations.find(item => item.id === activeId)

  const contact = active ? {
    id: active.contactId,
    name: active.contactName,
    shopName: active.contactShopName,
    role: active.contactRole
  } : initialContact

  const loadConversations = useCallback(async () => {
    const result = await api('/messages/conversations')
    setConversations(Array.isArray(result) ? result : [])
  }, [])

  useEffect(() => {
    if (!account?.id) {
      setConversations([])
      setActiveId(null)
      setMessages([])
      return
    }

    let cancelled = false

    api('/messages/conversations')
      .then(result => {
        if (!cancelled) setConversations(Array.isArray(result) ? result : [])
      })
      .catch(err => {
        if (!cancelled) setError(err.message || 'Could not load conversations.')
      })

    return () => { cancelled = true }
  }, [account?.id])

  useEffect(() => {
    if (!myId || !initialContact?.id) return

    const recipientId = String(initialContact.id)
    if (recipientId === myId) return

    let cancelled = false

    async function startConversation() {
      setStarting(true)
      setError('')
      setActiveId(null)
      setMessages([])
      setStory(initialStory || null)

      try {
        const conversation = await api('/messages/conversations', {
          method: 'POST',
          body: JSON.stringify({
            recipientId,
            storyId: initialStory?.id || null
          })
        })

        if (cancelled) return

        setConversations(current => [
          conversation,
          ...current.filter(item => item.id !== conversation.id)
        ])
        setActiveId(conversation.id)
        onClearContact?.()
      } catch (err) {
        if (!cancelled) setError(err.message || 'Could not open this conversation.')
      } finally {
        if (!cancelled) setStarting(false)
      }
    }

    startConversation()

    return () => { cancelled = true }
  }, [myId, initialContact?.id, initialStory?.id, onClearContact])

  const loadThread = useCallback(async (conversationId, quiet = false) => {
    if (!conversationId) return

    if (!quiet) setLoading(true)

    try {
      const result = await api(`/messages/conversations/${conversationId}/messages`)
      setMessages(Array.isArray(result) ? result : [])

      await api(`/messages/conversations/${conversationId}/read`, {
        method: 'PATCH'
      })

      setConversations(current => current.map(item =>
        item.id === conversationId ? { ...item, unreadCount: 0 } : item
      ))

      setError('')
    } catch (err) {
      setError(err.message || 'Could not load messages.')
    } finally {
      if (!quiet) setLoading(false)
    }
  }, [])

  useEffect(() => {
    if (!activeId) {
      setMessages([])
      return
    }

    let cancelled = false

    const refresh = async (quiet = false) => {
      if (!quiet) setLoading(true)

      try {
        const result = await api(`/messages/conversations/${activeId}/messages`)
        if (cancelled) return

        setMessages(Array.isArray(result) ? result : [])

        await api(`/messages/conversations/${activeId}/read`, {
          method: 'PATCH'
        })

        if (cancelled) return

        setConversations(current => current.map(item =>
          item.id === activeId ? { ...item, unreadCount: 0 } : item
        ))
        setError('')
      } catch (err) {
        if (!cancelled) setError(err.message || 'Could not load messages.')
      } finally {
        if (!cancelled && !quiet) setLoading(false)
      }
    }

    refresh()
    const timer = window.setInterval(() => refresh(true), 6000)

    return () => {
      cancelled = true
      window.clearInterval(timer)
    }
  }, [activeId])

  async function openConversation(item) {
    setActiveId(item.id)
    setStory(null)
    setMessages([])
    setError('')
    onClearContact?.()
  }

  async function send(event) {
    event.preventDefault()

    const body = draft.trim()
    if (!body || !activeId || sending) return

    setSending(true)
    setError('')

    try {
      const message = await api(`/messages/conversations/${activeId}/messages`, {
        method: 'POST',
        body: JSON.stringify({
          body,
          storyId: story?.id || null
        })
      })

      setMessages(current => [
        ...current.filter(item => item.id !== message.id),
        message
      ])

      setConversations(current => current.map(item =>
        item.id === activeId
          ? {
              ...item,
              lastMessage: message.body,
              lastMessageAt: message.createdAt,
              unreadCount: 0
            }
          : item
      ))

      setDraft('')
      setStory(null)
      onClearContact?.()
    } catch (err) {
      setError(err.message || 'Message could not be sent. Please try again.')
    } finally {
      setSending(false)
    }
  }

  if (!account) {
    return <main className="messages-page"><p>Please sign in to use Messages.</p></main>
  }

  return (
    <main className="messages-page">
      <header className="messages-heading">
        <div>
          <span className="eyebrow">PINMARKET PRIVATE CHAT</span>
          <h1>Messages</h1>
        </div>
        <MessageCircle size={25} />
      </header>

      {error && (
        <div className="messages-error" role="alert">
          <span>{error}</span>
          <button type="button" onClick={() => {
            setError('')
            if (activeId) loadThread(activeId)
            else loadConversations().catch(err => setError(err.message))
          }}>
            <RefreshCw size={14} /> Try again
          </button>
        </div>
      )}

      <div className="messages-layout">
        <aside className={`messages-list ${activeId || initialContact || starting ? 'messages-list-hidden' : ''}`}>
          <h2>Your conversations</h2>

          {conversations.map(item => (
            <button
              key={item.id}
              type="button"
              className={activeId === item.id ? 'message-contact active' : 'message-contact'}
              onClick={() => openConversation(item)}
            >
              <span className="message-avatar">
                {(item.contactShopName || item.contactName || '?').charAt(0).toUpperCase()}
              </span>
              <span>
                <strong>{item.contactShopName || item.contactName || 'PinMarket user'}</strong>
                <small>{item.lastMessage || 'Start a conversation'}</small>
              </span>
              {item.unreadCount > 0 && (
                <span className="message-unread">{item.unreadCount}</span>
              )}
            </button>
          ))}

          {!conversations.length && !starting && (
            <p className="messages-empty">
              No conversations yet. Visit a seller's shop to start a chat.
            </p>
          )}
        </aside>

        <section className={`message-thread ${activeId || initialContact || starting ? 'thread-visible' : ''}`}>
          {starting ? (
            <div className="thread-placeholder">
              <MessageCircle size={35} />
              <h2>Opening conversation…</h2>
              <p>Connecting you securely.</p>
            </div>
          ) : active || initialContact ? (
            <>
              <div className="thread-heading">
                <button
                  type="button"
                  className="thread-back"
                  aria-label="Back to conversations"
                  onClick={() => {
                    setActiveId(null)
                    setMessages([])
                    setStory(null)
                    onClearContact?.()
                  }}
                >
                  <ArrowLeft />
                </button>

                <span className="message-avatar">
                  {(contact?.shopName || contact?.name || '?').charAt(0).toUpperCase()}
                </span>

                <div>
                  <strong>{contact?.shopName || contact?.name || 'PinMarket user'}</strong>
                  <small>Private conversation</small>
                </div>
              </div>

              <div className="thread-messages">
                {loading && !messages.length && (
                  <p className="messages-empty">Loading messages…</p>
                )}

                {!loading && !messages.length && !story && (
                  <p className="messages-empty">No messages yet. Say hello!</p>
                )}

                {messages.map(message => (
                  <article
                    key={message.id}
                    className={String(message.senderId) === myId ? 'chat-message mine' : 'chat-message'}
                  >
                    {message.storyCaption && (
                      <small>Reply to Story: {message.storyCaption}</small>
                    )}
                    {message.body && <p>{message.body}</p>}
                    {message.attachments?.length > 0 && (
                      <small>
                        {message.attachments.length} image attachment(s) — attachment viewing will be added with protected access.
                      </small>
                    )}
                    <time>
                      {message.createdAt
                        ? new Date(message.createdAt).toLocaleString()
                        : ''}
                    </time>
                  </article>
                ))}

                {!active && story && (
                  <div className="story-reply-context">
                    Replying to {story.sellerName || contact?.shopName || contact?.name}'s Story:
                    {' '}{story.caption}
                  </div>
                )}
              </div>

              {story && (
                <div className="story-reply-context">
                  Replying to Story: {story.caption}
                </div>
              )}

              <form className="message-compose" onSubmit={send}>
                <input
                  value={draft}
                  onChange={event => setDraft(event.target.value)}
                  placeholder="Write a private message..."
                  maxLength={2000}
                  aria-label="Write a private message"
                />
                <button
                  type="submit"
                  disabled={!draft.trim() || sending || !activeId}
                  aria-label="Send message"
                >
                  <Send size={18} />
                </button>
              </form>
            </>
          ) : (
            <div className="thread-placeholder">
              <MessageCircle size={35} />
              <h2>Your messages</h2>
              <p>Choose a conversation or visit a seller's shop to start one.</p>
            </div>
          )}
        </section>
      </div>
    </main>
  )
}
