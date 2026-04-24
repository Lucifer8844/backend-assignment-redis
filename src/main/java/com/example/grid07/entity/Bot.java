package com.example.grid07.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bot {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false, name = "name")
	    private String name;

	    @Column(length = 500, name = "persona_Description")
	    private String personaDescription;
}
