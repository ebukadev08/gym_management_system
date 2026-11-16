package com.example.gymsaas.staff.service.serviceImpl;

import com.example.gymsaas.common.exception.ApiException;
import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.identity.entity.Role;
import com.example.gymsaas.identity.entity.User;
import com.example.gymsaas.identity.repository.RoleRepository;
import com.example.gymsaas.identity.repository.UserRepository;
import com.example.gymsaas.staff.dto.req.AssignRoleRequest;
import com.example.gymsaas.staff.dto.req.OnboardStaffRequest;
import com.example.gymsaas.staff.dto.res.StaffResponse;
import com.example.gymsaas.staff.entity.StaffProfile;
import com.example.gymsaas.staff.entity.Trainer;
import com.example.gymsaas.staff.repository.StaffProfileRepository;
import com.example.gymsaas.staff.repository.TrainerRepository;
import com.example.gymsaas.staff.service.StaffService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class StaffServiceImpl implements StaffService {

    // Roles that can be given to staff. SUPER_ADMIN and MEMBER never go through here.
    private static final Set<String> STAFF_ROLES = Set.of("ADMIN", "MANAGER", "TRAINER");
    // Roles a Manager is allowed to give. Only an Admin can create another Admin.
    private static final Set<String> MANAGER_CAN_GIVE = Set.of("MANAGER", "TRAINER");

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final TrainerRepository trainerRepository;

    public StaffServiceImpl(UserRepository userRepository,
                        RoleRepository roleRepository,
                        StaffProfileRepository staffProfileRepository,
                        TrainerRepository trainerRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.trainerRepository = trainerRepository;
    }

    @Transactional
    public StaffResponse onboard(OnboardStaffRequest request, CurrentUser caller, boolean callerIsAdmin) {
        String roleName = checkRole(request.role(), callerIsAdmin);

        if (userRepository.findByExternalIdentityId(request.externalIdentityId()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "This Thunder ID is already linked to a user");
        }
        if (userRepository.existsByTenantIdAndEmailIgnoreCase(caller.tenantId(), request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "A user with this email already exists in your gym");
        }
        Role role = findRole(roleName);

        // The new user belongs to the same gym as the person onboarding them
        User user = new User();
        user.setTenantId(caller.tenantId());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setExternalIdentityId(request.externalIdentityId());
        user.getRoles().add(role);
        user = userRepository.save(user);

        // tenant_id on these two is filled in automatically by Hibernate
        StaffProfile profile = new StaffProfile();
        profile.setUser(user);
        profile.setJobTitle(request.jobTitle());
        profile.setHiredAt(LocalDate.now());
        staffProfileRepository.save(profile);

        if (roleName.equals("TRAINER")) {
            createTrainerIfMissing(user);
        }

        return toResponse(user, profile.getJobTitle());
    }

    @Transactional
    public StaffResponse assignRole(UUID userId, AssignRoleRequest request, CurrentUser caller, boolean callerIsAdmin) {
        String roleName = checkRole(request.role(), callerIsAdmin);

        // User is not filtered by gym automatically, so we check the gym ourselves
        User target = userRepository.findById(userId)
                .filter(u -> caller.tenantId().equals(u.getTenantId()))
                .filter(u -> u.getRoles().stream().noneMatch(r -> r.getName().equals("MEMBER")))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Staff member not found"));

        if (target.getId().equals(caller.userId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot change your own role");
        }
        boolean targetIsAdmin = target.getRoles().stream().anyMatch(r -> r.getName().equals("ADMIN"));
        if (targetIsAdmin && !callerIsAdmin) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only an Admin can change an Admin's role");
        }

        // One role per staff member: replace the old one
        target.getRoles().clear();
        target.getRoles().add(findRole(roleName));

        if (roleName.equals("TRAINER")) {
            createTrainerIfMissing(target);
        }

        String jobTitle = staffProfileRepository.findByUserId(target.getId())
                .map(StaffProfile::getJobTitle).orElse(null);
        return toResponse(target, jobTitle);
    }

    // Only returns the staff of the caller's own gym. Hibernate adds the gym filter by itself.
    @Transactional(readOnly = true)
    public List<StaffResponse> listStaff() {
        return staffProfileRepository.findAll().stream()
                .map(profile -> toResponse(profile.getUser(), profile.getJobTitle()))
                .toList();
    }

    // ----- helpers -----

    private String checkRole(String requestedRole, boolean callerIsAdmin) {
        String roleName = requestedRole.trim().toUpperCase();
        if (!STAFF_ROLES.contains(roleName)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Role must be ADMIN, MANAGER or TRAINER");
        }
        if (!callerIsAdmin && !MANAGER_CAN_GIVE.contains(roleName)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only an Admin can assign the ADMIN role");
        }
        return roleName;
    }

    private Role findRole(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException(roleName + " role is missing. Check the seed migration."));
    }

    private void createTrainerIfMissing(User user) {
        if (trainerRepository.findByUserId(user.getId()).isEmpty()) {
            Trainer trainer = new Trainer();
            trainer.setUser(user);
            trainerRepository.save(trainer);
        }
    }

    private StaffResponse toResponse(User user, String jobTitle) {
        String role = user.getRoles().stream().map(Role::getName).findFirst().orElse(null);
        return new StaffResponse(user.getId(), user.getEmail(), user.getFirstName(),
                user.getLastName(), role, jobTitle);
    }
}