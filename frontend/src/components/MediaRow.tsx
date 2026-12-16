
import { useCallback, useEffect, useRef, useState } from 'react'

import type { MediaItem } from '../types/media'
import MediaCard from './MediaCard'

interface MediaRowProps {
  title: string
  items: MediaItem[]
  onItemClick: (item: MediaItem) => void
}

function MediaRow({
  title,
  items,
  onItemClick
}: MediaRowProps) {

  const scrollRef = useRef<HTMLDivElement>(null)

  const [canScrollLeft, setCanScrollLeft] = useState(false)
  const [canScrollRight, setCanScrollRight] = useState(false)

  // Scrollposition überprüfen
  const updateScrollState = useCallback(() => {

    const container = scrollRef.current

    if (!container) return

    setCanScrollLeft(container.scrollLeft > 0)

    setCanScrollRight(
      container.scrollLeft + container.clientWidth <
      container.scrollWidth - 1
    )

  }, [])

  // Scrollposition aktualisieren
  useEffect(() => {

    const container = scrollRef.current

    if (!container) return

    updateScrollState()

    container.addEventListener('scroll', updateScrollState)
    window.addEventListener('resize', updateScrollState)

    return () => {
      container.removeEventListener('scroll', updateScrollState)
      window.removeEventListener('resize', updateScrollState)
    }

  }, [updateScrollState, items.length])

  // Horizontal scrollen
  function scroll(direction: 'left' | 'right') {

    const container = scrollRef.current

    if (!container) return

    const distance = container.clientWidth * 0.8

    container.scrollBy({
      left: direction === 'left' ? -distance : distance,
      behavior: 'smooth'
    })
  }

  if (items.length === 0) {
    return null
  }

  return (
    <section className="media-row">

      <h2 className="media-row-title">
        {title}
      </h2>

      <div className="media-row-container">

        {canScrollLeft && (

          <button
            className="media-row-arrow media-row-arrow-left"
            onClick={() => scroll('left')}
            aria-label="Nach links scrollen"
          >
            ‹
          </button>

        )}

        <div
          className="media-row-items"
          ref={scrollRef}
        >

          {items.map(item => (

            <div
              className="media-row-item"
              key={item.relativePath}
            >
              <MediaCard
                item={item}
                onClick={onItemClick}
              />
            </div>

          ))}

        </div>

        {canScrollRight && (

          <button
            className="media-row-arrow media-row-arrow-right"
            onClick={() => scroll('right')}
            aria-label="Nach rechts scrollen"
          >
            ›
          </button>

        )}

      </div>

    </section>
  )
}

export default MediaRow
