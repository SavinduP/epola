# ePola — Project Plan

ePola is a web application that helps buyers at a wholesale produce market find the produce they need and compare the cheapest or most convenient way to buy a full list across stalls.

## The problem

At a busy wholesale market, a buyer cannot see which stalls have what they need, in what quantity, or at what price, without walking the whole market.

- Restaurants and shops usually buy several items at once, often in large quantities.
- One stall rarely has the full quantity of every item at the best price, so buyers visit many stalls and compare prices in their heads.
- Prices and stock change through the day.
- Sellers, especially farmers without a fixed stall, have no easy way to show buyers what they have today.

The team will confirm this problem by talking to a few buyers and sellers before finalising the requirements.

## Who uses ePola

| User | Who they are | What they get |
|---|---|---|
| Buyer | Shop owners, restaurants, hotels, small vendors buying in bulk | Find produce fast, compare stalls, plan the cheapest or quickest way to buy a full list |
| Seller | Farmers selling at the market and stallholders with fixed stalls | Show today's stock to more buyers, see the market's average price, receive hold requests |

## How it works

A restaurant owner needs 100 kg of tomatoes, 50 kg of carrots and 30 kg of beans, has a budget of Rs 45,000, and will visit up to two stalls.

1. Sellers have posted today's stock: produce, quantity, price per kg, minimum sale, quality notes and stall number.
2. The buyer enters the basket, the budget and the maximum number of stalls.
3. ePola checks every live listing and works out the best ways to buy the whole basket.
4. The buyer compares the options, picks one and can request a 20-minute hold from each seller.
5. The buyer walks to the stalls, inspects the produce and pays the seller directly. The seller then updates the remaining stock.

Example result (sample prices):

| Option | Stalls to visit | Total |
|---|---|---|
| Fewest stalls | 2 (B-12, A-05) | Rs 40,050 |
| Lowest total | 3 (A-08, A-05, D-02) | Rs 38,750 |
| One stop | 1 (C-03) | Rs 42,400 |

## Core features

The main feature is **basket matching**. Everything else supports it or keeps its data accurate.

### Buyers
- Search and filter produce by type, price, quantity and market zone.
- Build a basket of several items with quantities, an optional budget and a maximum number of stalls.
- Get three buying options: lowest total, fewest stalls and one stop, each with a per-stall breakdown.
- See a clear message when the basket or budget cannot be met, and how much can be bought.
- Request a 20-minute hold on the chosen stock.
- View today's average market price per produce.

### Sellers
- Register as a farmer or a stallholder with a stall number or market zone.
- Post, update and close listings: quantity, price per kg, minimum sale and quality notes.
- Confirm a listing is still available or mark it sold out in one tap. Unconfirmed listings expire automatically.
- Accept or decline hold requests.
- Compare their price with today's market average.

### Security
- Buyers and sellers log in; the gateway checks every request's token.
- Only sellers can create or change listings, and only their own.
- Only buyers can request holds.

## Business rules

- A suggestion never uses more than a listing's available quantity or less than its minimum sale.
- Expired or sold-out listings are never used in matching.
- The same stock cannot be held for two buyers at once. An expired hold releases the stock.
- Invalid input (negative quantities or prices, an empty basket) is rejected with a clear error.
- If a service another service depends on is down, the caller returns a clear error instead of crashing.

## Scope

| In scope | Out of scope |
|---|---|
| One market (Dambulla Economic Centre as the case study) | Several markets |
| Produce already at the market today | Reserving future harvests |
| Listings, search, basket matching, holds, price averages | Online payments and refunds |
| Buyer inspects and pays at the stall | Delivery, transport and GPS tracking |
| Seller-reported quality and stock | Guaranteed quality or availability |
| Produce cost only | Transport and handling costs |
