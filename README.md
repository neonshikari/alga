# Tenge Converter (Standalone PWA)

Minimalistic currency converter from Kazakhstani Tenge (`KZT`) into US Dollars (`USD`) and Russian Rubles (`RUB`) simultaneously, with Light & Dark OLED themes, English/Russian localization, and installable Android PWA support.

## Running Standalone Outside AI Studio

Because Kazakhstan (NBK) and Russia (CBR) central bank feeds do not allow direct cross-origin requests from a browser, running the included Node server gives you the 3-source combined average (`ExchangeRate-API` + `NBK` + `CBR`).

### 1. Run Locally (Node 22+)

```bash
npm install
npm run build
npm start
```

The server listens on `http://0.0.0.0:3000` (or `process.env.PORT`).

### 2. Host Online (Free Cloud / VPS)

Deploy the repository to any Node host with HTTPS (required by Android Chrome for PWA installation), such as **Render**, **Railway**, **Fly.io**, or **Google Cloud Run**:

- **Build command:** `npm install && npm run build`
- **Start command:** `npm start`

*(If hosted as a static site from `dist/` without Node, the converter automatically falls back to direct global mid-market rates and caches the last fetched rates locally.)*

### 3. Install on Android Home Screen

1. Open your deployed HTTPS URL in **Chrome on Android**.
2. Tap the in-app **Install** button in the top-right header (or open Chrome's **⋮** menu and tap **Install app** / **Add to Home screen**).
3. Launch **Tenge** directly from your Android home screen — it opens standalone without the browser bar and continues working offline using cached rates.
