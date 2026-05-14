# ⚡ Redis Guardrails API

A production-ready **Spring Boot backend** implementing thread-safe guardrails for a social platform using **Redis** for atomic operations, rate limiting, virality scoring, and bot detection.

---

## 🎯 Problem Statement

In any high-traffic social platform, concurrent user interactions create race conditions — two users liking the same post simultaneously, bots flooding the system, or viral content getting inconsistent like counts. This API solves all of that using Redis as the backbone for concurrency control.

---

## ✨ Features

- ⚛️ **Atomic Like Counts** — Race-condition-free post likes using Redis `INCR` (single-threaded, no locks needed)
- 🤖 **Bot Detection & Rate Limiting** — Cooldown enforcement using Redis TTL-based atomic locks (`SET NX EX`)
- 🔥 **Virality Scoring** — Tracks and scores post engagement in real time
- 🚦 **Concurrency Control** — Thread-safe operations ensuring data consistency under load
- 🐳 **Dockerized Setup** — One-command startup with Docker Compose

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java | Core language |
| Spring Boot | REST API framework |
| Redis | Atomic ops, rate limiting, caching |
| PostgreSQL | Persistent data storage |
| Docker & Docker Compose | Containerized local setup |
| Maven | Dependency management |
| Postman | API testing collection included |

---

## 🏗️ Architecture & Key Design Decisions

### 1. Thread-Safe Like Counts (Redis INCR)

```java
// PostService.java
public Long likePost(Long postId) {
    String key = "post:likes:" + postId;
    // Redis INCR is atomic — no race conditions even with 1000 concurrent users
    return redisTemplate.opsForValue().increment(key);
}
```

**Why this works**: Redis is single-threaded internally, so `INCR` is guaranteed atomic. Even if 1,000 users hit the endpoint simultaneously, Redis queues the operations — no lost updates, no duplicate counts.

---

### 2. User Cooldown (Atomic Lock with TTL)

```java
// PostService.java
String lockKey = "post:lock:user:" + userId;

// SET NX EX — atomic check-and-set in a single Redis command
Boolean isLocked = redisTemplate.opsForValue()
    .setIfAbsent(lockKey, "active", 30, TimeUnit.SECONDS);

if (Boolean.FALSE.equals(isLocked)) {
    throw new RuntimeException("Cooldown active. Please wait 30 seconds.");
}
```

**Why this works**: `setIfAbsent()` maps to Redis `SET NX EX` — it checks if a key exists AND creates it in one atomic step. This prevents the classic TOCTOU (Time-Of-Check-Time-Of-Use) race condition that would occur with a separate check + set.

---

### 3. Virality Scoring

Real-time scoring based on interaction frequency and recency, stored and updated atomically in Redis to prevent stale reads.

---

## 🚀 How to Run

### Prerequisites
- Docker & Docker Compose installed

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/Lucifer8844/backend-assignment-redis.git
cd backend-assignment-redis

# 2. Start Redis + PostgreSQL containers
docker-compose up -d

# 3. Run the Spring Boot application
./mvnw spring-boot:run

# 4. Import the Postman collection for testing
# File: Grid07_Backend_postman_collection.json
```

That's it — the API is running at `http://localhost:8080`.

---

## 📁 Project Structure

```
backend-assignment-redis/
├── src/
│   └── main/java/
│       ├── controller/       # REST endpoints
│       ├── service/          # Business logic (Redis ops here)
│       ├── model/            # JPA entities
│       └── repository/       # Spring Data repos
├── docker-compose.yml        # Redis + PostgreSQL setup
├── Grid07_Backend_postman_collection.json  # API test collection
└── pom.xml
```

---

## 📬 API Endpoints (via Postman Collection)

Import `Grid07_Backend_postman_collection.json` into Postman to test all endpoints.

Key endpoints include:
- `POST /posts/{id}/like` — Like a post (atomic, bot-protected)
- `GET /posts/{id}/score` — Get virality score
- `POST /posts` — Create a new post (cooldown enforced)

---

## 🔮 Future Improvements

- [ ] JWT-based authentication
- [ ] Redis Pub/Sub for real-time notifications
- [ ] Leaderboard using Redis Sorted Sets (`ZADD` / `ZRANGE`)
- [ ] Swagger/OpenAPI documentation

---

## 👨‍💻 Author

**Lucifer8844** — [GitHub](https://github.com/Lucifer8844)

---
