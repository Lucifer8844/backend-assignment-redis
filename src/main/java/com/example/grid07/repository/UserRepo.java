package com.example.grid07.repository;

import com.example.grid07.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<User, Long>{
	

}