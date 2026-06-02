package com.vms.dto.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

	@NotBlank(message = "Full name is required !!")
	@Size(min = 2,max = 100,message = "Name should be betwee 2-100 character !!")
	private String fullname;
	
	@NotBlank(message = "Email is required !!")
	private String email;
	
	@NotBlank(message = "Password is required !!")
	@Size(min = 8, message = "Password must be atleast 8 character")
	private String password;
	
	@Pattern(regexp = "^[0-9]{10}$",message = "Phone must be 10 digit !!")
	private String phone;
	
	@NotBlank(message = "Role is required !!")
	private String role;
	
	
}
