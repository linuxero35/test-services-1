package com.test.backend.dto.response;

import java.io.Serializable;

import com.test.backend.dto.usuario.UserDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@AllArgsConstructor
@NoArgsConstructor
@Data
@SuperBuilder
@EqualsAndHashCode(callSuper=false)
public class ResponseUserDTO  extends ResponseDTO implements Serializable  {
	
	private static final long serialVersionUID = 2864363509878766015L;
	
	private UserDTO user;

}
