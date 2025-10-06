package com.jobportalapp.Authentication.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobportalapp.Authentication.dto.UserAuthenticationDTO;

public interface UserAuthenticationRepo extends JpaRepository<UserAuthenticationDTO,Integer> {
	UserAuthenticationDTO findByUnameAndEmail(String uname, String email);

	UserAuthenticationDTO findByEmail(String email);
}
