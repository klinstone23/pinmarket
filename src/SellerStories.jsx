import { useEffect, useMemo, useState } from 'react'
import { Plus, X, Trash2, ChevronLeft, ChevronRight, Heart, Eye, Send, LoaderCircle, Play } from 'lucide-react'
import { api } from './api.js'
import './SellerStories.css'

const STORY_DURATION = 5000
const MAX_IMAGE_SIZE = 5 * 1024 * 1024
const MAX_VIDEO_SIZE = 50 * 1024 * 1024

const TEXT_STORY_STYLES = [
  { id: 'ocean', label: 'Ocean' },
  { id: 'sunset', label: 'Sunset' },
  { id: 'violet', label: 'Violet' },
  { id: 'forest', label: 'Forest' },
  { id: 'rose', label: 'Rose' },
  { id: 'dark', label: 'Dark' }
]

function groupStories(stories) {
  const groups = new Map()
  for (const story of stories) {
    const key = String(story.sellerId)
    if (!groups.has(key)) groups.set(key, {
      sellerId: story.sellerId,
      sellerName: story.sellerName || 'Seller',
      official: Boolean(story.official),
      stories: []
    })
    groups.get(key).stories.push(story)
  }
  return [...groups.values()].map(group => ({
    ...group,
    stories: [...group.stories].sort(
      (a, b) => new Date(a.createdAt || 0) - new Date(b.createdAt || 0)
    )
  }))
}

function readImage(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result)
    reader.onerror = () => reject(new Error('Could not read this image. Try another one.'))
    reader.readAsDataURL(file)
  })
}

export default function SellerStories({ account, onReply }) {
  const [stories, setStories] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [draft, setDraft] = useState(null)
  const [caption, setCaption] = useState('')
  const [backgroundStyle, setBackgroundStyle] = useState('ocean')
  const [publishing, setPublishing] = useState(false)
  const [viewerOpen, setViewerOpen] = useState(false)
  const [viewerGroupIndex, setViewerGroupIndex] = useState(0)
  const [viewerStoryIndex, setViewerStoryIndex] = useState(0)
  const [actionBusy, setActionBusy] = useState(false)
  const [engagementOpen, setEngagementOpen] = useState(false)
  const [engagementType, setEngagementType] = useState('viewers')
  const [engagementUsers, setEngagementUsers] = useState([])
  const [engagementLoading, setEngagementLoading] = useState(false)
  const [engagementError, setEngagementError] = useState('')

  const sellerId = account?.id ? String(account.id) : ''
  const canPublishStory = account?.role === 'SELLER' || account?.role === 'SUPER_ADMIN' || Boolean(account?.seller)
  const groups = useMemo(() => groupStories(stories), [stories])
  const currentGroup = groups[viewerGroupIndex]
  const current = currentGroup?.stories[viewerStoryIndex]
  const isOwnStory = Boolean(current && String(current.sellerId) === sellerId)

  async function refreshStories(showLoader = false) {
    if (!sellerId) {
      setStories([])
      return
    }
    if (showLoader) setLoading(true)
    try {
      const result = await api('/stories')
      setStories(Array.isArray(result) ? result : [])
      setError('')
    } catch (err) {
      setError(err.message || 'Could not load Stories.')
    } finally {
      if (showLoader) setLoading(false)
    }
  }

  useEffect(() => {
    if (!sellerId) {
      setStories([])
      return
    }
    refreshStories(true)
    const timer = window.setInterval(() => refreshStories(false), 5 * 60 * 1000)
    const refreshOnFocus = () => {
      if (document.visibilityState === 'visible') refreshStories(false)
    }
    document.addEventListener('visibilitychange', refreshOnFocus)
    return () => {
      window.clearInterval(timer)
      document.removeEventListener('visibilitychange', refreshOnFocus)
    }
  }, [sellerId])

  useEffect(() => {
    if (!viewerOpen || !current?.id || engagementOpen) return

    if (!isOwnStory && !current.viewedByMe) {
      api(`/stories/${encodeURIComponent(current.id)}/views`, { method: 'POST' })
        .then(() => setStories(previous => previous.map(story =>
          story.id === current.id
            ? { ...story, viewedByMe: true, viewsCount: (story.viewsCount || 0) + 1 }
            : story
        )))
        .catch(err => console.warn('Could not record story view:', err))
    }

    if (current.contentType?.startsWith('video/')) return

    const timer = window.setTimeout(() => {
      moveStory(1)
    }, STORY_DURATION)

    return () => window.clearTimeout(timer)
  }, [viewerOpen, current?.id, current?.contentType, viewerGroupIndex, viewerStoryIndex, sellerId, engagementOpen])

  useEffect(() => {
    const preview = draft?.preview
    return () => {
      if (preview?.startsWith('blob:')) URL.revokeObjectURL(preview)
    }
  }, [draft?.preview])

  async function upload(event) {
    const file = event.target.files?.[0]
    event.target.value = ''
    if (!file || !sellerId) return

    const isImage = ['image/jpeg', 'image/png', 'image/webp'].includes(file.type)
    const isMp4 = file.type === 'video/mp4' || file.name.toLowerCase().endsWith('.mp4')

    if (!isImage && !isMp4) {
      setError('Choose a JPEG, PNG, WebP image or MP4 video.')
      return
    }
    if (isImage && file.size > MAX_IMAGE_SIZE) {
      setError('Choose an image no larger than 5 MB.')
      return
    }
    if (isMp4 && file.size > MAX_VIDEO_SIZE) {
      setError('Choose an MP4 video no larger than 50 MB.')
      return
    }

    try {
      const preview = isMp4 ? URL.createObjectURL(file) : await readImage(file)
      setDraft({ file, preview, isVideo: isMp4, kind: isMp4 ? 'video' : 'image' })
      setCaption('')
      setError('')
    } catch (err) {
      setError(err.message)
    }
  }

  function startTextStory() {
    setDraft({ kind: 'text', file: null, preview: null, isVideo: false })
    setCaption('')
    setBackgroundStyle('ocean')
    setError('')
  }

  async function publishStory() {
    const text = caption.trim()
    if (!text) {
      setError(draft?.kind === 'text'
        ? 'Write your Story message before publishing.'
        : 'Write a caption before publishing your Story.')
      return
    }
    if (!draft || !canPublishStory) return

    setPublishing(true)
    setError('')

    try {
      if (draft.kind === 'text') {
        await api('/stories/text', {
          method: 'POST',
          body: { text, backgroundStyle }
        })
      } else {
        if (!draft.file) return
        const form = new FormData()
        form.append('image', draft.file)
        form.append('caption', text)
        await api('/stories', { method: 'POST', body: form })
      }

      setDraft(null)
      setCaption('')
      await refreshStories(false)
    } catch (err) {
      setError(err.message || 'Story publishing failed.')
    } finally {
      setPublishing(false)
    }
  }

  function openGroup(index) {
    setViewerGroupIndex(index)
    setViewerStoryIndex(0)
    setViewerOpen(true)
  }

  function moveStory(direction) {
    if (!currentGroup) return
    const next = viewerStoryIndex + direction

    if (next < 0) {
      if (viewerGroupIndex > 0) {
        const previousGroup = groups[viewerGroupIndex - 1]
        setViewerGroupIndex(viewerGroupIndex - 1)
        setViewerStoryIndex(previousGroup.stories.length - 1)
      }
      return
    }

    if (next >= currentGroup.stories.length) {
      if (viewerGroupIndex < groups.length - 1) {
        setViewerGroupIndex(viewerGroupIndex + 1)
        setViewerStoryIndex(0)
      } else {
        setViewerOpen(false)
      }
      return
    }

    setViewerStoryIndex(next)
  }

  async function toggleLike() {
    if (!current || isOwnStory || actionBusy) return
    setActionBusy(true)
    try {
      await api(`/stories/${encodeURIComponent(current.id)}/likes`, { method: 'POST' })
      await refreshStories(false)
    } catch (err) {
      setError(err.message || 'Could not update your like.')
    } finally {
      setActionBusy(false)
    }
  }

  async function openEngagement(type) {
    if (!current || !isOwnStory) return
    setEngagementType(type)
    setEngagementOpen(true)
    setEngagementUsers([])
    setEngagementError('')
    setEngagementLoading(true)
    try {
      const result = await api(
        `/stories/${encodeURIComponent(current.id)}/${type}`
      )
      setEngagementUsers(Array.isArray(result) ? result : [])
    } catch (err) {
      setEngagementError(err.message || 'Could not load this list.')
    } finally {
      setEngagementLoading(false)
    }
  }

  async function removeStory() {
    if (!current || !isOwnStory || actionBusy) return
    if (!window.confirm('Delete this Story?')) return

    setActionBusy(true)
    try {
      await api(`/stories/${encodeURIComponent(current.id)}`, { method: 'DELETE' })
      setViewerOpen(false)
      await refreshStories(false)
    } catch (err) {
      setError(err.message || 'Could not delete this Story.')
    } finally {
      setActionBusy(false)
    }
  }

  const remainingHours = current?.expiresAt
    ? Math.max(0, Math.ceil((new Date(current.expiresAt).getTime() - Date.now()) / 3600000))
    : 0

  return <section className="seller-stories">
    <div className="stories-heading">
      <div>
        <span className="eyebrow">PINMARKET STORIES</span>
        <h2>Fresh from the shops</h2>
      </div>
      {canPublishStory && <div className="story-publish-actions">
        <button type="button" className="story-text-add" onClick={startTextStory}>
          Write text
        </button>
        <label className="story-add story-photo-add">
          <Plus size={16}/> Publish photo
          <input id="seller-story-upload" type="file" accept="image/jpeg,image/png,image/webp" onChange={upload}/>
        </label>
        <label className="story-add story-video-add">
          <Play size={16}/> Publish video
          <input id="seller-story-video-upload" type="file" accept="video/mp4" onChange={upload}/>
        </label>
      </div>}
    </div>

    {error && <div className="stories-error" role="alert">
      {error}
      <button onClick={() => setError('')} aria-label="Dismiss error"><X size={15}/></button>
    </div>}

    {draft && <div className="story-draft">
      {draft.kind === 'text' ? <>
        <div className={`story-text-preview story-bg-${backgroundStyle}`}>
          {caption.trim() || 'Your Story message will appear here'}
        </div>
        <div className="story-style-picker" aria-label="Choose Story background">
          {TEXT_STORY_STYLES.map(style => <button
            key={style.id}
            type="button"
            className={`story-style-choice story-bg-${style.id}${backgroundStyle === style.id ? ' selected' : ''}`}
            aria-label={`${style.label} background`}
            aria-pressed={backgroundStyle === style.id}
            onClick={() => setBackgroundStyle(style.id)}
          />)}
        </div>
      </> : <div className="story-draft-preview">
        {draft.isVideo
          ? <video src={draft.preview} controls playsInline preload="metadata"
              aria-label="Story video preview"/>
          : <img src={draft.preview} alt="Story preview"/>}
      </div>}
      <textarea value={caption}
        onChange={event => setCaption(event.target.value)}
        placeholder={draft.kind === 'text'
          ? 'Write your Story message...'
          : 'Write a caption for your story...'}
        maxLength={300}/>
      <div className="story-caption-count">{caption.length}/300</div>
      <div className="story-draft-actions">
        <button disabled={publishing} onClick={() => { setDraft(null); setCaption('') }}>
          Cancel
        </button>
        <button disabled={publishing} onClick={publishStory}>
          {publishing
            ? <><LoaderCircle size={15} className="story-spin"/> Publishing...</>
            : 'Publish Story'}
        </button>
      </div>
    </div>}

    <div className="stories-row">
      {canPublishStory && <label className="story-bubble story-own-add">
        <span className="story-avatar"><Plus/></span>
        <small>Your story</small>
        <input type="file" accept="image/jpeg,image/png,image/webp,video/mp4" onChange={upload}/>
      </label>}

      {groups.map((group, index) => <button
        className="story-bubble" key={group.sellerId}
        onClick={() => openGroup(index)}>
        <span className={`story-avatar has-story${
          group.stories.every(story =>
            story.viewedByMe || String(story.sellerId) === sellerId
          ) ? ' story-seen' : ''
        }`}>
          {group.stories[group.stories.length - 1]?.contentType?.startsWith('video/')
            ? <span className="story-avatar-play"><Play size={20} fill="currentColor"/></span>
            : group.stories[group.stories.length - 1]?.contentType === 'text/plain'
              ? <span className={`story-avatar-text story-bg-${group.stories[group.stories.length - 1]?.backgroundStyle || 'ocean'}`}>Aa</span>
              : <img src={group.stories[group.stories.length - 1]?.mediaUrl} alt=""/>}
        </span>
        <small>{group.sellerName}{group.official && <span className="story-official-badge">Official</span>}</small>
      </button>)}

      {!groups.length && !loading && <p className="stories-empty">
        {sellerId ? 'Seller Stories will appear here.' : 'Sign in to see Stories from the shops.'}
      </p>}
      {loading && !groups.length && <p className="stories-empty">Loading Stories...</p>}
    </div>

    <p className="social-preview-note">
      Stories disappear automatically after 24 hours. New Stories and their likes and views are saved to your PinMarket account.
    </p>

    {viewerOpen && current && <div className="story-viewer" onClick={() => setViewerOpen(false)}>
      <div className={`story-viewer-card${current.contentType?.startsWith('video/') ? ' has-video' : ''}${current.contentType === 'text/plain' ? ' has-text' : ''}`}
        onClick={event => event.stopPropagation()}>
        <div className="story-progress-list">
          {currentGroup.stories.map((story, index) => <span
            className="story-progress-track" key={story.id}>
            <span
              className={`story-progress-fill${
                index < viewerStoryIndex ? ' is-complete' : ''
              }${index === viewerStoryIndex ? ' is-active' : ''}`}
              key={`${story.id}-${viewerStoryIndex}`}
            />
          </span>)}
        </div>

        <div className="story-viewer-top">
          <div className="story-viewer-name">
            {currentGroup.sellerName}
            {currentGroup.official && <span className="story-official-badge">Official</span>}
          </div>
          <button className="story-close" onClick={() => setViewerOpen(false)}
            aria-label="Close Stories"><X/></button>
        </div>

        {current.contentType === 'text/plain'
          ? <div className={`story-viewer-text story-bg-${current.backgroundStyle || 'ocean'}`}>
              {current.caption}
            </div>
          : current.contentType?.startsWith('video/')
            ? <video
                className="story-viewer-image story-viewer-video"
                src={current.mediaUrl}
                autoPlay
                playsInline
                controls
                preload="metadata"
                onEnded={() => moveStory(1)}
                aria-label={current.caption || 'Seller Story video'}
              />
            : <img className="story-viewer-image" src={current.mediaUrl}
                alt={current.caption || 'Seller Story'}/>}

        <div className="story-tap-zone story-tap-previous"
          onClick={() => moveStory(-1)} aria-label="Previous Story"/>
        <div className="story-tap-zone story-tap-next"
          onClick={() => moveStory(1)} aria-label="Next Story"/>

        {current.caption && current.contentType !== 'text/plain' &&
          <div className="story-viewer-caption">{current.caption}</div>}

        <div className="story-viewer-footer">
          <span>{remainingHours}h left</span>
          {isOwnStory ? <>
            <button onClick={() => openEngagement('likes')} aria-label="See who liked this Story">
              <Heart size={15}/> {current.likesCount || 0} likes
            </button>
            <button onClick={() => openEngagement('viewers')} aria-label="See who viewed this Story">
              <Eye size={15}/> {current.viewsCount || 0} views
            </button>
            <button disabled={actionBusy} onClick={removeStory}>
              <Trash2 size={16}/> Delete
            </button>
          </> : <>
            <button disabled={actionBusy}
              className={current.likedByMe ? 'story-liked' : ''}
              onClick={toggleLike}>
              <Heart size={16} fill={current.likedByMe ? 'currentColor' : 'none'}/>
              {current.likedByMe ? 'Liked' : 'Like'} · {current.likesCount || 0}
            </button>
            <button onClick={() => { setViewerOpen(false); onReply?.(current) }}>
              <Send size={15}/> Reply
            </button>
          </>}
        </div>

        {engagementOpen && <div className="story-engagement-panel">
          <div className="story-engagement-heading">
            <div>
              <strong>{engagementType === 'viewers' ? 'Story viewers' : 'People who liked'}</strong>
              <small>{engagementUsers.length} {engagementType === 'viewers' ? 'viewers' : 'likes'}</small>
            </div>
            <button onClick={() => setEngagementOpen(false)} aria-label="Close list">
              <X size={19}/>
            </button>
          </div>

          {engagementLoading && <p className="story-engagement-empty">Loading...</p>}
          {!engagementLoading && engagementError && (
            <p className="story-engagement-error">{engagementError}</p>
          )}
          {!engagementLoading && !engagementError && engagementUsers.length === 0 && (
            <p className="story-engagement-empty">
              {engagementType === 'viewers'
                ? 'No one has viewed this Story yet.'
                : 'No one has liked this Story yet.'}
            </p>
          )}

          {!engagementLoading && !engagementError && engagementUsers.map(person => (
            <div className="story-engagement-person" key={person.id}>
              {person.avatarUrl
                ? <img src={person.avatarUrl} alt="" />
                : <span className="story-engagement-initial">
                    {(person.shopName || person.name || '?').slice(0, 1).toUpperCase()}
                  </span>}
              <span className="story-engagement-person-info">
                <strong>{person.shopName || person.name || 'PinMarket user'}</strong>
                {person.shopName && <small>{person.name}</small>}
              </span>
            </div>
          ))}
        </div>}

        <div className="story-viewer-nav">
          <button disabled={viewerStoryIndex === 0 && viewerGroupIndex === 0}
            onClick={() => moveStory(-1)} aria-label="Previous Story"><ChevronLeft/></button>
          <button onClick={() => moveStory(1)} aria-label="Next Story"><ChevronRight/></button>
        </div>
      </div>
    </div>}
  </section>
}
