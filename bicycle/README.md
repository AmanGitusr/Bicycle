# Cycle Pricing Engine

Interactive full-stack pricing demo for Hero Cycles.

## What it does

- Stores bicycle parts in a JPA-backed database
- Lets sales staff build a cycle by selecting parts
- Calculates the total price and shows a component-wise breakdown
- Provides CRUD controls so the catalog can be managed from the UI

## Backend

- Spring Boot REST API
- Default port: `8090`
- Default database: in-memory H2, so the app runs without any external database
- Optional MySQL override:
  - set `SPRING_DATASOURCE_URL`
  - set `SPRING_DATASOURCE_USERNAME`
  - set `SPRING_DATASOURCE_PASSWORD`
  - example database: `cycle`

## Frontend

- React + Vite
- Dev server port: `5173`
- Proxies `/api` requests to the backend during development

## Run locally

1. Run the backend:

```bash
./mvnw spring-boot:run
```

2. In a second terminal, start the frontend:

```bash
cd frontend
npm install
npm run dev
```

3. Open the frontend in the browser, then use the catalog and calculator.

## API endpoints

- `GET /api/parts`
- `POST /api/parts`
- `GET /api/parts/{id}`
- `PUT /api/parts/{id}`
- `DELETE /api/parts/{id}`
- `POST /api/pricing/calculate`

## Notes

- Sample parts are seeded automatically the first time the application runs against an empty `parts` table.
- Pricing is a simple sum of the selected components, matching the project brief.
