package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.coordinator.domain.CoordinatorProfile;
import com.pluribus.iwms.coordinator.dto.CreateStudentRequest;
import com.pluribus.iwms.coordinator.dto.CreateStudentResponse;
import com.pluribus.iwms.coordinator.dto.CreateUserRequest;
import com.pluribus.iwms.coordinator.dto.CreateUserResponse;
import com.pluribus.iwms.coordinator.dto.StudentImportErrorItem;
import com.pluribus.iwms.coordinator.dto.StudentImportResultResponse;
import com.pluribus.iwms.coordinator.dto.StudentImportRow;
import com.pluribus.iwms.coordinator.exception.DuplicateStudentException;
import com.pluribus.iwms.coordinator.repository.CoordinatorProfileRepository;
import com.pluribus.iwms.internship.domain.enums.MandatoryInternshipEligibilityStatus;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import com.pluribus.iwms.supervisor.domain.SupervisorProfile;
import com.pluribus.iwms.supervisor.repository.SupervisorProfileRepository;
import com.pluribus.iwms.user.domain.TeachingAssistantProfile;
import com.pluribus.iwms.user.repository.TeachingAssistantProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserImportService {

    private final ExcelStudentParser parser;
    private final StudentImportValidationService validationService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CoordinatorProfileRepository coordinatorProfileRepository;
    private final SupervisorProfileRepository supervisorProfileRepository;
    private final TeachingAssistantProfileRepository teachingAssistantProfileRepository;

    @Transactional
    public StudentImportResultResponse importStudents(MultipartFile file) {
        List<StudentImportRow> rows = parser.parse(file);

        List<StudentImportErrorItem> validationErrors = validationService.validate(rows);
        if (!validationErrors.isEmpty()) {
            return StudentImportResultResponse.failure(rows.size(), validationErrors);
        }

        Role studentRole = roleRepository.findByName(RoleName.STUDENT)
                .orElseThrow(() -> new IllegalStateException(
                        "STUDENT role is not seeded in the database. " +
                                "Ensure V1 migration has run before using the import endpoint."
                ));

        List<StudentImportErrorItem> conflictErrors = checkEmailConflicts(rows);
        if (!conflictErrors.isEmpty()) {
            return StudentImportResultResponse.failure(rows.size(), conflictErrors);
        }

        int inserted = 0;
        int updated = 0;

        for (StudentImportRow row : rows) {
            Optional<StudentProfile> existingProfile =
                    studentProfileRepository.findByStudentNumber(row.getStudentNumber());

            if (existingProfile.isPresent()) {
                updateStudentAndProfile(existingProfile.get(), row, studentRole);
                updated++;
            } else {
                createStudentAndProfile(row, studentRole);
                inserted++;
            }
        }

        log.info("Student import complete: totalRows={}, inserted={}, updated={}",
                rows.size(), inserted, updated);

        return StudentImportResultResponse.success(rows.size(), inserted, updated);
    }

    // ─── Single Student Creation ───────────────────────────────────────────────

    @Transactional
    public CreateStudentResponse createStudent(CreateStudentRequest req) {
        // Duplicate email check
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new DuplicateStudentException("email",
                    "A user with email '" + req.getEmail() + "' already exists");
        }

        // Duplicate student-number check
        if (studentProfileRepository.findByStudentNumber(req.getStudentNumber()).isPresent()) {
            throw new DuplicateStudentException("studentNumber",
                    "Student number '" + req.getStudentNumber() + "' is already in use");
        }

        Role studentRole = roleRepository.findByName(RoleName.STUDENT)
                .orElseThrow(() -> new IllegalStateException(
                        "STUDENT role is not seeded in the database."));

        User user = User.builder()
                .email(req.getEmail())
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build();

        user = userRepository.save(user);
        ensureStudentRole(user, studentRole);

        StudentProfile profile = StudentProfile.builder()
                .user(user)
                .studentNumber(req.getStudentNumber())
                .department(req.getDepartment())
                .classYear(req.getClassYear())
                .programType(blankToNull(req.getProgramType()))
                .mandatoryInternshipEligibilityStatus(
                        MandatoryInternshipEligibilityStatus.valueOf(
                                req.getMandatoryInternshipEligibilityStatus().trim().toUpperCase()
                        )
                )
                .build();

        studentProfileRepository.save(profile);

        log.info("Single student created: userId={}, email={}, studentNumber={}",
                user.getId(), user.getEmail(), req.getStudentNumber());

        return CreateStudentResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .studentNumber(req.getStudentNumber())
                .message("Student account created successfully")
                .build();
    }

    // ─── Generic User Creation (COORDINATOR / SUPERVISOR / TEACHING_ASSISTANT) ───

    /**
     * Creates a single non-student user account (user + role-specific profile).
     * <p>
     * ADMIN creation is explicitly rejected. Use the dedicated student endpoint
     * ({@code POST /api/coordinator/students/create}) for STUDENT accounts.
     * </p>
     *
     * @throws IllegalArgumentException  if the requested role is ADMIN or STUDENT
     * @throws DuplicateStudentException if the email is already registered
     * @throws IllegalStateException     if a required role is not seeded in the database
     */
    @Transactional
    public CreateUserResponse createUser(CreateUserRequest req) {
        RoleName roleName = req.getRole();

        if (roleName == RoleName.ADMIN) {
            throw new IllegalArgumentException(
                    "Creating ADMIN users is not allowed from this endpoint");
        }

        if (roleName == RoleName.STUDENT) {
            throw new IllegalArgumentException(
                    "Use POST /api/coordinator/students/create to create student accounts");
        }

        // Duplicate email check (consistent with createStudent)
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new DuplicateStudentException("email",
                    "A user with email '" + req.getEmail() + "' already exists");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException(
                        roleName + " role is not seeded in the database."));

        User user = User.builder()
                .email(req.getEmail())
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build();

        user = userRepository.save(user);
        ensureRole(user, role);

        // COORDINATOR requires a non-blank department (coordinator_profiles.department NOT NULL)
        if (roleName == RoleName.COORDINATOR
                && (req.getDepartment() == null || req.getDepartment().isBlank())) {
            throw new IllegalArgumentException(
                    "Department is required for COORDINATOR accounts");
        }

        switch (roleName) {
            case COORDINATOR -> coordinatorProfileRepository.save(
                    CoordinatorProfile.builder()
                            .user(user)
                            .department(req.getDepartment().trim())   // guaranteed non-blank above
                            .build());
            case SUPERVISOR -> supervisorProfileRepository.save(
                    SupervisorProfile.builder()
                            .user(user)
                            .department(blankToNull(req.getDepartment()))
                            .build());
            case TEACHING_ASSISTANT -> teachingAssistantProfileRepository.save(
                    TeachingAssistantProfile.builder()
                            .user(user)
                            .department(blankToNull(req.getDepartment()))
                            .build());
            default -> throw new IllegalArgumentException("Unsupported role: " + roleName);
        }


        log.info("User created: userId={}, email={}, role={}",
                user.getId(), user.getEmail(), roleName);

        return CreateUserResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(roleName.name())
                .message(roleName.name() + " account created successfully")
                .build();
    }

    // ─── Private helpers ──────────────────────────────────────────────────────

    /**
     * Ensures {@code role} is linked to {@code user}, skipping a redundant INSERT
     * if the association is already present in-memory or in the database.
     * Used exclusively by {@link #createUser}.
     */
    private void ensureRole(User user, Role role) {
        boolean alreadyInMemory = user.getUserRoles().stream()
                .anyMatch(ur -> ur.getRole().getId().equals(role.getId()));
        if (alreadyInMemory) {
            return;
        }
        boolean existsInDb = user.getId() != null
                && userRoleRepository.existsByUserIdAndRoleId(user.getId(), role.getId());
        if (existsInDb) {
            return;
        }
        userRoleRepository.save(UserRole.builder().user(user).role(role).build());
    }

    private List<StudentImportErrorItem> checkEmailConflicts(List<StudentImportRow> rows) {
        List<StudentImportErrorItem> errors = new ArrayList<>();

        for (StudentImportRow row : rows) {
            Optional<User> existingUser = userRepository.findByEmail(row.getEmail());
            if (existingUser.isEmpty()) {
                continue;
            }

            User user = existingUser.get();
            Optional<StudentProfile> existingProfile = studentProfileRepository.findByUser(user);

            if (existingProfile.isEmpty()) {
                errors.add(new StudentImportErrorItem(
                        row.getRowNumber(),
                        "email",
                        "Email '" + row.getEmail() + "' belongs to an existing non-student user"
                ));
                continue;
            }

            String existingStudentNumber = existingProfile.get().getStudentNumber();
            if (!existingStudentNumber.equals(row.getStudentNumber())) {
                errors.add(new StudentImportErrorItem(
                        row.getRowNumber(),
                        "email",
                        "Email '" + row.getEmail() + "' is already assigned to student '" +
                                existingStudentNumber + "'"
                ));
            }
        }

        return errors;
    }

    private void createStudentAndProfile(StudentImportRow row, Role studentRole) {
        User user = User.builder()
                .email(row.getEmail())
                .firstName(row.getFirstName())
                .lastName(row.getLastName())
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build();

        user = userRepository.save(user);

        ensureStudentRole(user, studentRole);

        StudentProfile profile = StudentProfile.builder()
                .user(user)
                .studentNumber(row.getStudentNumber())
                .department(row.getDepartment())
                .classYear(Integer.parseInt(row.getClassYear().trim()))
                .programType(blankToNull(row.getProgramType()))
                .mandatoryInternshipEligibilityStatus(parseEligibilityStatus(
                        row.getMandatoryInternshipEligibilityStatus()
                ))
                .build();

        studentProfileRepository.save(profile);
    }

    private void updateStudentAndProfile(StudentProfile profile, StudentImportRow row, Role studentRole) {
        User user = profile.getUser();
        user.setFirstName(row.getFirstName());
        user.setLastName(row.getLastName());
        user.setEmail(row.getEmail());

        userRepository.save(user);

        ensureStudentRole(user, studentRole);

        profile.setDepartment(row.getDepartment());
        profile.setClassYear(Integer.parseInt(row.getClassYear().trim()));
        profile.setProgramType(blankToNull(row.getProgramType()));
        profile.setMandatoryInternshipEligibilityStatus(
                parseEligibilityStatus(row.getMandatoryInternshipEligibilityStatus())
        );

        studentProfileRepository.save(profile);
    }

    private void ensureStudentRole(User user, Role studentRole) {
        // Check the in-memory collection first (populated via EAGER fetch on update path).
        // This avoids a redundant DB round-trip and prevents a duplicate-key violation at
        // flush time when the role is already associated with the managed entity.
        boolean alreadyInMemory = user.getUserRoles().stream()
                .anyMatch(ur -> ur.getRole().getId().equals(studentRole.getId()));
        if (alreadyInMemory) {
            return;
        }

        // Safety-net DB check for new users whose id was just assigned by userRepository.save().
        boolean existsInDb = user.getId() != null
                && userRoleRepository.existsByUserIdAndRoleId(user.getId(), studentRole.getId());
        if (existsInDb) {
            return;
        }

        UserRole userRole = UserRole.builder()
                .user(user)
                .role(studentRole)
                .build();
        userRoleRepository.save(userRole);
    }

    private MandatoryInternshipEligibilityStatus parseEligibilityStatus(String rawValue) {
        return MandatoryInternshipEligibilityStatus.valueOf(rawValue.trim().toUpperCase());
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}