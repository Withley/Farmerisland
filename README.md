# Farmerİsland · EcoTrace

Eco marketplace — Spring Boot API + Next.js UI.

## One command start (Windows)

**Requirements:** [Java 17](https://adoptium.net), [Maven](https://maven.apache.org), [Node.js 20+](https://nodejs.org)

```powershell
winget install Microsoft.OpenJDK.17
winget install Apache.Maven
winget install OpenJS.NodeJS.LTS
```

Then double-click **`start.bat`** or run:

```powershell
.\start.ps1
```

Opens:
- **App:** http://localhost:3000/en  
- **API:** http://localhost:8080/api  

**Uses MySQL** database `farmerisland` (user `root`, password in `backend/.env.example`). Flyway auto-creates tables and demo data on first API start.

**MySQL empty?** Run `scripts/reset-mysql.sql` in MySQL Workbench, then `.\start.ps1` again.

**Optional H2 (no MySQL):** `$env:SPRING_PROFILES_ACTIVE="dev"; cd backend; mvn spring-boot:run`

### Demo login

| Email | Password |
|-------|----------|
| `consumer@demo.az` | `Password123!` |
| `farmer1@greenvalley.az` | `Password123!` |
| `admin@farmerisland.az` | `Password123!` |

---

## What `start.ps1` does

1. Copies project to `C:\FarmerIsland` if your path has special characters (e.g. `İ`)
2. Builds Spring Boot with **dev** profile (H2 database + demo data)
3. Starts API on port **8080**
4. Starts Next.js on port **3000**

---

## Production (MySQL)

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE="prod"
mvn spring-boot:run
```

Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` in environment or `application.yml`.

---

## API docs

See [docs/API.md](docs/API.md)
