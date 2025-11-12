package com.project.cts.atinv.dto;

import com.project.cts.atinv.entity.User.Status;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDTO {
    private int guestId;
    private String name;
    private String role;
    private String email;
    private Status status;
    private String contactNo;
    
}
