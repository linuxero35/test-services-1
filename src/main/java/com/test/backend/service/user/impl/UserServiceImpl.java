package com.test.backend.service.user.impl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.test.backend.dto.login.LoginDTO;
import com.test.backend.dto.usuario.UserDTO;
import com.test.backend.dto.usuario.UserStatusDTO;
import com.test.backend.exception.InvalidUsernameException;
import com.test.backend.exception.NotFoundUserException;
import com.test.backend.exception.UserAlreadyExistsException;
import com.test.backend.model.UserEntity;
import com.test.backend.repository.user.UserRepository;
import com.test.backend.request.FindUserByFiltersRequestDTO;
import com.test.backend.service.user.UserService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final EntityManager entityManager; // Injected or obtained

	@Override
	public void createUser(UserDTO userDTO) throws Exception {
		Optional<UserEntity> userOptional = userRepository.findById(userDTO.getLoginData().getLogin());

		if (userOptional.isPresent()) {
			throw new UserAlreadyExistsException();
		}

		UserEntity entity = convertDtoToEntity(userDTO);

		userRepository.save(entity);
	}

	@Override
	public UserDTO readUser(String username) throws Exception {
		UserDTO userDTO = null;

		Optional<UserEntity> userOptional = userRepository.findById(username);

		if (userOptional.isPresent()) {
			userDTO = convertEntityToDTO(userOptional.get());
		} else {
			throw new NotFoundUserException();
		}

		return userDTO;
	}

	@Override
	public void updateUser(UserDTO userDTO) throws Exception {

		Optional<UserEntity> userOptional = userRepository.findById(userDTO.getLoginData().getLogin());

		if (userOptional.isEmpty()) {
			throw new NotFoundUserException();
		}

		UserEntity entity = convertDtoToEntity(userDTO);

		userRepository.save(entity);
	}

	@Override
	public void deleteUser(String username) throws Exception {

		Optional<UserEntity> userOptional = userRepository.findById(username);

		if (userOptional.isEmpty()) {
			throw new NotFoundUserException();
		}

		LocalDateTime fechaActual = LocalDateTime.now();

		userOptional.get().setEstatus("B");
		userOptional.get().setFechaBaja(fechaActual);
		userOptional.get().setFechaModificacion(fechaActual);

		userRepository.save(userOptional.get());
	}

	@Override
	public List<UserDTO> readAllUsers() {

		return userRepository.findAll().stream().map(u -> convertEntityToDTO(u)).collect(Collectors.toList());
	}

	@Override
	public void saveAllChangeStatus(UserStatusDTO usersDTO) throws Exception {
		List<UserEntity> usersEntity = userRepository.findAllById(usersDTO.getUsernames()).stream().map(u -> {
			u.setEstatus(usersDTO.getEstatus());
			return u;
		}).collect(Collectors.toList());

		userRepository.saveAll(usersEntity);
	}

	@SuppressWarnings({ "unchecked" })
	@Override
	public List<UserDTO> readUsersByFilters(FindUserByFiltersRequestDTO filters) throws Exception {

		if ((filters.getNombre() == null || filters.getNombre().isBlank())
				&& (filters.getEstatus() == null || filters.getEstatus().isBlank())
				&& filters.getFechaAltaInicial() == null && filters.getFechaAltaFinal() == null) {
			throw new IllegalArgumentException();
		}

		StringBuilder sql = new StringBuilder(
				"SELECT LOGIN,PASSWORD,INTENTOS,FECHAREVOCADO,FECHAVIGENCIA,NOACCESO,FECHAALTA,FECHAMODIFICACION,FECHABAJA,NOMBRE,APELLIDOPATERNO,APELLIDOMATERNO,EMAIL,ESTATUS,AREA,CLIENTE FROM usuario WHERE ");
		StringBuilder clausules = new StringBuilder("");

		if (filters.getNombre() != null && !filters.getNombre().isEmpty()) {
			clausules.append("and LOWER(nombre) like LOWER(:nombre) ");
		}

		if (filters.getEstatus() != null && !filters.getEstatus().isEmpty()) {
			clausules.append("and estatus = :estatus ");
		}

		if (filters.getFechaAltaInicial() != null && filters.getFechaAltaFinal() != null) {
			clausules.append(
					"and fechaalta BETWEEN TO_DATE(:fechaAltaInicial, 'YYYY-MM-DD') AND TO_DATE(:fechaAltaFinal, 'YYYY-MM-DD') ");
		} else if (filters.getFechaAltaInicial() != null) {
			clausules.append(
					"and fechaalta BETWEEN TO_DATE(:fechaAltaInicial, 'YYYY-MM-DD') AND TO_DATE(:fechaAltaInicial, 'YYYY-MM-DD') ");
		} else if (filters.getFechaAltaFinal() != null) {
			clausules.append(
					"and fechaalta BETWEEN TO_DATE(:fechaAltaFinal, 'YYYY-MM-DD') AND TO_DATE(:fechaAltaFinal, 'YYYY-MM-DD') ");
		}

		sql.append(clausules.substring(3));
		sql.append(" order by nombre ");

		// nombre = 'Eduardo' and estatus = 'A' and fechaalta BETWEEN
		// TO_DATE('2025-07-01', 'YYYY-MM-DD') AND TO_DATE('2025-08-31', 'YYYY-MM-DD')";

		// String sql = "SELECT * FROM users WHERE first_name = :firstName AND last_name
		// = :lastName";

		System.out.println(sql);
		Query query = entityManager.createNativeQuery(sql.toString());

		if (filters.getNombre() != null && !filters.getNombre().isEmpty()) {
			query.setParameter("nombre", filters.getNombre());
		}

		if (filters.getEstatus() != null && !filters.getEstatus().isEmpty()) {
			query.setParameter("estatus", filters.getEstatus());
		}

		if (filters.getFechaAltaInicial() != null && filters.getFechaAltaFinal() != null) {
			query.setParameter("fechaAltaInicial",
					DateTimeFormatter.ofPattern("yyyy/MM/dd").format(filters.getFechaAltaInicial()));
			query.setParameter("fechaAltaFinal",
					DateTimeFormatter.ofPattern("yyyy/MM/dd").format(filters.getFechaAltaFinal()));
		} else if (filters.getFechaAltaInicial() != null) {
			query.setParameter("fechaAltaInicial",
					DateTimeFormatter.ofPattern("yyyy/MM/dd").format(filters.getFechaAltaInicial()));
		} else if (filters.getFechaAltaFinal() != null) {
			query.setParameter("fechaAltaFinal",
					DateTimeFormatter.ofPattern("yyyy/MM/dd").format(filters.getFechaAltaFinal()));
		}

		return parseListObjectsToDTO(query.getResultList());
	}

	private List<UserDTO> parseListObjectsToDTO(List<Object[]> rows) {
		return rows.stream().map(r -> parseObjectToDTO(r)).collect(Collectors.toList());
	}

	private UserDTO parseObjectToDTO(Object[] row) {
		return UserDTO.builder()
				.loginData(LoginDTO.builder().login((String) row[0]).password((String) row[1])
						.intentos(((BigDecimal) row[2]).longValue())
						.fechaRevocado(row[3] != null ? ((Timestamp) row[3]).toLocalDateTime() : null)
						.fechaVigencia(row[4] != null ? ((Timestamp) row[4]).toLocalDateTime() : null)
						.noAcceso(row[5] != null ? ((BigDecimal) row[5]).intValue() : null)
						.fechaAlta(((Timestamp) row[6]).toLocalDateTime())
						.fechaModificacion(((Timestamp) row[7]).toLocalDateTime())
						.fechaBaja(row[8] != null ? ((Timestamp) row[8]).toLocalDateTime() : null).build())
				.nombre((String) row[9]).apellidoPaterno((String) row[10]).apellidoMaterno((String) row[11])
				.email((String) row[12]).estatus(String.valueOf(row[13])).area(((Integer) row[14]))
				.cliente(((BigDecimal) row[15]).longValue()).build();
	}

	private UserEntity convertDtoToEntity(UserDTO userDTO) {
		LocalDateTime fechaActual = LocalDateTime.now();

		return UserEntity.builder().login(userDTO.getLoginData().getLogin())
				.password(passwordEncoder.encode(userDTO.getLoginData().getPassword()))
				.intentos(userDTO.getLoginData().getIntentos())
				.fechaRevocado(userDTO.getEstatus().equals("R") ? fechaActual : null)
				.fechaVigencia(userDTO.getLoginData().getFechaVigencia()).noAcceso(userDTO.getLoginData().getNoAcceso())
				.nombre(userDTO.getNombre()).apellidoPaterno(userDTO.getApellidoPaterno())
				.apellidoMaterno(userDTO.getApellidoMaterno()).email(userDTO.getEmail()).area(userDTO.getArea())
				.cliente(userDTO.getCliente()).fechaAlta(userDTO.getLoginData().getFechaAlta())
				.fechaModificacion(fechaActual).fechaBaja(userDTO.getEstatus().equals("B") ? fechaActual : null)
				.estatus(userDTO.getEstatus()).build();
	}

	private UserDTO convertEntityToDTO(UserEntity entity) {
		return UserDTO.builder()
				.loginData(LoginDTO.builder().login(entity.getLogin()).password(entity.getPassword())
						.intentos(entity.getIntentos()).fechaRevocado(entity.getFechaRevocado())
						.fechaVigencia(entity.getFechaVigencia()).noAcceso(entity.getNoAcceso())
						.fechaAlta(entity.getFechaAlta()).fechaModificacion(entity.getFechaModificacion())
						.fechaBaja(entity.getFechaBaja()).build())
				.nombre(entity.getNombre()).apellidoPaterno(entity.getApellidoPaterno())
				.apellidoMaterno(entity.getApellidoMaterno()).email(entity.getEmail()).area(entity.getArea())
				.cliente(entity.getCliente()).estatus(entity.getEstatus()).build();
	}

}
