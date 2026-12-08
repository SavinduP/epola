import { useState } from 'react'

export default function useAction() {
    const [busy, setBusy] = useState(false)
    const [fieldErrors, setFieldErrors] = useState({})

    async function run(action) {
        setBusy(true)
        setFieldErrors({})
        try {
            return await action()
        } catch (err) {
            if (err.fields) {
                setFieldErrors(err.fields)
            }
            throw err
        } finally {
            setBusy(false)
        }
    }

    function clearFieldError(name) {
        setFieldErrors(prev => ({ ...prev, [name]: undefined }))
    }

    return { run, busy, fieldErrors, setFieldErrors, clearFieldError }
}