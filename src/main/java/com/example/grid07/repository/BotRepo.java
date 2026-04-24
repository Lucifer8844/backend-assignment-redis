package com.example.grid07.repository;

import com.example.grid07.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BotRepo extends JpaRepository<Bot, Long> {
}