# ScholarSync

![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen.svg)
![Gin](https://img.shields.io/badge/Gin-v1.12.0-blue.svg)
![Golang](https://img.shields.io/badge/Go-1.27-blue.svg)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg)

**ScholarSync** is a microservices-based scholarship aggregation, search, and personalized recommendation platform. It allows users to upload their CV in PDF format, and matches them against indexed scholarships using Elasticsearch.

---

## Architecture Overview

The system follows an event-driven microservices architecture orchestrated via **Podman Compose** (compatible with Docker Compose), with **NGINX** acting as the unified API Gateway.

```text
                                  ┌──────────────────────┐
                                  │     Client / Web     │
                                  └──────────┬───────────┘
                                             │ HTTP (:8000)
                                  ┌──────────▼───────────┐
                                  │  API Gateway (NGINX) │
                                  └────┬────────────┬────┘
                    /api/v1/(users|    │            │ /api/v1/scholarships
                     auth|files|cvs)   │            │
                          ┌────────────▼───┐    ┌───▼────────────────┐
                          │  core-service  │    │ scholarship-service│
                          │ (Spring Boot)  │    │      (Golang)      │
                          └───┬────────┬───┘    └─────────┬──────────┘
                              │        │                  │
                 ┌────────────▼──┐  ┌──▼──────┐   ┌───────▼────────┐
                 │  PostgreSQL   │  │ RustFS  │   │ Elasticsearch  │
                 │   (user_db)   │  │  (S3)   │   │ (scholarships) │
                 └───────────────┘  └─────────┘   └───────▲────────┘
                                                          │
┌─────────────────┐   ┌────────────────┐   ┌──────────────┴────────┐
│ crawler-service │──▶│   PostgreSQL   │   │  sync-worker-service  │
│    (Golang)     │   │(scholarship_db)│   │       (Golang)        │
└────────┬────────┘   └────────────────┘   └──────────────▲────────┘
         │                                                │
         └──────────────────▶ RabbitMQ ───────────────────┘
```

![System image](/system.png)

### Microservices

| Service                   | Tech Stack                                       | Responsibility                                                                                                                                                                         |
| :------------------------ | :----------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **`api-gateway`**         | NGINX (Alpine)                                   | Single entry point on port `8000`, request routing, and upload size limits (`10MB`).                                                                                                   |
| **`core-service`**        | Java, Spring Boot, AWS SDK v2, Apache PDFBox 3.x | User authentication (JWT), CV PDF validation (magic bytes `%PDF-`, SHA-256 deduplication), PDF text & profile extraction, RustFS object storage, and PostgreSQL (`JSONB`) persistence. |
| **`scholarship-service`** | Golang, Gin, `go-elasticsearch`                  | Full-text search and CV-based scholarship recommendation using Elasticsearch (`bool` filters + `MoreLikeThis`).                                                                        |
| **`crawler-service`**     | Golang                                           | Crawls scholarship listings, stores raw records in `scholarship_db`, and publishes sync events to RabbitMQ.                                                                            |
| **`sync-worker-service`** | Golang                                           | Consumes RabbitMQ messages and indexes scholarship documents into Elasticsearch.                                                                                                       |

### Infrastructure

- **PostgreSQL 18:** Hosts `user_db` and `scholarship_db` with automated schema migrations via `migrate/migrate`.
- **RustFS:** S3-compatible object storage (ports `9000` API / `9001` Web Console) for storing private user CV files.
- **Elasticsearch 9.5 & Kibana 9.5:** Search engine and analytics dashboard for scholarship indexing and `MoreLikeThis` matching.
- **RabbitMQ 4.3:** Message broker decoupling the crawler from the Elasticsearch indexing worker.

---

## Key Features

- **Zero-Cost CV Parsing & Matching:** Extracts raw text from PDFs using Apache PDFBox 3.x, strips PII (emails, URLs, null bytes), infers target degree ranks (`BACHELOR`, `MASTER`, `DOCTOR`), nationality, GPA, and IELTS via Regex, and stores the structured result in PostgreSQL `JSONB`.
- **Safe & Deduplicated File Uploads:** Validates PDF magic bytes (`%PDF-`) before processing, hashes file contents with SHA-256 to prevent duplicate uploads per user, and uses manual compensation rollbacks to avoid orphaned files in RustFS.
- **Private Object Storage with Presigned URLs:** Stores CVs in a private RustFS bucket (`user-cvs`) and generates short-lived S3 Presigned URLs for secure client-side viewing.
- **Resilient Scholarship Recommendations:** Combines hard filtering (`ranks`, valid deadlines) with soft scoring (`more_like_this` on descriptions and `target_group` boosts).

---

## Getting Started

### Prerequisites

- [Podman](https://podman.io/) & `podman compose` (or Docker & Docker Compose)
- Java 21+ & Maven (optional, for local `core-service` development)
- Go 1.24+ (optional, for local Go services development)

### 1. Configure Environment Variables

Create a `.env` file in the root directory of the project:

> **Note:** S3 bucket names must be lowercase and use hyphens (`-`) instead of underscores (`_`).

### 2. Start the System

Run all infrastructure and application services:

```bash
podman compose up --build -d
```

_(Tip: If you encounter `TLS handshake timeout` while pulling large images in parallel, pull the base images sequentially first using `podman pull --retry 5 <image>` and then run `podman compose up -d`.)_

### 3. Verify Services

| Service / UI            | URL                      |
| :---------------------- | :----------------------- |
| **API Gateway**         | `http://localhost:8000`  |
| **RustFS Console**      | `http://localhost:9001`  |
| **Kibana Dashboard**    | `http://localhost:5601`  |
| **RabbitMQ Management** | `http://localhost:15672` |
| **Elasticsearch API**   | `http://localhost:9200`  |

---

## API Overview (via API Gateway)

### Scholarships (`scholarship-service`)

- `GET /api/v1/scholarships` — List and search indexed scholarships.

```bash
curl -s http://localhost:8000/api/v1/scholarships | jq
```

### Users & CV Management (`core-service`)

- `POST /api/v1/auth/...` — Register and authenticate users (returns JWT).
- `POST /api/v1/files` _(or `/api/v1/cvs`)_ — Upload a PDF CV (`multipart/form-data`, field name: `file`, max `5MB`), extract profile JSON, and store in RustFS + PostgreSQL.

```bash
curl -i -X POST http://localhost:8000/api/v1/files \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -F "file=@/path/to/your_cv.pdf"
```

---

## Useful Development Commands

```bash
# View logs of a specific service
podman logs -f scholarsync-core-service-1
podman logs -f scholarsync-scholarship-service-1

# Rebuild and restart a single service without touching infrastructure
podman compose up --build -d core-service

# Clean up dangling (<none>) images after rebuilds without removing base image cache
podman image prune -f

# Validate NGINX API Gateway config
podman exec scholarsync-api-gateway-1 nginx -t
```
