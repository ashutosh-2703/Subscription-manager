package com.ashutosh.subscription.service;

import com.ashutosh.subscription.DTO.CreateUserRequest;
import com.ashutosh.subscription.DTO.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse saveUserData(CreateUserRequest request);
    List<UserResponse> getUserData();
    UserResponse getUserDataById(Long id);
}
