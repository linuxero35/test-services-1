package com.test.backend.dto.usuario;

import java.io.Serializable;

import com.test.backend.dto.login.LoginDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class UserDTO implements Serializable {

	private static final long serialVersionUID = 7886854589325433083L;

	@NotNull(message = "El nombre no puede ser null")
	private String nombre;
	private String apellidoPaterno;
	private String apellidoMaterno;
	@Email
	private String email;
	private Integer area;
	@NotNull(message = "El estatus no puede ser null")
	private String estatus;
	@NotNull(message = "El cliente no puede ser null")
	private Long cliente;
	@Valid
	private LoginDTO loginData;

}