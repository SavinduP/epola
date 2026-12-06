import { useState } from 'react'
import { useBasket } from '../../basket/BasketContext'

const SAMPLE = [
    { id: 1, name: 'Carrot', category: 'VEGETABLES' },
    { id: 2, name: 'Beans', category: 'VEGETABLES' },
    { id: 3, name: 'Tomato', category: 'VEGETABLES' },
    { id: 4, name: 'Banana', category: 'FRUITS' },
    { id: 5, name: 'Papaya', category: 'FRUITS' },
    { id: 6, name: 'Cabbage', category: 'VEGETABLES' },
]

export default function Find() {
    const basket = useBasket()
    const [search, setSearch] = useState('')
    const [category, setCategory] = useState('ALL')
    const [message, setMessage] = useState('')

    const shown = SAMPLE.filter(p =>
        p.name.toLowerCase().includes(search.toLowerCase()) &&
        (category === 'ALL' || p.category === category)
    )

    function handleAdd(id) {
        if (!basket.add(id, 1)) {
            setMessage('You can add up to ' + basket.maxItems + ' items')
        }
    }

    return (
        <div>
            <h1>Find produce</h1>
            <input placeholder="Search" value={search} onChange={e => setSearch(e.target.value)} />
            <select value={category} onChange={e => setCategory(e.target.value)}>
                <option value="ALL">All</option>
                <option value="VEGETABLES">Vegetables</option>
                <option value="FRUITS">Fruits</option>
            </select>
            {message && <p>{message}</p>}
            <p>Basket: {basket.count} / {basket.maxItems}</p>
            <ul>
                {shown.map(p => (
                    <li key={p.id}>
                        {p.name}{' '}
                        {basket.has(p.id)
                            ? <span>In basket ✓</span>
                            : <button onClick={() => handleAdd(p.id)}>Add to basket</button>}
                    </li>
                ))}
            </ul>
        </div>
    )
}