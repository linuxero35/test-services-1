package com.test.backend.service.user;

import java.util.List;

import com.test.backend.dto.usuario.UserDTO;
import com.test.backend.dto.usuario.UserStatusDTO;
import com.test.backend.request.FindUserByFiltersRequestDTO;

public interface UserService {

	void createUser(UserDTO user) throws Exception;

	UserDTO readUser(String username) throws Exception;

	void updateUser(UserDTO user) throws Exception;

	void deleteUser(String username) throws Exception;
	
	void saveAllChangeStatus(UserStatusDTO users) throws Exception;

	List<UserDTO> readAllUsers();
	
	List<UserDTO> readUsersByFilters(FindUserByFiltersRequestDTO filters) throws Exception;
}
