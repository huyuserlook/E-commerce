package com.ecommerce.service;

import com.ecommerce.dto.UserDTO;
import com.ecommerce.entity.ShoppingCart;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.ValidationException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.util.MediaUrlUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDTO createUser(UserDTO userDTO) {
        if (userRepository.existsByUsername(userDTO.getUsername())) {
            throw new ValidationException("Username da ton tai");
        }
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new ValidationException("Email da ton tai");
        }

        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setEmail(userDTO.getEmail());
        user.setFullName(userDTO.getFullName());
        user.setPhone(userDTO.getPhone());
        user.setAddress(userDTO.getAddress());
        user.setAvatarUrl(userDTO.getAvatarUrl());
        user.setRole(userDTO.getRole() != null ? userDTO.getRole() : User.UserRole.CUSTOMER);
        user.setStatus(userDTO.getStatus() != null ? userDTO.getStatus() : User.UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        if (savedUser.getRole() == User.UserRole.CUSTOMER) {
            ShoppingCart cart = ShoppingCart.builder()
                    .user(savedUser)
                    .totalItems(0)
                    .build();
            cartRepository.save(cart);
        }

        log.info("Tao user moi: {}", savedUser.getUsername());
        return mapToDTO(savedUser);
    }

    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay user voi id: " + id));
        return mapToDTO(user);
    }

    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay user: " + username));
        return mapToDTO(user);
    }

    public UserDTO getUserByLogin(String login) {
        User user = userRepository.findByUsernameOrEmail(login.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay user: " + login));
        return mapToDTO(user);
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay user"));

        if (userDTO.getFullName() != null) {
            user.setFullName(userDTO.getFullName());
        }
        // FIX: cập nhật email (kiểm tra trùng với user khác)
        if (userDTO.getEmail() != null && !userDTO.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(userDTO.getEmail())) {
                throw new ValidationException("Email nay da duoc su dung boi tai khoan khac");
            }
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getPhone() != null) {
            user.setPhone(userDTO.getPhone());
        }
        if (userDTO.getAddress() != null) {
            user.setAddress(userDTO.getAddress());
        }
        if (userDTO.getAvatarUrl() != null) {
            user.setAvatarUrl(userDTO.getAvatarUrl());
        }
        if (userDTO.getStatus() != null) {
            user.setStatus(userDTO.getStatus());
        }

        User updatedUser = userRepository.save(user);
        log.info("Cap nhat user: {}", updatedUser.getUsername());
        return mapToDTO(updatedUser);
    }

    /**
     * Đổi mật khẩu — kiểm tra mật khẩu hiện tại trước khi cập nhật.
     */
    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay user: " + username));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new ValidationException("Mat khau hien tai khong chinh xac");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new ValidationException("Mat khau moi phai co it nhat 6 ky tu");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Doi mat khau thanh cong cho user: {}", username);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay user"));
        userRepository.delete(user);
        log.info("Xoa user: {}", user.getUsername());
    }

    public boolean isValidCredentials(String username, String password) {
        User user = userRepository.findByUsernameOrEmail(username.trim()).orElse(null);
        if (user == null) return false;
        return passwordEncoder.matches(password, user.getPassword());
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User khong ton tai"));
    }

    private UserDTO mapToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .address(user.getAddress())
                .avatarUrl(MediaUrlUtil.avatarOrDefault(user.getAvatarUrl(), user.getUsername()))
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }
}