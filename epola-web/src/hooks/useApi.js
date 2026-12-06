import { useEffect, useState } from 'react'
import { api } from '../api/client'

export default function useApi(path) {
    const [data, setData] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)
    const [version, setVersion] = useState(0)

    useEffect(() => {
        if (!path) {
            setLoading(false)
            return
        }
        setLoading(true)
        setError(null)

        api(path)
            .then(result => setData(result))
            .catch(err => setError(err))
            .finally(() => setLoading(false))
    }, [path, version])

    function reload() {
        setVersion(v => v + 1)
    }

    return { data, loading, error, reload }
}