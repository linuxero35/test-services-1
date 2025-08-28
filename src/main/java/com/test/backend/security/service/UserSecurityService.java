package com.test.backend.security.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.test.backend.model.UserEntity;
import com.test.backend.repository.user.UserRepository;

@Service
public class UserSecurityService {

	private final UserRepository userRepository;

	public UserSecurityService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public List<UserEntity> listUsers() {

		List<UserEntity> users = userRepository.findAll();

		return users;
	}
}