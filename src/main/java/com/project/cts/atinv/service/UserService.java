package com.project.cts.atinv.service;

import java.util.List;

import com.project.cts.atinv.dto.*;
import com.project.cts.atinv.entity.User;
import com.project.cts.atinv.entity.User.Status;

public interface UserService {
    UserRegisterResponseDTO registerUser(UserRegisterDTO userDto);

    UserResponseDTO getUserById(int userId);

    String updateUserById(UserUpdateDTO userUpdateDTO, int userId);

    String deleteByUserId(int userId);

    AuthenticateResponseDTO userLogin(AuthenticateDTO authenticateDTO);

	List<UserResponseDTO> getAllUsersByRole(String userRole);

	UserResponseDTO updateUserStatus(int userId, Status status);
}
