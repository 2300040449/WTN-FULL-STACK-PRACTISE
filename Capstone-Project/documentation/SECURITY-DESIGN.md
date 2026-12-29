# HMS Security Design & Role-Permission Matrix

## Authentication Architecture
- **Service:** `auth-service` (`:8084`)
- **Password Hashing:** BCrypt
- **Tokens:** JWT access token configured via environment variables (`JWT_SECRET`, `JWT_ISSUER`, `JWT_AUDIENCE`, `JWT_EXPIRATION_MS`)
- **Public Registration:** Creates `PATIENT` accounts only (never `ADMIN` or `DOCTOR`).

## Role-Permission Matrix
| Resource / Action | ADMIN | DOCTOR | PATIENT |
| --- | :---: | :---: | :---: |
| Manage departments & doctors | Yes | No | No |
| View/manage all patients (admin info) | Yes | Assigned only | Own only |
| Book/reschedule/cancel appointments | Yes | Assigned | Own only |
| Create/update clinical visit records | No | Assigned only | View own only |
| Manage billing & invoices | Yes | No | View own only |
| View notifications | Own | Own | Own |

> **Disclaimer:** Educational prototype using synthetic data only — not HIPAA/GDPR certified.
