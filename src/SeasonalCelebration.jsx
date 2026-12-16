import { useEffect, useState } from 'react'
import './SeasonalCelebration.css'

const TIME_ZONE = 'Africa/Douala'

// Douala is UTC+1.
const CHRISTMAS_START = Date.UTC(2026, 11, 13, 23)
const CHRISTMAS_END = Date.UTC(2026, 11, 25, 23)
const NEW_YEAR_TARGET = Date.UTC(2026, 11, 31, 23)
const CAMPAIGN_END = Date.UTC(2027, 0, 20, 23)

const clockFormatter = new Intl.DateTimeFormat('en-GB', {
  timeZone: TIME_ZONE,
  hour: '2-digit',
  minute: '2-digit',
  second: '2-digit',
  hour12: false,
})

function getCampaignState(now) {
  if (now < CHRISTMAS_START || now >= CAMPAIGN_END) return null

  return {
    phase: now < CHRISTMAS_END ? 'christmas' : 'newyear',
    now,
  }
}

function getCountdown(now) {
  const remaining = Math.max(0, NEW_YEAR_TARGET - now)
  const totalSeconds = Math.floor(remaining / 1000)

  return {
    days: Math.floor(totalSeconds / 86400),
    hours: Math.floor((totalSeconds % 86400) / 3600),
    minutes: Math.floor((totalSeconds % 3600) / 60),
    seconds: totalSeconds % 60,
    finished: remaining === 0,
  }
}

const snowflakes = Array.from({ length: 22 }, (_, index) => index)

export default function SeasonalCelebration() {
  const [now, setNow] = useState(() => Date.now())

  useEffect(() => {
    const timer = window.setInterval(() => setNow(Date.now()), 1000)
    return () => window.clearInterval(timer)
  }, [])

  const campaign = getCampaignState(now)
  if (!campaign) return null

  const countdown = getCountdown(now)
  const christmas = campaign.phase === 'christmas'

  return (
    <>
      <div
        className={`seasonal-banner ${christmas ? 'seasonal-christmas' : 'seasonal-newyear'}`}
        role="status"
        aria-live="off"
      >
        <span className="seasonal-symbol" aria-hidden="true">
          {christmas ? '✦' : '✧'}
        </span>

        <div className="seasonal-message">
          <strong>{christmas ? 'Merry Christmas' : 'Welcome 2027'}</strong>
          <span>
            {christmas
              ? 'Wishing you joy, warmth and beautiful discoveries.'
              : 'A new year. New discoveries. New possibilities.'}
          </span>
        </div>

        <div className="seasonal-time">
          <span className="seasonal-clock">{clockFormatter.format(now)}</span>
          <span className="seasonal-timezone">DOUALA · WAT</span>
        </div>

        {!countdown.finished && (
          <div className="seasonal-countdown" aria-label="Countdown to 2027">
            <span className="countdown-label">COUNTDOWN TO 2027</span>
            <strong>
              {countdown.days}d {String(countdown.hours).padStart(2, '0')}h{' '}
              {String(countdown.minutes).padStart(2, '0')}m{' '}
              {String(countdown.seconds).padStart(2, '0')}s
            </strong>
          </div>
        )}
      </div>

      {christmas ? (
        <div className="seasonal-atmosphere christmas-atmosphere" aria-hidden="true">
          <div className="seasonal-garland">
            {Array.from({ length: 12 }, (_, index) => (
              <span key={index} />
            ))}
          </div>
          {snowflakes.map(index => (
            <span className="seasonal-snowflake" key={index}>❄</span>
          ))}
        </div>
      ) : (
        <div className="seasonal-atmosphere newyear-atmosphere" aria-hidden="true">
          <span className="seasonal-firework seasonal-firework-one" />
          <span className="seasonal-firework seasonal-firework-two" />
          <span className="seasonal-firework seasonal-firework-three" />
          <div className="seasonal-confetti" />
        </div>
      )}
    </>
  )
}
