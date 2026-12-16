
import { useState } from 'react'

import type { MediaItem } from '../types/media'

import { getThumbnailUrl } from '../services/mediaService'

interface MediaCardProps {
  item: MediaItem
  onClick: (item: MediaItem) => void
}

function MediaCard({ item, onClick }: MediaCardProps) {

  const [thumbnailFailed, setThumbnailFailed] = useState(false)

  return (
    <div
      className="media-card"
      onClick={() => onClick(item)}
    >

      <div className={`media-card-image ${
        item.directory ? 'folder-image' : 'video-image'
      }`}>

        {item.directory ? (

          <div className="folder-placeholder">
            📁
          </div>

        ) : (

          <>
            {!thumbnailFailed ? (

              <img
                src={getThumbnailUrl(item.relativePath)}
                alt={`Vorschaubild von ${item.name}`}
                className="media-thumbnail"
                loading="lazy"
                onError={() => setThumbnailFailed(true)}
              />

            ) : (

              <div className="video-placeholder">
                <span>▶</span>
              </div>

            )}

            <div className="media-card-play">
              ▶
            </div>
          </>

        )}

      </div>

      <div className="media-card-info">

        <div className="media-card-title">
          {item.name}
        </div>

        <div className="media-card-details">
          {item.directory
            ? 'Ordner'
            : formatSize(item.size)}
        </div>

      </div>

    </div>
  )
}

function formatSize(bytes: number): string {

  if (bytes === 0) return '0 Bytes'

  const units = ['Bytes', 'KB', 'MB', 'GB', 'TB']
  const index = Math.floor(Math.log(bytes) / Math.log(1024))

  return `${(bytes / Math.pow(1024, index)).toFixed(1)} ${units[index]}`
}

export default MediaCard
