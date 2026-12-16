
import { useEffect, useState } from 'react'

import type { MediaItem } from '../types/media'

import { getMediaItems } from '../services/mediaService'
import MediaRow from './MediaRow'

interface HomePageProps {
  items: MediaItem[]
  searchTerm: string
  onItemClick: (item: MediaItem) => void
}

interface MediaCategory {
  folder: MediaItem
  items: MediaItem[]
}

function HomePage({
  items,
  searchTerm,
  onItemClick
}: HomePageProps) {

  const [categories, setCategories] =
    useState<MediaCategory[]>([])

  const [loading, setLoading] = useState(true)

  const [error, setError] = useState<string | null>(null)

  // Inhalte der Hauptordner laden
  useEffect(() => {

    let cancelled = false

    async function loadCategories() {

      setLoading(true)
      setError(null)

      try {

        const folders = items.filter(item => item.directory)

        const results = await Promise.all(

          folders.map(async folder => {

            const mediaItems = await getMediaItems(
              folder.relativePath
            )

            return {
              folder,
              items: mediaItems
            }

          })

        )

        if (!cancelled) {
          setCategories(results)
        }

      } catch {

        if (!cancelled) {
          setError('Kategorien konnten nicht geladen werden.')
        }

      } finally {

        if (!cancelled) {
          setLoading(false)
        }

      }
    }

    void loadCategories()

    return () => {
      cancelled = true
    }

  }, [items])

  const normalizedSearch = searchTerm
    .trim()
    .toLocaleLowerCase('de')

  function filterItems(mediaItems: MediaItem[]) {

    if (!normalizedSearch) {
      return mediaItems
    }

    return mediaItems.filter(item =>
      item.name.toLocaleLowerCase('de')
        .includes(normalizedSearch)
    )
  }

  // Videos direkt im Medien-Hauptverzeichnis
  const rootVideos = filterItems(
    items.filter(item => !item.directory)
  )

  // Kategorien für die Anzeige vorbereiten
  const visibleCategories = categories
    .map(category => ({
      ...category,
      items: filterItems(category.items)
    }))
    .filter(category =>
      category.items.length > 0 ||
      category.folder.name.toLocaleLowerCase('de')
        .includes(normalizedSearch)
    )

  if (loading) {
    return (
      <p className="home-loading">
        Medienbibliothek wird geladen...
      </p>
    )
  }

  if (error) {
    return (
      <p className="error">{error}</p>
    )
  }

  return (
    <div className="home-page">

      <div className="home-heading">
        <h1>Meine Medien</h1>
        <p>Entdecke meine persönliche Mediensammlung.</p>
      </div>



      {visibleCategories.map(category => (

        <MediaRow
          key={category.folder.relativePath}
          title={category.folder.name}
          items={category.items}
          onItemClick={onItemClick}
        />

      ))}

      {rootVideos.length > 0 && (

              <MediaRow
                title="Weitere Medien"
                items={rootVideos}
                onItemClick={onItemClick}
              />

      )}

      {rootVideos.length === 0 &&
       visibleCategories.length === 0 && (

        <p className="empty-message">
          Keine passenden Medien gefunden.
        </p>

      )}

    </div>
  )
}

export default HomePage
