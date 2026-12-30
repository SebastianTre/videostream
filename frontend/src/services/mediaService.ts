import type { MediaItem } from '../types/media'
import type { MediaMetadata } from '../types/media'

export async function getMediaItems(
  path: string = ''
): Promise<MediaItem[]> {

  const params = new URLSearchParams()

  if (path) {
    params.set('path', path)
  }

  const response = await fetch(
    `/api/media?${params.toString()}`
  )

  if (!response.ok) {
    throw new Error('Medien konnten nicht geladen werden')
  }

  return response.json() as Promise<MediaItem[]>
}

export function getVideoStreamUrl(
  path: string
): string {

  const params = new URLSearchParams()

  params.set('path', path)

  return `/api/media/stream?${params.toString()}`
}

export async function getMediaMetadata(
  path: string
): Promise<MediaMetadata> {

  const params = new URLSearchParams()
  params.set('path', path)

  const response = await fetch(
    `/api/media/metadata?${params.toString()}`
  )

  if (!response.ok) {
    throw new Error('Medieninformationen konnten nicht geladen werden')
  }

  return response.json() as Promise<MediaMetadata>
}


export function getThumbnailUrl(
  path: string
): string {

  const params = new URLSearchParams()
  params.set('path', path)

  return `/api/media/thumbnail?${params.toString()}`
}


export function getCoverUrl(
  path: string
): string {

  const params = new URLSearchParams()
  params.set('path', path)

  return `/api/media/cover?${params.toString()}`
}

