package com.ecommerce.dto;

import com.ecommerce.entity.User;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String fullName;
    private String phone;
    private String address;
    private String avatarUrl;
    private User.UserRole role;
    private User.UserStatus status;
    private LocalDateTime createdAt;
}