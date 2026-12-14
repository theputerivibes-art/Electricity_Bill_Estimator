# Electricity Bill Estimator

A simple Android app to estimate your monthly electricity bill based on block tariff rates.

## Features

- Select the month, enter units used (1 – 1000 kWh) and choose a rebate (0% – 5%)
- Shows the total charges and final cost after rebate on the same page
- Saves every result in a local (offline) SQLite database
- Bill History list shows the month and final cost
- Tap a record to view full details, edit or delete it
- Error messages and simple instructions to guide the user
- About page with student information and app details

## Tariff Rates

| Units (kWh) | Rate (sen/kWh) |
|---|---|
| 1 – 200 | 21.8 |
| 201 – 300 | 33.4 |
| 301 – 600 | 51.6 |
| 601 – 1000 | 54.6 |

**Final cost = Total charges − (Total charges × Rebate %)**

Example: 150 kWh with 5% rebate
- Total charges = 150 × 0.218 = RM 32.70
- Final cost = RM 32.70 − (RM 32.70 × 5%) = RM 31.07

## How to Use

1. Select the month.
2. Enter the electricity units used.
3. Slide to choose the rebate percentage.
4. Tap **Calculate** to see the result.
5. Tap **Save to History** to keep the record.
6. Open **Bill History** to view, edit or delete saved records.

## Download

Download the signed APK here: [app-release.apk](app/release/app-release.apk)

## Built With

- Java
- Android Studio
- SQLite
- Material Design Components

## Developer

- **Name:** Nor Shuhana Binti Muhammad Zubir
- **Student ID:** 2023544245
- **Course:** ICT602 – Mobile Technology and Development

© 2026 Nor Shuhana Binti Muhammad Zubir. All rights reserved.
