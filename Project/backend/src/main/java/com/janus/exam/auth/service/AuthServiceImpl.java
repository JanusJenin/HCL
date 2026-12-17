package com.janus.exam.auth.service;

import com.janus.exam.auth.dto.AuthResponse;
import com.janus.exam.auth.dto.ChangePasswordRequest;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.auth.dto.RegisterStudentRequest;
import com.janus.exam.auth.dto.UserSummaryResponse;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ForbiddenOperationException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.security.JwtService;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Batch;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.entity.Student;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.BatchRepository;
import com.janus.exam.user.repository.RoleRepository;
import com.janus.exam.user.repository.StudentRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements authentication workflows with BCrypt hashing, stateless JWT issuance, and token-version logout.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BatchRepository batchRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(
            AppUserRepository userRepository,
            RoleRepository roleRepository,
            BatchRepository batchRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.batchRepository = batchRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse registerStudent(RegisterStudentRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedRollNumber = request.rollNumber().trim();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        if (studentRepository.existsByRollNumberIgnoreCase(normalizedRollNumber)) {
            throw new DuplicateResourceException("A student with this roll number already exists");
        }

        Batch batch = batchRepository.findByCodeIgnoreCase(request.batchCode().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + request.batchCode()));
        if (!batch.isActive()) {
            throw new BadRequestException("Cannot register into an inactive batch");
        }

        Role studentRole = roleRepository.findByName(RoleName.STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("STUDENT role is not configured"));

        AppUser user = new AppUser();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone() != null ? request.phone().trim() : null);
        user.setRole(studentRole);
        user.setEnabled(true);
        AppUser savedUser = userRepository.save(user);

        Student student = new Student();
        student.setUser(savedUser);
        student.setRollNumber(normalizedRollNumber);
        student.setBatch(batch);
        student.setSemester(request.semester());
        studentRepository.save(student);

        UserPrincipal principal = new UserPrincipal(savedUser);
        return buildAuthResponse(principal, savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        AppUser user = userRepository.findByIdWithRole(principal.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (request.expectedRole() != null && user.getRole().getName() != request.expectedRole()) {
            throw new ForbiddenOperationException(
                    "Access denied: This login portal is restricted to " + request.expectedRole().name() + " accounts.");
        }
        return buildAuthResponse(principal, user);
    }

    @Override
    @Transactional
    public void logout(Long currentUserId) {
        AppUser user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.incrementTokenVersion();
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void changePassword(Long currentUserId, ChangePasswordRequest request) {
        AppUser user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (request.confirmNewPassword() != null && !request.confirmNewPassword().equals(request.newPassword())) {
            throw new BadRequestException("New password and confirmation do not match");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must differ from current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.incrementTokenVersion();
        userRepository.save(user);
    }

    private AuthResponse buildAuthResponse(UserPrincipal principal, AppUser user) {
        String token = jwtService.generateToken(principal);
        UserSummaryResponse summary = new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().getName(),
                user.isEnabled()
        );
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), summary);
    }
}
