package com.careerpilot.user.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpilot.user.dto.ChangePasswordRequestDto;
import com.careerpilot.user.dto.LoginRequestDto;
import com.careerpilot.user.dto.LoginResponseDto;
import com.careerpilot.user.dto.RegistrationRequestDto;
import com.careerpilot.user.dto.UpdateProfileRequestDto;
import com.careerpilot.user.dto.UserResponseDto;
import com.careerpilot.user.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
	    this.userService = userService;
	}

	@PostMapping("/register")
    public ResponseEntity<UserResponseDto> registerUser(@Valid @RequestBody RegistrationRequestDto request) {
		UserResponseDto response= userService.registerUser(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

	@PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(
            @Valid @RequestBody LoginRequestDto request) {

        LoginResponseDto response = userService.loginUser(request);

        return ResponseEntity.ok(response);
    }

	@GetMapping("/profile")
	public ResponseEntity<UserResponseDto> getUserProfile(
	        Authentication authentication) {

	    String email = authentication.getName();

	    UserResponseDto response = userService.getUserProfile(email);

	    return ResponseEntity.ok(response);
	}

	@GetMapping("/{userId}")
	public ResponseEntity<UserResponseDto> getUserById(
	        @PathVariable Long userId,
	        Authentication authentication) {

	    UserResponseDto response =
	            userService.getUserProfile(
	                    userId,
	                    authentication.getName()
	            );

	    return ResponseEntity.ok(response);
	}

	@PutMapping("/profile")
	public ResponseEntity<UserResponseDto> updateProfile(
	        @Valid @RequestBody UpdateProfileRequestDto request,
	        Authentication authentication) {

	    String email = authentication.getName();

	    UserResponseDto response = userService.updateProfile(email, request);

	    return ResponseEntity.ok(response);
	}


	@PutMapping("/change-password")
	public ResponseEntity<String> changePassword(
	        @Valid @RequestBody ChangePasswordRequestDto request,
	        Authentication authentication) {

	    String email = authentication.getName();

	    userService.changePassword(email, request);

	    return ResponseEntity.ok("Password changed successfully");
	}

}
