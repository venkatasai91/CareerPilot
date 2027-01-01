package com.careerpilot.ai.security;

public class AuthenticatedUserPrincipal {

	private Long id;
	private String email;
	
	
	public AuthenticatedUserPrincipal(Long id, String email) {
		
		this.id = id;
		this.email = email;
	}


	public Long getId() {
		return id;
	}


	

	public String getEmail() {
		return email;
	}


	
	
	
	
}
