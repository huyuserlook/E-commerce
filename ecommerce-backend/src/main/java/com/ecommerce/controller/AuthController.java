package com.ecommerce.controller;

import com.ecommerce.dto.LoginRequest;
import com.ecommerce.dto.LoginResponse;
import com.ecommerce.dto.UserDTO;
import com.ecommerce.dto.ResponseDTO;
import com.ecommerce.entity.User;
import com.ecommerce.security.JwtTokenProvider;
import com.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserDTO userDTO) {
        try {
            userDTO.setRole(User.UserRole.CUSTOMER);
            UserDTO createdUser = userService.createUser(userDTO);
            return ResponseEntity.ok(new ResponseDTO("success", "Đăng ký thành công", createdUser));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ResponseDTO("error", e.getMessage(), null));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            if (loginRequest.getUsername() == null || loginRequest.getUsername().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ResponseDTO("error", "Username hoặc email không được để trống", null));
            }
            String login = loginRequest.getUsername().trim();
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(login, loginRequest.getPassword())
            );

            String token = jwtTokenProvider.generateToken(authentication);
            UserDTO user = userService.getUserByLogin(login);

            LoginResponse response = LoginResponse.builder()
                    .token(token)
                    .user(user)
                    .build();

            log.info("User logged in: {}", login);
            return ResponseEntity.ok(new ResponseDTO("success", "Đăng nhập thành công", response));
        } catch (Exception e) {
            log.error("Login error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ResponseDTO("error", "Username hoặc password không đúng", null));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(new ResponseDTO("success", "Đăng xuất thành công", null));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestParam String username) {
        try {
            UserDTO user = userService.getUserByUsername(username);
            return ResponseEntity.ok(new ResponseDTO("success", "OK", user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ResponseDTO("error", "User not found", null));
        }
    }
}