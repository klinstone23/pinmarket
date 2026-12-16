import { useEffect, useState } from 'react'
import { api } from './api.js'
import {
  BadgeCheck, Bell, CheckCircle2, ShieldCheck, Users,
  Clock3, LockKeyhole, Info
} from 'lucide-react'

const SUPER_ADMIN_EMAIL = 'nguhdjohkoffiemmanuel@gmail.com'
const TARGET_SUBSCRIBERS = 50

function PreviewNotice({ children }) {
  return (
    <div className="community-preview-notice">
      <Info size={17} />
      <span>{children}</span>
    </div>
  )
}

function SellerCommunity({ account, onSubscriberCount }) {
  const [tab, setTab] = useState('subscribers')
  const [subscribers, setSubscribers] = useState([])
  const [subscriberCount, setSubscriberCount] = useState(0)
  const [loadingSubscribers, setLoadingSubscribers] = useState(true)
  const [subscriberError, setSubscriberError] = useState('')

  useEffect(() => {
    if (account?.role !== 'SELLER') {
      setSubscribers([])
      setSubscriberCount(0)
      onSubscriberCount?.(0)
      setLoadingSubscribers(false)
      return undefined
    }

    let active = true
    setLoadingSubscribers(true)
    setSubscriberError('')

    api('/seller/subscribers')
      .then(result => {
        if (!active) return
        setSubscribers(Array.isArray(result.subscribers) ? result.subscribers : [])
        const count = Number(result.count || 0)
        setSubscriberCount(count)
        onSubscriberCount?.(count)
      })
      .catch(error => {
        if (active) setSubscriberError(error.message || 'Could not load subscribers.')
      })
      .finally(() => {
        if (active) setLoadingSubscribers(false)
      })

    return () => { active = false }
  }, [account?.id, account?.role, onSubscriberCount])

  return (
    <section className="seller-section community-section">
      <div className="section-title">
        <div>
          <span className="eyebrow"><Users size={14}/> YOUR COMMUNITY</span>
          <h2>My Subscribers</h2>
        </div>
        <span className="community-preview-label">Live data</span>
      </div>

      <div className="community-tabs">
        <button
          className={tab === 'subscribers' ? 'active' : ''}
          onClick={() => setTab('subscribers')}
        >
          <Users size={15}/> Subscribers
        </button>
        <button
          className={tab === 'badge' ? 'active' : ''}
          onClick={() => setTab('badge')}
        >
          <BadgeCheck size={15}/> Blue badge
        </button>
      </div>

      {tab === 'subscribers' ? (
        <>
          <div className="community-stat-grid">
            <div className="community-stat-card">
              <span>Real subscriber count</span>
              <strong>{loadingSubscribers ? 'Loading…' : subscriberCount}</strong>
              <Users size={20}/>
            </div>
            <div className="community-stat-card">
              <span>Verification target</span>
              <strong>{TARGET_SUBSCRIBERS} subscribers</strong>
              <BadgeCheck size={20}/>
            </div>
          </div>

          <div className="community-milestone">
            <div className="community-milestone-icon"><BadgeCheck size={25}/></div>
            <div>
              <span className="eyebrow">VERIFICATION MILESTONE</span>
              <h3>{subscriberCount >= TARGET_SUBSCRIBERS
                ? 'You have reached 50 subscribers'
                : `Reach ${TARGET_SUBSCRIBERS} subscribers`}</h3>
              <p>
                {subscriberCount >= TARGET_SUBSCRIBERS
                  ? 'Your shop has reached the subscriber milestone and is eligible for verification review.'
                  : `You need ${TARGET_SUBSCRIBERS - subscriberCount} more subscribers to reach the verification milestone.`}
                {' '}Reaching the target does not automatically grant a badge.
              </p>
            </div>
          </div>

          <div className="community-list-heading">
            <h3>People following your shop</h3>
            <span>{subscriberCount} subscribers</span>
          </div>

          {loadingSubscribers ? (
            <div className="community-empty">
              <Users size={27}/>
              <strong>Loading your subscribers…</strong>
            </div>
          ) : subscriberError ? (
            <div className="community-empty">
              <Info size={27}/>
              <strong>Could not load subscribers</strong>
              <p>{subscriberError}</p>
            </div>
          ) : subscribers.length ? (
            <div className="community-subscriber-list">
              {subscribers.map(subscriber => (
                <div className="community-subscriber-row" key={subscriber.id}>
                  <span className="community-subscriber-avatar">
                    {(subscriber.name || 'C').charAt(0).toUpperCase()}
                  </span>
                  <div className="community-subscriber-info">
                    <strong>{subscriber.name}</strong>
                    <span>{subscriber.role === 'SELLER' ? 'Seller' : 'Customer'}</span>
                  </div>
                  <time>
                    {subscriber.followedAt
                      ? new Date(subscriber.followedAt).toLocaleDateString()
                      : 'Following'}
                  </time>
                </div>
              ))}
            </div>
          ) : (
            <div className="community-empty">
              <Users size={27}/>
              <strong>You do not have subscribers yet</strong>
              <p>Customers and sellers who follow your shop will appear here.</p>
            </div>
          )}
        </>
      ) : (
        <div className="community-badge-panel">
          <div className="community-blue-badge"><BadgeCheck size={28}/></div>
          <div>
            <span className="eyebrow">PINMARKET VERIFIED SELLER</span>
            <h3>Earn your blue badge</h3>
            <p>
              The requirement is 50 subscribers. Reaching the target makes
              your shop eligible for review; it does not automatically
              grant verification.
            </p>
          </div>
          <div className="community-review-state">
            <Clock3 size={18}/>
            <span>Verification status is not yet connected.</span>
          </div>
          <PreviewNotice>
            Subscriber counts are now loaded from the database. Badge requests
            and approval still require a separate backend feature.
          </PreviewNotice>
        </div>
      )}
    </section>
  )
}

function SuperAdminBadgeRequests({ account }) {
  const isSuperAdmin =
    account?.email?.toLowerCase() === SUPER_ADMIN_EMAIL.toLowerCase()

  if (!isSuperAdmin) {
    return (
      <section className="seller-section community-section">
        <div className="community-restricted">
          <LockKeyhole size={22}/>
          <div>
            <strong>Super Admin access only</strong>
            <p>This badge-review area is reserved for the designated Super Admin account.</p>
          </div>
        </div>
      </section>
    )
  }

  return (
    <section className="seller-section community-section">
      <div className="section-title">
        <div>
          <span className="eyebrow"><ShieldCheck size={14}/> SELLER VERIFICATION</span>
          <h2>Badge Requests</h2>
        </div>
        <span className="community-preview-label">Frontend preview</span>
      </div>

      <div className="community-admin-banner">
        <div className="community-admin-icon"><Bell size={22}/></div>
        <div>
          <h3>50-subscriber verification requests</h3>
          <p>
            Eligible sellers will appear here when they reach 50 real
            subscribers and submit a verification request.
          </p>
        </div>
      </div>

      <div className="community-empty">
        <CheckCircle2 size={27}/>
        <strong>No live badge requests available</strong>
        <p>
          The request queue, seller evidence, approval and rejection actions
          will become functional after backend integration.
        </p>
      </div>

      <div className="community-approval-rules">
        <h3>Review rules</h3>
        <ul>
          <li>The seller must reach at least 50 real subscribers.</li>
          <li>The Super Admin reviews the request.</li>
          <li>The Super Admin may approve or reject the request.</li>
          <li>The blue badge appears only after approval.</li>
        </ul>
      </div>

      <PreviewNotice>
        This screen does not create, approve or reject real requests yet.
        No subscriber numbers or seller requests are being simulated.
      </PreviewNotice>
    </section>
  )
}

export default function CommunityCenter({ mode, account, onSubscriberCount }) {
  if (mode === 'seller') return <SellerCommunity account={account} onSubscriberCount={onSubscriberCount}/>
  if (mode === 'admin') return <SuperAdminBadgeRequests account={account}/>
  return null
}
