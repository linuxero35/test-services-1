package com.test.backend.controller.user;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.test.backend.dto.response.ResponseDTO;
import com.test.backend.dto.response.ResponseUserDTO;
import com.test.backend.dto.response.ResponseUsersDTO;
import com.test.backend.dto.usuario.UserDTO;
import com.test.backend.dto.usuario.UserStatusDTO;
import com.test.backend.exception.NotFoundUserException;
import com.test.backend.exception.UserAlreadyExistsException;
import com.test.backend.request.FindUserByFiltersRequestDTO;
import com.test.backend.service.user.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Log4j2
@RequiredArgsConstructor
@RestController
@RequestMapping(path = "/api/user")
public class UserController {

	private final UserService userService;

	@PostMapping(path = "/registration")
	public ResponseEntity<ResponseDTO> createUser(@Valid @RequestBody UserDTO userDTO) {
		ResponseEntity<ResponseDTO> response = null;
		try {
			userService.createUser(userDTO);

			response = ResponseEntity.ok(ResponseDTO.builder().message("Usuario creado correctamente").build());
		} catch (UserAlreadyExistsException e) {
			response = new ResponseEntity<>(ResponseDTO.builder().message("El usuario solicitado ya existe!").build(),
					HttpStatus.CONFLICT);
			log.error("createUser UserAlreadyExistsException: ", e);
		} catch (Exception e) {
			response = ResponseEntity.internalServerError()
					.body(ResponseDTO.builder().message("Error al crear el usuario!").build());
			log.error("createUser Exception: ", e);
		}

		return response;
	}

	@PutMapping(path = "/update")
	public ResponseEntity<ResponseDTO> updateUser(@Valid @RequestBody UserDTO userDTO) {
		ResponseEntity<ResponseDTO> response = null;
		try {
			userService.updateUser(userDTO);

			response = ResponseEntity.ok(ResponseDTO.builder().message("Usuario actualizado correctamente").build());
		} catch (NotFoundUserException e) {
			response = new ResponseEntity<>(ResponseDTO.builder().message("El usuario solicitado no existe!").build(),
					HttpStatus.NOT_FOUND);
			log.error("createUser UserAlreadyExistsException: ", e);
		} catch (Exception e) {
			response = ResponseEntity.internalServerError()
					.body(ResponseDTO.builder().message("Error al actualizar el usuario!").build());
			log.error("createUser Exception: ", e);
		}

		return response;
	}

	@GetMapping(path = "/get/{username}")
	public ResponseEntity<ResponseUserDTO> getUser(@PathVariable String username) {
		ResponseEntity<ResponseUserDTO> response = null;
		try {
			UserDTO userDTO = userService.readUser(username);

			response = ResponseEntity.ok(ResponseUserDTO.builder().message("OK").user(userDTO).build());
		} catch (NotFoundUserException e) {
			response = new ResponseEntity<>(
					ResponseUserDTO.builder().message("El usuario solicitado no existe!").build(),
					HttpStatus.NOT_FOUND);
			log.error("createUser UserAlreadyExistsException: ", e);
		} catch (Exception e) {
			response = ResponseEntity.internalServerError()
					.body(ResponseUserDTO.builder().message("Error al actualizar el usuario!").build());
			log.error("createUser Exception: ", e);
		}

		return response;
	}

	@GetMapping(path = "/get/all")
	public ResponseEntity<ResponseUsersDTO> getAllUsers() {
		ResponseEntity<ResponseUsersDTO> response = null;
		try {
			List<UserDTO> usersDTO = userService.readAllUsers();

			response = ResponseEntity.ok(ResponseUsersDTO.builder().message("OK").users(usersDTO).build());
		} catch (Exception e) {
			response = ResponseEntity.internalServerError()
					.body(ResponseUsersDTO.builder().message("Error al consultar los usuarios!").build());
			log.error("createUser Exception: ", e);
		}

		return response;
	}

	@GetMapping(path = "/get/byFilters")
	public ResponseEntity<ResponseUsersDTO> getUsersByFilters(@RequestParam(required = false) String nombre,
			@RequestParam(required = false) String estatus,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime fechaAltaInicial,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime fechaAltaFinal) {
		ResponseEntity<ResponseUsersDTO> response = null;
		try {
			List<UserDTO> usersDTO = userService.readUsersByFilters(FindUserByFiltersRequestDTO.builder().nombre(nombre)
					.estatus(estatus).fechaAltaInicial(fechaAltaInicial).fechaAltaFinal(fechaAltaFinal).build());

			response = ResponseEntity.ok(ResponseUsersDTO.builder().message("OK").users(usersDTO).build());
		} catch (IllegalArgumentException e) {
			response = ResponseEntity.badRequest().body(ResponseUsersDTO.builder()
					.message("Error al consultar se debe ingresar almenos un parámetro valido!").build());
			log.error("createUser Exception: ", e);
		} catch (Exception e) {
			response = ResponseEntity.internalServerError()
					.body(ResponseUsersDTO.builder().message("Error al consultar los usuarios!").build());
			log.error("createUser Exception: ", e);
		}

		return response;
	}

	@DeleteMapping(path = "/delete/{username}")
	public ResponseEntity<ResponseDTO> deleteUser(@PathVariable String username) {
		ResponseEntity<ResponseDTO> response = null;
		try {
			userService.deleteUser(username);

			response = ResponseEntity.ok(ResponseDTO.builder().message("Usuario eliminado correctamente").build());
		} catch (NotFoundUserException e) {
			response = new ResponseEntity<>(ResponseDTO.builder().message("El usuario no existe!").build(),
					HttpStatus.NOT_FOUND);
			log.error("createUser UserAlreadyExistsException: ", e);
		} catch (Exception e) {
			response = ResponseEntity.internalServerError()
					.body(ResponseDTO.builder().message("Error al aliminar el usuario!").build());
			log.error("createUser Exception: ", e);
		}

		return response;
	}

	@PutMapping(path = "/change/status")
	public ResponseEntity<ResponseDTO> changeStatusUsers(@Valid @RequestBody UserStatusDTO usersDTO) {
		ResponseEntity<ResponseDTO> response = null;
		try {
			userService.saveAllChangeStatus(usersDTO);

			response = ResponseEntity.ok(ResponseDTO.builder().message("Usuarios actualizados correctamente").build());
		} catch (Exception e) {
			response = ResponseEntity.internalServerError()
					.body(ResponseDTO.builder().message("Error al actualizar los usuarios!").build());
			log.error("createUser Exception: ", e);
		}

		return response;
	}
}
