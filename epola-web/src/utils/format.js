export function formatRs(value) {
    return 'Rs ' + Number(value).toLocaleString('en-LK')
}

export function formatKg(value) {
    return value + ' kg'
}

export function formatRsChange(value) {
    if (value > 0) {
        return '▲' + formatRs(value)
    }
    if (value < 0) {
        return '▼' + formatRs(-value)
    }
    return '–'
}

export function timeAgo(iso) {
    const minutes = Math.floor((Date.now() - new Date(iso).getTime()) / 60000)
    if (minutes < 1) {
        return 'just now'
    }
    if (minutes < 60) {
        return minutes + ' min ago'
    }
    if (minutes < 1440) {
        return Math.floor(minutes / 60) + ' h ago'
    }
    return Math.floor(minutes / 1440) + ' d ago'
}