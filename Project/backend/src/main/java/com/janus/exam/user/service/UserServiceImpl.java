package com.janus.exam.user.service;

import com.janus.exam.auth.entity.VerificationPurpose;
import com.janus.exam.auth.service.EmailVerificationService;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.user.dto.AdminResetPasswordRequest;
import com.janus.exam.user.dto.AdminUpdateUserRequest;
import com.janus.exam.user.dto.CreateAdminRequest;
import com.janus.exam.user.dto.CreateFacultyRequest;
import com.janus.exam.user.dto.CreateStudentRequest;
import com.janus.exam.user.dto.FacultyProfileDto;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.dto.StudentProfileDto;
import com.janus.exam.user.dto.UpdateProfileRequest;
import com.janus.exam.user.dto.UserProfileResponse;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Batch;
import com.janus.exam.user.entity.Faculty;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.entity.Student;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.BatchRepository;
import com.janus.exam.user.repository.FacultyRepository;
import com.janus.exam.user.repository.RoleRepository;
import com.janus.exam.user.repository.StudentRepository;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements self-service profile management and admin user lifecycle operations.
 */
@Service
public class UserServiceImpl implements UserService {

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BatchRepository batchRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;

    public UserServiceImpl(
            AppUserRepository userRepository,
            RoleRepository roleRepository,
            BatchRepository batchRepository,
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            PasswordEncoder passwordEncoder,
            EmailVerificationService emailVerificationService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.batchRepository = batchRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile(Long currentUserId) {
        return getUserById(currentUserId);
    }

    @Override
    @Transactional
    public UserProfileResponse updateMyProfile(Long currentUserId, UpdateProfileRequest request) {
        AppUser user = userRepository.findByIdWithRole(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setFullName(request.fullName().trim());
        user.setPhone(trimOrNull(request.phone()));
        userRepository.save(user);

        return buildProfileResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserProfileResponse> searchUsers(
            RoleName role,
            Boolean enabled,
            String search,
            Pageable pageable
    ) {
        validatePageSize(pageable);
        String cleanSearch = (search == null || search.isBlank()) ? null : search.trim();
        Page<UserProfileResponse> page = userRepository.searchUsers(role, enabled, cleanSearch, pageable)
                .map(this::buildProfileResponse);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getUserById(Long userId) {
        AppUser user = userRepository.findByIdWithRole(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return buildProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse createAdmin(CreateAdminRequest request) {
        AppUser savedUser = createBaseUser(
                request.email(),
                request.password(),
                request.fullName(),
                request.phone(),
                RoleName.ADMIN,
                true
        );
        return buildProfileResponse(savedUser);
    }

    @Override
    @Transactional
    public UserProfileResponse createFaculty(CreateFacultyRequest request) {
        String normalizedCode = request.employeeCode().trim();
        if (facultyRepository.existsByEmployeeCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Faculty already exists with employee code: " + normalizedCode);
        }

        AppUser savedUser = createBaseUser(
                request.email(),
                request.password(),
                request.fullName(),
                request.phone(),
                RoleName.FACULTY,
                false
        );

        Faculty faculty = new Faculty();
        faculty.setUser(savedUser);
        faculty.setEmployeeCode(normalizedCode);
        faculty.setDepartment(request.department().trim());
        faculty.setDesignation(trimOrNull(request.designation()));
        Faculty savedFaculty = facultyRepository.save(faculty);

        emailVerificationService.issueAndSendOtp(savedUser, VerificationPurpose.FACULTY_VERIFICATION, false);

        return new UserProfileResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getPhone(),
                savedUser.getRole().getName(),
                savedUser.isEnabled(),
                savedUser.isEmailVerified(),
                savedUser.getEmailVerifiedAt(),
                savedUser.getCreatedAt(),
                null,
                toFacultyDto(savedFaculty)
        );
    }

    @Override
    @Transactional
    public UserProfileResponse createStudent(CreateStudentRequest request) {
        String normalizedRoll = request.rollNumber().trim();
        if (studentRepository.existsByRollNumberIgnoreCase(normalizedRoll)) {
            throw new DuplicateResourceException("Student already exists with roll number: " + normalizedRoll);
        }

        Batch batch = batchRepository.findById(request.batchId())
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + request.batchId()));
        if (!batch.isActive()) {
            throw new BadRequestException("Cannot assign student to an inactive batch");
        }

        AppUser savedUser = createBaseUser(
                request.email(),
                request.password(),
                request.fullName(),
                request.phone(),
                RoleName.STUDENT,
                true
        );

        Student student = new Student();
        student.setUser(savedUser);
        student.setRollNumber(normalizedRoll);
        student.setBatch(batch);
        student.setSemester(request.semester());
        Student savedStudent = studentRepository.save(student);

        return new UserProfileResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getPhone(),
                savedUser.getRole().getName(),
                savedUser.isEnabled(),
                savedUser.isEmailVerified(),
                savedUser.getEmailVerifiedAt(),
                savedUser.getCreatedAt(),
                toStudentDto(savedStudent),
                null
        );
    }

    @Override
    @Transactional
    public UserProfileResponse updateUserByAdmin(Long userId, AdminUpdateUserRequest request) {
        AppUser user = userRepository.findByIdWithRole(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.setFullName(request.fullName().trim());
        user.setPhone(trimOrNull(request.phone()));
        userRepository.save(user);

        RoleName roleName = user.getRole().getName();
        if (roleName == RoleName.STUDENT) {
            Student student = studentRepository.findByUserIdWithDetails(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile missing for user: " + userId));
            if (request.batchId() != null) {
                Batch batch = batchRepository.findById(request.batchId())
                        .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + request.batchId()));
                student.setBatch(batch);
            }
            if (request.semester() != null) {
                student.setSemester(request.semester());
            }
            studentRepository.save(student);
        } else if (roleName == RoleName.FACULTY) {
            Faculty faculty = facultyRepository.findByUserIdWithDetails(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Faculty profile missing for user: " + userId));
            if (request.department() != null && !request.department().isBlank()) {
                faculty.setDepartment(request.department().trim());
            }
            if (request.designation() != null) {
                faculty.setDesignation(trimOrNull(request.designation()));
            }
            facultyRepository.save(faculty);
        }

        return buildProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateUserStatus(Long targetUserId, Long currentAdminId, boolean enabled) {
        if (targetUserId.equals(currentAdminId) && !enabled) {
            throw new BadRequestException("Administrators cannot disable their own account");
        }

        AppUser user = userRepository.findByIdWithRole(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + targetUserId));

        user.setEnabled(enabled);
        if (!enabled) {
            user.incrementTokenVersion();
        }
        userRepository.save(user);

        return buildProfileResponse(user);
    }

    @Override
    @Transactional
    public void resetUserPasswordByAdmin(Long targetUserId, AdminResetPasswordRequest request) {
        if (request.confirmNewPassword() != null && !request.confirmNewPassword().isBlank()
                && !request.newPassword().equals(request.confirmNewPassword())) {
            throw new BadRequestException("New password and confirmation do not match");
        }

        AppUser user = userRepository.findByIdWithRole(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + targetUserId));

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.incrementTokenVersion();
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserProfileResponse> listStudents(Long batchId, Pageable pageable) {
        validatePageSize(pageable);
        Page<UserProfileResponse> page = studentRepository.findAllWithDetails(batchId, pageable)
                .map(student -> {
                    AppUser user = student.getUser();
                    return new UserProfileResponse(
                            user.getId(),
                            user.getEmail(),
                            user.getFullName(),
                            user.getPhone(),
                            user.getRole().getName(),
                            user.isEnabled(),
                            user.isEmailVerified(),
                            user.getEmailVerifiedAt(),
                            user.getCreatedAt(),
                            toStudentDto(student),
                            null
                    );
                });
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserProfileResponse> listFaculty(Pageable pageable) {
        validatePageSize(pageable);
        Page<UserProfileResponse> page = facultyRepository.findAllWithDetails(pageable)
                .map(faculty -> {
                    AppUser user = faculty.getUser();
                    return new UserProfileResponse(
                            user.getId(),
                            user.getEmail(),
                            user.getFullName(),
                            user.getPhone(),
                            user.getRole().getName(),
                            user.isEnabled(),
                            user.isEmailVerified(),
                            user.getEmailVerifiedAt(),
                            user.getCreatedAt(),
                            null,
                            toFacultyDto(faculty)
                    );
                });
        return PagedResponse.from(page);
    }

    private AppUser createBaseUser(
            String email,
            String rawPassword,
            String fullName,
            String phone,
            RoleName roleName,
            boolean emailVerified
    ) {
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        AppUser user = new AppUser();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName.trim());
        user.setPhone(trimOrNull(phone));
        user.setRole(role);
        user.setEnabled(true);
        user.setEmailVerified(emailVerified);
        if (emailVerified) {
            user.setEmailVerifiedAt(Instant.now());
        }
        return userRepository.save(user);
    }

    private UserProfileResponse buildProfileResponse(AppUser user) {
        RoleName roleName = user.getRole().getName();
        StudentProfileDto studentDto = roleName == RoleName.STUDENT
                ? studentRepository.findByUserIdWithDetails(user.getId()).map(this::toStudentDto).orElse(null)
                : null;
        FacultyProfileDto facultyDto = roleName == RoleName.FACULTY
                ? facultyRepository.findByUserIdWithDetails(user.getId()).map(this::toFacultyDto).orElse(null)
                : null;

        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                roleName,
                user.isEnabled(),
                user.isEmailVerified(),
                user.getEmailVerifiedAt(),
                user.getCreatedAt(),
                studentDto,
                facultyDto
        );
    }

    private StudentProfileDto toStudentDto(Student student) {
        Batch batch = student.getBatch();
        return new StudentProfileDto(
                student.getId(),
                student.getRollNumber(),
                batch.getId(),
                batch.getCode(),
                batch.getName(),
                student.getSemester()
        );
    }

    private FacultyProfileDto toFacultyDto(Faculty faculty) {
        return new FacultyProfileDto(
                faculty.getId(),
                faculty.getEmployeeCode(),
                faculty.getDepartment(),
                faculty.getDesignation()
        );
    }

    private void validatePageSize(Pageable pageable) {
        if (pageable.getPageSize() > 100) {
            throw new BadRequestException("Page size must not exceed 100");
        }
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
