import { createContext, useContext, useEffect, useState } from 'react'
import { useAuth } from '../auth/AuthContext'

const MAX_ITEMS = 10
const BasketContext = createContext(null)

function load(key) {
    const saved = localStorage.getItem(key)
    return saved ? JSON.parse(saved) : { items: [], budget: null }
}

export function BasketProvider({ children }) {
    const { user } = useAuth()
    const key = 'epola.basket.' + (user ? user.userId : 'guest')

    const [state, setState] = useState(() => ({ key, ...load(key) }))

    if (state.key !== key) {
        setState({ key, ...load(key) })
    }

    useEffect(() => {
        localStorage.setItem(state.key, JSON.stringify({ items: state.items, budget: state.budget }))
    }, [state])

    const items = state.items
    const budget = state.budget

    function setItems(newItems) {
        setState(s => ({ ...s, items: newItems }))
    }

    function setBudget(newBudget) {
        setState(s => ({ ...s, budget: newBudget }))
    }

    function has(produceId) {
        return items.some(i => i.produceId === produceId)
    }

    function setKg(produceId, kg) {
        setItems(items.map(i => (i.produceId === produceId ? { ...i, kg } : i)))
    }

    function add(produceId, kg = 1) {
        if (has(produceId)) {
            setKg(produceId, kg)
            return true
        }
        if (items.length >= MAX_ITEMS) {
            return false
        }
        setItems([...items, { produceId, kg }])
        return true
    }

    function remove(produceId) {
        setItems(items.filter(i => i.produceId !== produceId))
    }

    function toggle(produceId) {
        if (has(produceId)) {
            remove(produceId)
        } else {
            add(produceId, 1)
        }
    }

    function replace(newItems, newBudget = null) {
        setState(s => ({ ...s, items: newItems.slice(0, MAX_ITEMS), budget: newBudget }))
    }

    function clear() {
        setState(s => ({ ...s, items: [], budget: null }))
    }

    const value = {
        items, budget, count: items.length, maxItems: MAX_ITEMS,
        has, add, remove, setKg, toggle, setBudget, replace, clear,
    }

    return <BasketContext.Provider value={value}>{children}</BasketContext.Provider>
}

export function useBasket() {
    return useContext(BasketContext)
}