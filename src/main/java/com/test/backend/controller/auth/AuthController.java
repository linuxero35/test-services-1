package com.test.backend.controller.auth;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.test.backend.dto.login.LoginDTO;
import com.test.backend.dto.response.ResponseTokenDTO;
import com.test.backend.exception.InvalidDateException;
import com.test.backend.model.UserEntity;
import com.test.backend.repository.user.UserRepository;
import com.test.backend.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping(path = "/api/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final JwtUtil jwtUtil;
	private final UserRepository userRepository;

	@PostMapping(path = "/token")
	public ResponseEntity<ResponseTokenDTO> authenticateUser(@RequestBody LoginDTO user) {
		ResponseEntity<ResponseTokenDTO> response = null;
		try {
			Authentication authentication = authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(user.getLogin(), user.getPassword()));
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();

			Optional<UserEntity> userOptional = userRepository.findById(userDetails.getUsername());

			LocalDateTime today = LocalDateTime.now();

			if (userOptional.get().getFechaVigencia() != null
					&& today.toLocalDate().isAfter(userOptional.get().getFechaVigencia().toLocalDate())) {
				throw new InvalidDateException();
			}

			response = ResponseEntity.ok(ResponseTokenDTO.builder().token(jwtUtil.generateToken(user.getLogin()))
					.username(user.getLogin()).message("OK").build());
		} catch (AuthenticationException e) {
			response = new ResponseEntity<>(ResponseTokenDTO.builder().message("Usuario no autorizado").build(),

					HttpStatus.UNAUTHORIZED);
		} catch (InvalidDateException e) {
			response = new ResponseEntity<>(
					ResponseTokenDTO.builder().message("Usuario no autorizado fecha de vigencia vencida").build(),
					HttpStatus.UNAUTHORIZED);
		} catch (Exception e) {
			response = new ResponseEntity<>(ResponseTokenDTO.builder().message("Erros al generar el token").build(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}

		return response;
	}
}
