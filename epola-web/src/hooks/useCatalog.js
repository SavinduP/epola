import { useEffect, useMemo, useState } from 'react'
import { api } from '../api/client'

// The produce catalog is fixed (15 items), so one copy per app load is enough.
let cached = null
let pending = null

function loadCatalog() {
    if (cached) return Promise.resolve(cached)
    if (!pending) {
        pending = api('/produce')
            .then((list) => {
                cached = list
                return list
            })
            .finally(() => {
                pending = null
            })
    }
    return pending
}

/**
 * The 15 catalog items from GET /api/produce, with lookups by id and by name
 * (some data only carries the produce name, so names are matched to icons too).
 */
export default function useCatalog() {
    const [list, setList] = useState(cached)
    const [error, setError] = useState(null)

    useEffect(() => {
        if (cached) return undefined
        let live = true
        loadCatalog()
            .then((l) => live && setList(l))
            .catch((e) => live && setError(e))
        return () => {
            live = false
        }
    }, [])

    return useMemo(() => {
        const byId = new Map((list ?? []).map((p) => [p.id, p]))
        const byName = new Map((list ?? []).map((p) => [p.name.toLowerCase(), p]))
        return {
            list: list ?? [],
            loaded: list != null,
            error,
            byId,
            iconFor: (name) => byName.get(String(name ?? '').toLowerCase())?.icon,
        }
    }, [list, error])
}
