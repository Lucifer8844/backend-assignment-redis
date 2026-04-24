package com.example.grid07.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RedisService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 1. COOLDOWN CHECK (The Guardrail)
    public boolean isAllowed(String actorType, Long id) {
        String key = "cooldown:" + actorType + ":" + id;
        
        // If the key exists, it means the user/bot is in "cooldown"
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            return false;
        }

        // If not in cooldown, set a key that expires in 30 seconds
        redisTemplate.opsForValue().set(key, "active", 30, TimeUnit.SECONDS);
        return true;
    }

    // 2. VIRALITY ENGINE (Atomic Increment)
    public Long incrementLikes(Long postId) {
        String key = "virality:post:" + postId + ":likes"; 
        return redisTemplate.opsForValue().increment(key);
    }
    
    public Integer getLikes(Long postId) {
        Object val = redisTemplate.opsForValue().get("likes:post:" + postId);
        return val != null ? (Integer) val : 0;
    }
    

    public void incrementCommentCount(Long postId) {
        String key = "virality:post:" + postId + ":comments";
        redisTemplate.opsForValue().increment(key);
    }
}