package com.test.backend.dto.response;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@AllArgsConstructor
@NoArgsConstructor
@Data
@SuperBuilder
public class ResponseDTO implements Serializable {

	private static final long serialVersionUID = 3102353069225292508L;
	
	private String message;
}
