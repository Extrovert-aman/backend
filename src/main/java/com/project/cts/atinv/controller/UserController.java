package com.project.cts.atinv.controller;

import com.project.cts.atinv.dto.*;
import com.project.cts.atinv.entity.User.Status;
import com.project.cts.atinv.exception.ResourceNotFoundException;
import com.project.cts.atinv.service.UserService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserRegisterResponseDTO> addUser(@RequestBody UserRegisterDTO userDto){
        UserRegisterResponseDTO newUser=userService.registerUser(userDto);
        return new ResponseEntity<UserRegisterResponseDTO>(newUser, HttpStatus.CREATED);
    }
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable int userId,@RequestHeader("X-User-Id") String headerUserId,
            @RequestHeader("X-Role") String role){
        UserResponseDTO getUser=userService.getUserById(userId);
        return new ResponseEntity<UserResponseDTO>(getUser, HttpStatus.OK);

    }
    @PutMapping
    public ResponseEntity<String> updateUserById(
            @RequestHeader("X-User-Id") String headerUserId,
            @RequestHeader("X-Role") String role,
            @RequestBody UserUpdateDTO userUpdateDTO) {

    	int userId = Integer.parseInt(headerUserId);

        String updatedUser = userService.updateUserById(userUpdateDTO, userId);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }
//
   
    @PostMapping("/login")
    public ResponseEntity<AuthenticateResponseDTO> userLogin(@RequestBody AuthenticateDTO authenticateDTO){
        AuthenticateResponseDTO responseDTO=userService.userLogin(authenticateDTO);
        return new ResponseEntity<>(responseDTO,HttpStatus.OK);

    }
//    @PatchMapping("/{userId}")
//    public ResponseEntity<String> updateUserById(@RequestHeader("X-Role") String role, @RequestBody UserUpdateDTO userUpdateDTO,@PathVariable int userId){
//        String updatedUser=userService.updateUserById(userUpdateDTO ,userId);
//        return new ResponseEntity<String>(updatedUser,HttpStatus.OK);
//    }
    
    
    @GetMapping("/role/{userRole}")
    public ResponseEntity<List<UserResponseDTO>> getAllUsersByRole(@PathVariable String userRole,@RequestHeader("X-User-Id") int id,
            @RequestHeader("X-Role") String role){
    	if("ADMIN".equals(role)){
    		
    		List<UserResponseDTO> getUser=userService.getAllUsersByRole(userRole); 
    		return new ResponseEntity<>(getUser, HttpStatus.OK);
    	}
    	else
    		throw new ResourceNotFoundException("Not Authorized ", HttpStatus.FORBIDDEN);

    }
    
    @PatchMapping("/{userId}/{status}")
    public ResponseEntity<UserResponseDTO> updateUserStatus(@PathVariable int userId,@PathVariable Status status,
            @RequestHeader("X-User-Id") int headerUserId,@RequestHeader("X-Role") String role) {
    	if("ADMIN".equals(role)){
    		UserResponseDTO deletedUser = userService.updateUserStatus(userId,status);
        return new ResponseEntity<>(deletedUser, HttpStatus.OK);
    	}
    	else 
    		throw new ResourceNotFoundException("Not Authorized ", HttpStatus.FORBIDDEN);
    }


}
