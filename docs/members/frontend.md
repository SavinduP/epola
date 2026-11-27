# Member 7 — Frontend lead (React + Tailwind CSS, port 5173)

You build the web application every user sees, and the shared layout, components and theme every other member's pages sit on. Finish the base (steps 1–5) in **week 1** so the others can start their pages.

## 1. Project setup

- Create the React app in `frontend/` with **Vite** (the standard tool for starting a React project; it runs the dev server and builds the app). Agree JavaScript or TypeScript with the team.
- Add **Tailwind CSS** and **React Router**.
- Run it with `npm run dev` → `http://localhost:5173`.
- Do not commit `node_modules/` or `.env`.

## 2. Theme (Tailwind config)

- Colours: dark green `#10291D`, green `#176B3A`, yellow accent `#F2B705`, background `#F1F6EF`, text `#142B20`.
- Fonts: Plus Jakarta Sans (headings), Noto Sans and Noto Sans Sinhala (body).
- ePola logo: colour version on white, white version on dark green.
- Yellow for highlights, borders and badges; buttons and links stay green (yellow text on white is hard to read).

## 3. Layout, routing and navigation

- One main layout: header with logo, signed-in user, Sign out; navigation by role.
  - **Buyer:** Find produce, My basket, Match results, My holds, Today's prices.
  - **Seller:** My listings, Hold requests, Today's prices, Stall profile.
  - **Guest:** Welcome, Login, Register, Today's prices.
- Protected routes: seller pages are not reachable by a buyer, and the reverse.

## 4. Shared components

So every page looks the same:
- Button, Card, Input with label and error text, StatusBadge (Live / Confirm soon / Sold out / Waiting), Price (Rs …/kg), PageHeader, EmptyState.
- One way to show errors from the services (a toast or alert with the `message` from the shared error format).
- One "service unavailable" message for a 503 from the gateway.

## 5. API client

- One module that calls **only the gateway** `http://localhost:8080/api/...`, never a service port.
- Adds the login token (`Authorization: Bearer …`) to every request; on 401 sends the user back to Login.
- Keep the gateway URL in `.env` (`VITE_API_URL=http://localhost:8080`).
- Savindu enables **CORS** on the gateway for `http://localhost:5173`; tell him if the browser blocks requests.

## 6. Your pages

| Page | Notes |
|---|---|
| Welcome | Logo, slogan, Buyer / Seller choice |
| Login | Email, password, show/hide, error message (calls Auth Service) |
| Register | Buyer or seller; sellers add stall number and zone |
| Buyer dashboard | Greeting, quick links, today's prices (Price Service) |
| Seller dashboard | Greeting, listings and hold requests summary |

The `ePola_Login.html` prototype and the **ePola UI Designs** canvas show the look to aim for.

## 7. Responsive design and accessibility (HCI)

- Works on a phone at the market: buttons at least 44 px, menu collapses.
- Text contrast at least 4.5:1, a label on every input, visible keyboard focus.
- Sinhala and English text where it helps.
- Animations are gentle and stop when "reduce motion" is on.
- Write these decisions down: they are our evidence for **ALO 1 (HCI)** in the report.

## 8. Help the team

- Show each member how to add a page and a route, and use the components and API client.
- Check every page before it is merged so the look stays consistent.

## Be ready to explain

- How the React app talks to the microservices through the gateway, and why CORS is needed.
- How the login token is stored and sent, and what happens on 401.
- The UI design decisions and how they help market users (HCI).
