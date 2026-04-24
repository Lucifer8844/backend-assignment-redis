package com.example.grid07.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.grid07.repository.BotRepo;
import com.example.grid07.repository.PostRepo;
import com.example.grid07.repository.UserRepo;
import com.example.grid07.entity.Bot;
import com.example.grid07.entity.Post;
import com.example.grid07.entity.User;

@Service
public class PostService {
	
	@Autowired
	private PostRepo Postrepo;
	
	@Autowired
	private UserRepo userRepo;
	
	@Autowired
	private BotRepo botRepo;
	
	@Autowired
	private RedisService redisService;

	public Long likePost(Long postId) {
	    // Check if post exists in DB first
	    if (!Postrepo.existsById(postId)) {
	        throw new RuntimeException("Post not found");
	    }
	    // Update the Virality Engine in Redis
	    return redisService.incrementLikes(postId);
	}
	
	public Post createPost(Post post) {
	    // 1. Identify Actor (User or Bot)
	    String actorType = (post.getUser() != null) ? "user" : "bot";
	    Long actorId = (post.getUser() != null) ? post.getUser().getId() : post.getBot().getId();

	    // 2. REDIS GUARDRAIL: Check Cooldown
	    if (!redisService.isAllowed(actorType, actorId)) {
	        throw new RuntimeException("Cooldown active! Please wait 30 seconds before posting again.");
	    }

	    // 3. Validation: Ensure it's either a User OR a Bot
	    if ((post.getUser() == null && post.getBot() == null) || 
	        (post.getUser() != null && post.getBot() != null)) {
	        throw new RuntimeException("Post must belong to exactly one User or one Bot.");
	    }

	    post.setCreatedAt(LocalDateTime.now());

	    // 4. Attach actual User/Bot from DB (Your existing logic)
	    if (post.getUser() != null) {
	        User user = userRepo.findById(post.getUser().getId())
	                .orElseThrow(() -> new RuntimeException("User not found"));
	        post.setUser(user);
	    } else {
	        Bot bot = botRepo.findById(post.getBot().getId())
	                .orElseThrow(() -> new RuntimeException("Bot not found"));
	        post.setBot(bot);
	    }

	    // 5. Save to Database
	    Post savedPost = Postrepo.save(post);

	    // 6. NOTIFICATION ENGINE: Print the alert
	    System.out.println("NOTIFICATION: " + actorType + " " + actorId + " created a new post!");

	    return savedPost;
	}
	
//	public Post createPost(Post post) {
//	    // 1. Validation: Ensure it's either a User OR a Bot, not both or neither
//	    if ((post.getUser() == null && post.getBot() == null) || 
//	        (post.getUser() != null && post.getBot() != null)) {
//	        throw new RuntimeException("Post must belong to exactly one User or one Bot.");
//	    }
//
//	    post.setCreatedAt(LocalDateTime.now());
//
//	    // 2. Fetch and attach User if present
//	    if (post.getUser() != null) {
//	        User user = userRepo.findById(post.getUser().getId())
//	                .orElseThrow(() -> new RuntimeException("User not found"));
//	        post.setUser(user);
//	        post.setBot(null); // Ensure other is null
//	    }
//
//	    // 3. Fetch and attach Bot if present
//	    if (post.getBot() != null) {
//	        Bot bot = botRepo.findById(post.getBot().getId())
//	                .orElseThrow(() -> new RuntimeException("Bot not found"));
//	        post.setBot(bot);
//	        post.setUser(null); // Ensure other is null
//	    }
//
//	    
//	    return Postrepo.save(post);
//	}
}
