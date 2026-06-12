package com.resumescreener.service;

import com.resumescreener.dto.response.PageResponse;
import com.resumescreener.dto.response.UserAdminResponse;
import com.resumescreener.entity.User;
import com.resumescreener.repository.ResumeRepository;
import com.resumescreener.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository   userRepository;
    private final ResumeRepository resumeRepository;

    @Transactional(readOnly = true)
    public PageResponse<UserAdminResponse> getAllUsers(int page, int size) {
        Pageable p = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return PageResponse.of(userRepository.findAll(p).map(this::toUserResponse));
    }

    private UserAdminResponse toUserResponse(User u) {
        return UserAdminResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .role(u.getRole().name())
                .createdAt(u.getCreatedAt())
                .resumeCount(resumeRepository.countByUserId(u.getId()))
                .build();
    }
}
