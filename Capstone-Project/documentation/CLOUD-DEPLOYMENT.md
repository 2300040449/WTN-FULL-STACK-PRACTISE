# Cloud Deployment Guide — Hospital Management System (HMS)

## 1. Selected Platform: Microsoft Azure for Students (No Card Required)
- **Offer:** **$100 USD** credit valid for 12 months.
- **Card Requirement:** **None** (no credit card or debit card required; university email verification only).
- **Spending Protection:** Subscription pauses when the $100 credit runs out or expires — zero surprise charges.

*(Previous Oracle Cloud Always Free option was cancelled because it requires a credit/debit card for identity verification.)*

## 2. Azure VM Sizing & Estimated Credit Consumption (East US Linux Baseline)

| VM Size | Specs | Hourly | Monthly (24/7) | Est. Lifespan of $100 Credit | Fits Full HMS Stack? |
| --- | --- | ---: | ---: | --- | --- |
| **`Standard_B2ms`** | 2 vCPUs, **8 GB RAM** | ~$0.0832 | **~$60.74** | ~1.6 months (longer if stopped when idle) | **Yes** (~4.7–5.4 GB used) |
| `Standard_B2s` | 2 vCPUs, 4 GB RAM | ~$0.0416 | ~$30.37 | ~3.2 months | Tight (requires heavy swap/tuning) |

> **Cost-Saving Tip:** Use **Stop (Deallocate)** in the Azure Portal when not actively demoing the app so the $100 credit lasts many months.

## 3. Architecture (Docker Compose + Caddy HTTPS)
- **Public Ports:** Only `80` and `443` via **Caddy** (automatic Let's Encrypt TLS).
- **Private Network (`hms-net`):** React/Nginx (`frontend`), `api-gateway`, `eureka-server`, all 6 domain microservices, `mysql:8.4`, and `apache/kafka:3.9.0`.
- **Files:** `docker-compose.prod.yml`, `backend/Dockerfile`, `frontend/Dockerfile`, `frontend/nginx.conf`, `Caddyfile`, `.env.prod.example`.

## 4. Deployment Steps on Azure Ubuntu VM
```bash
# 1. Install Docker Engine & Compose plugin
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker $USER

# 2. Clone repository & configure production secrets
git clone https://github.com/2300040449/WTN-FULL-STACK-PRACTISE.git
cd WTN-FULL-STACK-PRACTISE/Capstone-Project
cp .env.prod.example .env.prod
nano .env.prod   # Set DOMAIN_NAME (e.g. <vm-ip>.nip.io or Azure DNS label), DB passwords, JWT_SECRET

# 3. Open ports 80 and 443 in Azure NSG, then deploy
docker compose --env-file .env.prod -f docker-compose.prod.yml up -d --build
```

## 5. Temporary Fallback (Not Independent Cloud Hosting)
If student verification fails, **Cloudflare Tunnel** (`cloudflared`) can expose your local HMS stack over HTTPS for a temporary live demo. This requires your **laptop to stay powered on** and is not independent 24/7 cloud hosting.
