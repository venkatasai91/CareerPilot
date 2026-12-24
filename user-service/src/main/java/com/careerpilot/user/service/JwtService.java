package com.careerpilot.user.service;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey key;
	private final long expirationMS;

	public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-ms}") long expirationMS) {
		this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
		this.expirationMS = expirationMS;
	}


	public String generateToken(String email) {

		Date now=new Date();

		Date expiration=new Date(now.getTime()+expirationMS);

		return Jwts.builder()
				.subject(email)
				.issuedAt(now)
				.expiration(expiration)
				.signWith(key)
				.compact();

	}

	public String extractEmail(String token) {

		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload()
				.getSubject();

	}

	public boolean validateToken(String token, String email) {
		try {

            String tokenEmail = extractEmail(token);

            return tokenEmail.equals(email);

        } catch (JwtException | IllegalArgumentException exception) {

            return false;
        }
	}

}
