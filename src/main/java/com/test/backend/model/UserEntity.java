package com.test.backend.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Entity
@Table(name = "USUARIO")
public class UserEntity {

	@Id
	@Column(name = "LOGIN", updatable = false)
	private String login;

	@Column(name = "PASSWORD", nullable = false)
	private String password;

	@Column(name = "NOMBRE", nullable = false)
	private String nombre;

	@Column(name = "APELLIDOPATERNO")
	private String apellidoPaterno;

	@Column(name = "APELLIDOMATERNO")
	private String apellidoMaterno;

	@Column(name = "EMAIL")
	private String email;

	@Column(name = "AREA")
	private Integer area;

	@Column(name = "CLIENTE", nullable = false)
	private Long cliente;

	@Column(name = "FECHAALTA", nullable = false, updatable = false)
	private LocalDateTime fechaAlta;

	@Column(name = "FECHAMODIFICACION", nullable = false)
	private LocalDateTime fechaModificacion;

	@Column(name = "FECHABAJA")
	private LocalDateTime fechaBaja;

	@Column(name = "INTENTOS")
	private Long intentos;
	
	@Column(name = "ESTATUS")
	private String estatus;

	@Column(name = "FECHAREVOCADO")
	private LocalDateTime fechaRevocado;

	@Column(name = "FECHAVIGENCIA")
	private LocalDateTime fechaVigencia;

	@Column(name = "NOACCESO")
	private Integer noAcceso;

}
