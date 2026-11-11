package com.example.demo.service;

import com.example.demo.dto.LoginRequestDto;
import com.example.demo.dto.ResponseDto;
import com.example.demo.dto.UserDto;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDto> getUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(u -> new UserDto(u.getId(), u.getName(), u.getEmail(), u.getDisabled())).toList();
    }

    public ResponseDto updateUser(UserDto request) {
        User user = userRepository.findById(request.getId()).orElse(null);
        if (user == null) {
            return new ResponseDto(404, "User not found!");
        }
        if(!user.getEmail().equals(request.getEmail())){
            User check = userRepository.findByEmail(request.getEmail());
            if(check != null){
                return new ResponseDto(409, "A user with that email already exists!");
            }
        }
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setDisabled(request.getDisabled());
        userRepository.save(user);
        return new ResponseDto(200, "User updated successfully!");
    }

    public ResponseDto setUserPassword(LoginRequestDto request){
        User user = userRepository.findByEmail(request.getEmail());
        if(user == null){
            return new ResponseDto(404, "User not found!");
        }
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
        return new ResponseDto(200, "Success!");
    }
}
