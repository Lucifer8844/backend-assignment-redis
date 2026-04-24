#Backend-Assignmnent

#Tech Stack
- Framework: Spring Boot (Java)
- Database: PostgreSQL (Persistent Storage)
- Cache: Redis (Rate-limiting & Atomic operations)
- Container: Docker & Docker Compose

#Process of Thread saftey and Atomic Operations
To ensure this I have implemeted the following:
Thread Saftey
1. PostService.Java in this file below code is executed
public Long likePost(Long postId) {
    String key = "post:likes:" + postId;
    // This is the atomic operation
    return redisTemplate.opsForValue().increment(key); 
}
As REDIS is single-threaded, so we are using increment() method to maps to REDIS INCR command.
So even if 100 people try at the same time REDIS will put them in a queue
Atomic Locking for cooldown
2. PostService.java in this file below code is executed
String lockKey = "post:lock:user:" + userId;

// This is the Atomic Lock
Boolean isLocked = redisTemplate.opsForValue().setIfAbsent(lockKey, "active", 30, TimeUnit.SECONDS);

if (Boolean.FALSE.equals(isLocked)) {
    throw new RuntimeException("Cooldown active! Please wait 30 seconds.");
}
First we check if a user is allowed to post, then it blocks for the next 30Sec.
Now we are using setIfAbsent()
a. It checks if key exists
b. Create one if its missing
This works cause check and create can only happen in single atomic step


## How to Run
1. Run `docker-compose up -d`
2. Run the Spring Boot application.
3. Import the included Postman Collection JSON.
