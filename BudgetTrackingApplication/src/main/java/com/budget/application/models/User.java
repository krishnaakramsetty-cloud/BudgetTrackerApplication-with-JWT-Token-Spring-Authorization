package com.budget.application.models;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String email;
    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) 
    private String password;
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private Account account;
    private String role;

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Account getAccount() {
		return account;
	}

	public void setAccount(Account account) {
		this.account = account;
	}

	

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	
	public User(Long id, String username, String email, String password, Account account, String role) {
		super();
		this.id = id;
		this.username = username;
		this.email = email;
		this.password = password;
		this.account = account;
		this.role = role;
	}

	public User() {
		
	}

	/*
	 * @Override public Collection<? extends GrantedAuthority> getAuthorities() { //
	 * FIX: Fallback to "USER" if the role property is null to prevent crashes
	 * String assignedRole = (this.role == null) ? "USER" : this.role; return
	 * List.of(new SimpleGrantedAuthority("ROLE_" + assignedRole)); }
	 */
	
	
	@Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        String assignedRole = (this.role == null) ? "USER" : this.role;
        authorities.add(new SimpleGrantedAuthority("ROLE_" + assignedRole.toUpperCase().trim()));
        return authorities;
    }
	}

