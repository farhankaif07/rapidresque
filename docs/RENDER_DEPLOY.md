# Deploy RapidResQ on Render

The repository has a Render blueprint: `render.yaml`.
It creates one free web service and one free PostgreSQL database.

## Steps

1. Sign in at https://render.com with your GitHub account.
2. Click **New** → **Blueprint**.
3. Choose the repository `farhankaif07/rapidresq`.
4. Click **Apply**. Render reads `render.yaml` and starts the build.
5. Wait about 5 to 10 minutes. The first build downloads Maven packages.
6. Open the service URL, for example `https://rapidresq.onrender.com`.

## What Render sets for you

- `RRQ_DB_URL`: the database connection string. The app converts it to a JDBC URL at start.
- `RRQ_ENCRYPTION_KEY`: a random key for donor data encryption.
- `PORT`: the port the app listens on.

Flyway creates all tables on the first start. Demo data comes from the same migrations.

## Limits of the free plan

- The web service sleeps after 15 minutes with no visitors. The next visit takes about 1 minute to wake.
- The free database expires after 30 days. Upgrade the database to keep the data.
- The free plan has 512 MB of memory. The app runs with `MaxRAMPercentage=75`.

## Demo accounts

| Role | User | Password |
| --- | --- | --- |
| Administrator | `admin` | `admin123` |
| Citizen | `citizen1` | `pass123` |
| Volunteer | `volunteer1` | `pass123` |
| Response team | `team1` | `pass123` |
