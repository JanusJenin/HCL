package com.janus.exam.user.service;

import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Faculty;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.FacultyRepository;
import org.springframework.stereotype.Component;

/**
 * Resolves the Faculty profile for an authenticated FACULTY or ADMIN user.
 * Creates an administrative Faculty profile on demand for ADMIN users so ownership FKs stay consistent.
 */
@Component
public class FacultyCreatorResolver {

    private final FacultyRepository facultyRepository;
    private final AppUserRepository userRepository;

    public FacultyCreatorResolver(FacultyRepository facultyRepository, AppUserRepository userRepository) {
        this.facultyRepository = facultyRepository;
        this.userRepository = userRepository;
    }

    public Faculty resolveCreator(Long currentUserId) {
        return facultyRepository.findByUserId(currentUserId).orElseGet(() -> {
            AppUser user = userRepository.findByIdWithRole(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            if (user.getRole().getName() != RoleName.ADMIN) {
                throw new ResourceNotFoundException("Faculty profile not found for user: " + currentUserId);
            }
            Faculty adminFaculty = new Faculty();
            adminFaculty.setUser(user);
            adminFaculty.setEmployeeCode("ADM-" + user.getId());
            adminFaculty.setDepartment("Administration");
            adminFaculty.setDesignation("Administrator");
            return facultyRepository.save(adminFaculty);
        });
    }
}
