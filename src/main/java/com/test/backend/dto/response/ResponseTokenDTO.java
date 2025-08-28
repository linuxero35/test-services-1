package com.test.backend.dto.response;

import java.io.Serializable;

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
public class ResponseTokenDTO extends ResponseDTO implements Serializable {

	private static final long serialVersionUID = 2822084990703011990L;

	private String token;
	
	private String username;
}
