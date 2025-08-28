package com.test.backend.dto.usuario;

import java.io.Serializable;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserStatusDTO implements Serializable {
	
	private static final long serialVersionUID = 2044387766260730202L;
	
	@NotNull(message = "Los usuarios no pueden ser null")
	private List<String> usernames;
	@NotNull(message = "El estatus no puede ser null")
	private String estatus;

}
