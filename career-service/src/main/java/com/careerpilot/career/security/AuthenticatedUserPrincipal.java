package com.careerpilot.career.security;

public class AuthenticatedUserPrincipal {

	private final Long id;
	private final String email;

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
