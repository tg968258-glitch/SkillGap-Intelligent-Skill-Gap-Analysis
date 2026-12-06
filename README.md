# SkillGap – Intelligent Skill Gap Analysis and Personalized Learning Roadmap System

Compare your skills with a target career role, get a transparent weighted **match percentage**, see **matched / weak / missing** skills,
and follow a **prerequisite-ordered learning roadmap** while tracking progress.

| Layer    | Technology                                                          |
|----------|---------------------------------------------------------------------|
| Frontend | Next.js 14 (React 18) + Tailwind CSS                                |
| Backend  | Java 21, Spring Boot 3.3, REST, Spring Data JPA, Spring Security + JWT |
| Database | PostgreSQL                                                          |

## Run it

**Requirements:** Java 21, Maven 3.9+, Node.js 18+ (20+ recommended), PostgreSQL 14+ (or Docker).

### 1. Database
Easiest (Docker):
```bash
docker compose up -d
```
Or with a local PostgreSQL, create an empty database:
```sql
CREATE DATABASE skillgap;
```
Default connection: `localhost:5432`, database `skillgap`, user `postgres`, password `postgres`.
Different credentials? Set `DB_URL`, `DB_USER`, `DB_PASSWORD` environment variables (or edit `backend/src/main/resources/application.properties`).

### 2. Backend (http://localhost:8080)
```bash
cd backend
mvn spring-boot:run
```
Tables are created automatically on first start and the sample data is loaded
(5 roles, 39 skills, prerequisites, learning resources, 2 accounts).

### 3. Frontend (http://localhost:3000)
```bash
cd frontend
npm install
npm run dev
```
If the backend is not on `localhost:8080`, copy `.env.local.example` to `.env.local` and change `NEXT_PUBLIC_API_URL`.

## Demo accounts
| Account | Email | Password |
|---------|-------|----------|
| Student (pre-filled skills, target role = Java Backend Developer) | `demo@skillgap.com` | `Demo@123` |
| Admin (can call `/api/admin/**`) | `admin@skillgap.com` | `Admin@123` |

You can also register a new account from the UI.

## Suggested demo flow
1. Log in as the demo student → **Dashboard** shows match %, category readiness and progress.
2. **My Skills** – add/update/remove skills and proficiency (Beginner / Intermediate / Advanced).
3. **Career Roles** – compare your match against all five roles, view requirements, choose a target role.
4. **Gap Analysis** – per-skill breakdown (required vs. your level, weight, points, status).
5. **Roadmap** – Generate. Note that unmet prerequisites (e.g. *HTTP Fundamentals*, *Linux & CLI*) are inserted before the skills that need them.
6. Mark steps *In progress / Completed*: completing a step raises your skill level to the target level, so the **match % and dashboard update**.

## How it works
* **Match score** – `Contribution(i) = Weight(i) × min(UserLevel(i) / RequiredLevel(i), 1)`; `Match % = Σ Contribution / Σ Weight × 100`.
* **Classification** – *Matched* (level ≥ required), *Weak gap* (has the skill but below required), *Missing* (not in profile).
* **Roadmap** – candidates = weak + missing skills; unmet prerequisites are added transitively; skills are ordered by prerequisite depth, then
  importance (weight), then size of the gap. A prerequisite counts as met when the user has the skill at least at Beginner level.
* The logic lives in `backend/src/main/java/com/skillgap/engine/SkillGapEngine.java` (plain Java, unit tested).

## REST API (all except `/api/auth/register|login` need `Authorization: Bearer <token>`)
| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/auth/register`, `/api/auth/login` | Create account / sign in → JWT |
| GET | `/api/auth/me` | Current user |
| GET | `/api/skills` | Skill catalogue |
| GET | `/api/roles`, `/api/roles/{id}` | Roles and their required skills |
| GET / PUT | `/api/me/skills` | List / add-or-update my skill (`{skillId, proficiency 1-3}`) |
| DELETE | `/api/me/skills/{skillId}` | Remove skill |
| PUT | `/api/me/target-role` | Choose target role (`{roleId}`) |
| GET | `/api/analysis[?roleId=]` | Gap analysis and match % |
| POST / GET | `/api/roadmap/generate`, `/api/roadmap` | Generate / fetch roadmap |
| PATCH | `/api/roadmap/items/{id}` | Set status `NOT_STARTED / IN_PROGRESS / COMPLETED` |
| GET | `/api/dashboard` | Dashboard summary |
| POST | `/api/admin/skills`, `/api/admin/roles/{id}/skills`, `/api/admin/prerequisites` | Admin data management (ADMIN only; prerequisite cycles rejected) |

## Tests
```bash
cd backend && mvn test      # unit tests for score calculation, roadmap ordering and cycle detection
```

## Project structure
```
backend/   Spring Boot app  (engine, model, repo, service, controller, security, config, seed.json)
frontend/  Next.js app      (app/ pages, components/, lib/)
docker-compose.yml          PostgreSQL for local development
```
