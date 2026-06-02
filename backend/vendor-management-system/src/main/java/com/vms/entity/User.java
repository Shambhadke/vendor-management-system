package com.vms.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.web.jsf.FacesContextUtils;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name="full_name",nullable = false,length = 100)
	private String fullname;
	
	@Column(name="email",nullable = false,length = 100, unique = true)
	private String email;
	
	@Column(name="password_hash",nullable = false)
	private String passwordHash;
	
	@Column(name="phone",length = 20)
	private String phone;
	
	@Enumerated(EnumType.STRING)
	@Column(name="role",nullable = false)
	private Role role;
	
	@Enumerated(EnumType.STRING)
	@Column(name="status")
	private UserStatus status=UserStatus.ACTIVE;
	
	@Column(name="profile_image_url")
	private String profileImgUrl;
	
	@Column(name="address",columnDefinition = "TEXT")
	private String address;
	
	@Column(name="city")
	private String city;
	
	@Column(name="state")
	private String state;
	
	@CreationTimestamp
	@Column(name="created_at",updatable = false)
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	@Column(name="updated_at")
	private LocalDateTime updatedAt;
	
	//Enums
	public enum Role
	{
		CUSTOMER, VENDOR, ADMIN
	}
	public enum UserStatus
	{
		ACTIVE, INACTIVE, SUSPENDED, PENDING_VERIFICATION

	}

}
