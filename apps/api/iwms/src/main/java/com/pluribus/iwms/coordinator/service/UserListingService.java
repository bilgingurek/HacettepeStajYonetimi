package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.coordinator.dto.UserListItemDTO;
import com.pluribus.iwms.coordinator.dto.UserListResponse;
import com.pluribus.iwms.coordinator.dto.UserStatsDTO;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserListingService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @Transactional(readOnly = true)
    public UserListResponse listUsers(int page, int size, String search, RoleName roleName, AccountStatus accountStatus) {
        // Build a pre-lowercased %term% pattern; null means "no filter".
        // Wildcards live here so the JPQL query avoids LOWER(CONCAT(...)) which
        // PostgreSQL rejects when it infers bytea parameter types.
        String searchPattern = (search == null || search.isBlank())
                ? null
                : "%" + search.trim().toLowerCase() + "%";

        PageRequest pageable = PageRequest.of(page, size, Sort.by("firstName").ascending().and(Sort.by("lastName").ascending()));
        Page<User> userPage = userRepository.findAllFiltered(roleName, accountStatus, searchPattern, pageable);

        Set<Long> userIdsOnPage = userPage.stream().map(User::getId).collect(Collectors.toSet());
        Map<Long, StudentProfile> profilesByUserId = studentProfileRepository.findAllByUserIdIn(userIdsOnPage)
                .stream()
                .collect(Collectors.toMap(sp -> sp.getUser().getId(), sp -> sp));

        List<UserListItemDTO> content = userPage.stream()
                .map(u -> toDTO(u, Optional.ofNullable(profilesByUserId.get(u.getId()))))
                .toList();

        return new UserListResponse(
                content,
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalElements(),
                userPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public UserStatsDTO getStats() {
        long totalUsers = userRepository.count();
        long activeStudents = userRepository.countByRoleNameAndAccountStatus(RoleName.STUDENT, AccountStatus.ACTIVE);
        long pendingSetup = userRepository.countByAccountStatus(AccountStatus.PENDING);
        return new UserStatsDTO(totalUsers, activeStudents, pendingSetup);
    }

    private UserListItemDTO toDTO(User user, Optional<StudentProfile> profile) {
        List<String> roles = user.getUserRoles().stream()
                .map(ur -> ur.getRole().getName().name())
                .sorted()
                .toList();

        return new UserListItemDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                roles,
                user.getAccountStatus().name(),
                user.isEnabled(),
                user.getCreatedAt(),
                profile.map(StudentProfile::getStudentNumber).orElse(null),
                profile.map(StudentProfile::getDepartment).orElse(null)
        );
    }
}
