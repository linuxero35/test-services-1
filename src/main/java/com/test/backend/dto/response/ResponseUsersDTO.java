package com.test.backend.dto.response;

import java.io.Serializable;
import java.util.List;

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
public class ResponseUsersDTO  extends ResponseDTO implements Serializable  {
	private static final long serialVersionUID = -4379121415488736116L;
	
	private List<UserDTO> users;
}
