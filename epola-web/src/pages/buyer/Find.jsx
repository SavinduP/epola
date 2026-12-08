import { useState } from 'react'
import { useBasket } from '../../basket/BasketContext'
import ProduceIcon from '../../components/ProduceIcon'

const SAMPLE = [
    { id: 1, name: 'Carrot', category: 'VEGETABLES', icon: 'carrot' },
    { id: 2, name: 'Beans', category: 'VEGETABLES', icon: 'beans' },
    { id: 3, name: 'Tomato', category: 'VEGETABLES', icon: 'tomato' },
    { id: 4, name: 'Banana', category: 'FRUITS', icon: 'banana' },
    { id: 5, name: 'Papaya', category: 'FRUITS', icon: 'papaya' },
    { id: 6, name: 'Cabbage', category: 'VEGETABLES', icon: 'cabbage' },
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
                        <ProduceIcon icon={p.icon} size={40} />{' '}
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