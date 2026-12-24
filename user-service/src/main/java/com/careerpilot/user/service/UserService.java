package com.careerpilot.user.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.careerpilot.user.dto.ChangePasswordRequestDto;
import com.careerpilot.user.dto.LoginRequestDto;
import com.careerpilot.user.dto.LoginResponseDto;
import com.careerpilot.user.dto.RegistrationRequestDto;
import com.careerpilot.user.dto.UpdateProfileRequestDto;
import com.careerpilot.user.dto.UserResponseDto;
import com.careerpilot.user.entity.User;
import com.careerpilot.user.exception.EmailAlreadyExistsException;
import com.careerpilot.user.exception.IncorrectCurrentPasswordException;
import com.careerpilot.user.exception.InvalidCredentialsException;
import com.careerpilot.user.exception.UserNotFoundException;
import com.careerpilot.user.repository.UserRepository;

@Service
public class UserService {


	private final UserRepository userRepository;
	private final JwtService jwtService;
	private final PasswordEncoder passwordEncoder;

	public UserService(
	        UserRepository userRepository,
	        PasswordEncoder passwordEncoder,
	        JwtService jwtService) {

	    this.userRepository = userRepository;
	    this.passwordEncoder = passwordEncoder;
	    this.jwtService = jwtService;
	}


	public UserResponseDto registerUser(RegistrationRequestDto request) {

		if (userRepository.existsByEmail(request.getEmail())) {
	        throw new EmailAlreadyExistsException("Email already registered");
	    }

		String encodedPassword=passwordEncoder.encode(request.getPassword());

		User newUser=new User(request.getName(), request.getEmail(), encodedPassword);

		User user = userRepository.save(newUser);


		return new UserResponseDto(user.getId(),user.getName(),user.getEmail(),user.getRole());

	}

	public LoginResponseDto loginUser(LoginRequestDto request) {

		User user=userRepository.findByEmail(request.getEmail())
				.orElseThrow(()-> new InvalidCredentialsException("Invalid email or password"));


		if (!passwordEncoder.matches(request.getPassword(),user.getPassword())) {
		    throw new InvalidCredentialsException(
		        "Invalid email or password"
		    );
		}

		if (!user.isEnabled()) {
		    throw new InvalidCredentialsException("Invalid email or password");
		}

		String token=jwtService.generateToken(user.getEmail());

		return new LoginResponseDto(
				token,
				"Bearer",
				user.getId(),
				user.getName(),
				user.getEmail()
				);

	}

	public UserResponseDto getUserProfile(String email) {

	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() ->
	            new UserNotFoundException("User not found"));

	    return new UserResponseDto(
	            user.getId(),
	            user.getName(),
	            user.getEmail(),
	            user.getRole()
	    );
	}

	public UserResponseDto getUserProfile(
	        Long userId,
	        String email) {

	    User currentUser = userRepository.findByEmail(email)
	            .orElseThrow(() ->
	                new AccessDeniedException("Access denied"));

	    if (!currentUser.getId().equals(userId)) {
	        throw new AccessDeniedException(
	                "You cannot access another user's profile");
	    }

	    return new UserResponseDto(
	            currentUser.getId(),
	            currentUser.getName(),
	            currentUser.getEmail(),
	            currentUser.getRole()
	    );
	}

	public UserResponseDto updateProfile(
	        String email,
	        UpdateProfileRequestDto request) {

	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() -> new UserNotFoundException("User not found"));

	    user.setName(request.getName());

	    User updatedUser = userRepository.save(user);

	    return new UserResponseDto(
	            updatedUser.getId(),
	            updatedUser.getName(),
	            updatedUser.getEmail(),
	            updatedUser.getRole()
	    );
	}

	public void changePassword(String email, ChangePasswordRequestDto request) {

	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() -> new UserNotFoundException("User not found"));

	    if (!passwordEncoder.matches(
	            request.getCurrentPassword(),
	            user.getPassword())) {

	        throw new IncorrectCurrentPasswordException(
	                "Current password is incorrect");
	    }

	    if (passwordEncoder.matches(
	            request.getNewPassword(),
	            user.getPassword())) {

	        throw new IllegalArgumentException(
	                "New password must be different from current password");
	    }

	    String encodedPassword = passwordEncoder.encode(request.getNewPassword());

	    user.setPassword(encodedPassword);

	    userRepository.save(user);
	}

	public List<UserResponseDto> getAllUsers() {

	    List<User> users = userRepository.findAll();

	    List<UserResponseDto> response = new ArrayList<>();

	    for (User user : users) {

	        UserResponseDto userDto = new UserResponseDto(
	                user.getId(),
	                user.getName(),
	                user.getEmail(),
	                user.getRole()
	        );

	        response.add(userDto);
	    }

	    return response;
	}

	public void deactivateUser(Long userId) {

	    User user = userRepository.findById(userId)
	            .orElseThrow(() -> new UserNotFoundException("User not found"));

	    user.setEnabled(false);

	    userRepository.save(user);
	}


	public void activateUser(Long userId) {

	    User user = userRepository.findById(userId)
	            .orElseThrow(() -> new UserNotFoundException("User not found"));

	    user.setEnabled(true);

	    userRepository.save(user);
	}

}
