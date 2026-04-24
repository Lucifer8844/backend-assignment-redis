package com.example.grid07.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Post {
	   @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    
	   @ManyToOne
	   @JoinColumn(name = "user_id", nullable = true)
	   private User user;

	   
	   @ManyToOne
	   @JoinColumn(name = "bot_id", nullable = true)
	   private Bot bot;

	    @Column(nullable = false, length = 1000)
	    private String content;

	    @Column(name = "created_at")
	    private LocalDateTime createdAt;

}
