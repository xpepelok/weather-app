# Weather App - Web

Frontend (Vite + React + TypeScript + Tailwind + React Query) для обращения к сервису по `/api/weather`.

## Требования
- Node.js 18+
- Запущенный backend `service`

## Переменные окружения
- `VITE_API_URL` — Адрес к нашему API

## Локализация
- Файлы переводов:
  - en: `src/locales/en/common.json`
  - ru: `src/locales/ru/common.json`
  - ua: `src/locales/ua/common.json`

## Установка и запуск
```bash
cd web
npm install
$env:VITE_API_URL="API_URL"
npm run dev
```
- Открыть по запущенному адресу, например: `http://localhost:5173`

## Скрипты
- `npm run dev` — дев-сервер Vite
- `npm run build` — прод сборка
- `npm run preview` — предпросмотр прод-сборки

## Эндпоинты, которые дергает фронт
- `GET /api/weather/current?city={name}&lang={lang}&units={metric|imperial|standard}`
  - Например: `GET /api/weather/current?city=Berlin&lang=en&units=standard`
- `GET /api/weather/current/by-coords?lat={lat}&lon={lon}&lang={lang}&units={...}`
  - Например: `GET /api/weather/current/by-coords?lat=52.51949011638091&lon=13.405748819318479&lang=en&units=standart`

## Стек
- React 18, Vite, TypeScript
- TailwindCSS
- axios + @tanstack/react-query
