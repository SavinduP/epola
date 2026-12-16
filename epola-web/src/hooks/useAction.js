import { useState } from 'react'
import { useToast } from '../components/Toast.jsx'

/**
 * Runs an API call for a button or form.
 * Returns { ok: true, result } on success and { ok: false, error } on failure,
 * so pages can write `if (!res.ok) return`. Shows a toast for both cases.
 */
export default function useAction() {
    const [busy, setBusy] = useState(false)
    const [fieldErrors, setFieldErrors] = useState({})
    const toast = useToast()

    async function run(action, successMessage) {
        setBusy(true)
        setFieldErrors({})
        try {
            const result = await action()
            if (successMessage) toast?.success(successMessage)
            return { ok: true, result }
        } catch (err) {
            if (err && err.fields) {
                setFieldErrors(err.fields)
            }
            toast?.error(err?.message || 'Something went wrong. Please try again')
            return { ok: false, error: err }
        } finally {
            setBusy(false)
        }
    }

    function clearFieldError(name) {
        setFieldErrors(prev => ({ ...prev, [name]: undefined }))
    }

    return { run, busy, fieldErrors, setFieldErrors, clearFieldError }
}
