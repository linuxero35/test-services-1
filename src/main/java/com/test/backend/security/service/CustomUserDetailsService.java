package com.test.backend.security.service;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.test.backend.model.UserEntity;
import com.test.backend.repository.user.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		UserEntity user = userRepository.findByLogin(username);

		if (user == null) {
			throw new UsernameNotFoundException(
					new StringBuilder("User Not Found with Username: ").append(username).toString());
		}

		return new org.springframework.security.core.userdetails.User(user.getLogin(), user.getPassword(),
				Collections.emptyList());
	}

}
