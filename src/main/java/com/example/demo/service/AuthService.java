package com.example.demo.service;

import com.example.demo.dto.ResponseDto;
import com.example.demo.dto.UserWithPermissionsDto;
import com.example.demo.entity.*;
import com.example.demo.entity.Queue;
import com.example.demo.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleAppPermissionRepository roleAppPermissionRepository;
    private final RoleQueueRepository roleQueueRepository;
    private final RoleRepository roleRepository;
    private final QueueRepository queueRepository;
    private final AppPermissionRepository appPermissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthService(UserRepository userRepository,
                       UserRoleRepository userRoleRepository,
                       RoleAppPermissionRepository roleAppPermissionRepository,
                       RoleQueueRepository roleQueueRepository,
                       RoleRepository roleRepository,
                       QueueRepository queueRepository,
                       AppPermissionRepository appPermissionRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService){
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.roleAppPermissionRepository = roleAppPermissionRepository;
        this.roleQueueRepository = roleQueueRepository;
        this.roleRepository = roleRepository;
        this.queueRepository = queueRepository;
        this.appPermissionRepository = appPermissionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String login(String email, String password){
        User user = userRepository.findByEmail(email.toLowerCase());
        if(user == null){
            return "";
        }
        if(user.getDisabled()){
            return "";
        }
        boolean isMatch = passwordEncoder.matches(password, user.getPassword());
        if(!isMatch){
            return "";
        }
        return jwtService.generateToken(user.getId());
    }

    public ResponseDto register(String name, String email, String password, String verification){
        if(email.isEmpty()) return new ResponseDto(400, "Email cannot be empty.");
        if(!password.equals(verification)){
            return new ResponseDto(400, "Passwords don't match!");
        }
        User user = userRepository.findByEmail(email.toLowerCase());
        if(user != null){
            return new ResponseDto(200, "Success");
        }
        int size = userRepository.findAll().size();
        user = new User(null,name,email.toLowerCase(),passwordEncoder.encode(password), false);
        user = userRepository.save(user);
        // bootstrap admin
        if(size == 0){
            Role admin = roleRepository.findByName("Admin");
            userRoleRepository.save(new UserRole(null,user.getId(), admin.getId()));
        }
        return new ResponseDto(200, "Success");
    }

    public UserWithPermissionsDto auth(String token) throws Exception{
        Long userID = jwtService.validateToken(token);
        if(userID == null){
            throw new Exception("Bad token.");
        }
        Optional<User> optUser = userRepository.findById(userID);
        if(optUser.isEmpty()){
            throw new Exception("Invalid user.");
        }
        User user = optUser.get();
        if(user.getDisabled()){
            throw new Exception("User is disabled.");
        }
        List<UserRole> userRoles = userRoleRepository.findByUserId(user.getId());

        Role adminRole = roleRepository.findByName("Admin");
        AppPermission ticketsAll = appPermissionRepository.findByName("Ticket:Admin");

        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).toList();
        List<RoleAppPermission> rolePermissions = roleAppPermissionRepository.findByRoleIdIn(roleIds);
        List<Long> userPermissions = rolePermissions.stream().map(RoleAppPermission::getAppPermissionId).toList();

        if(adminRole != null && userRoles.stream().anyMatch(r -> adminRole.getId().equals(r.getRoleId()))) {
            List<Long> allRoles = roleRepository.findAll().stream().map(Role::getId).toList();
            List<Long> allPermissions = appPermissionRepository.findAll().stream().map(AppPermission::getId).toList();
            List<Long> allQueues = queueRepository.findAll().stream().map(Queue::getId).toList();
            return new UserWithPermissionsDto(user, allRoles, allPermissions, allQueues);
        }

        List<Long> userQueues;

        if(ticketsAll != null && userPermissions.stream().anyMatch(p -> ticketsAll.getId().equals(p))) {
            userQueues = queueRepository.findAll().stream().map(Queue::getId).toList();
        } else {
            List<RoleQueue> roleQueues = roleQueueRepository.findByRoleIdIn(roleIds);

            Set<Long> userQueueSet = new HashSet<>();
            for (RoleQueue rq : roleQueues) {
                userQueueSet.add(rq.getQueueId());
            }

            if (!userQueueSet.isEmpty()) {
                List<Queue> mappedQueues = queueRepository.findAllById(userQueueSet);
                List<String> allCategoryNamesToExpand = mappedQueues.stream()
                        .filter(q -> "All".equals(q.getSub()))
                        .map(Queue::getName)
                        .toList();

                if (!allCategoryNamesToExpand.isEmpty()) {
                    List<Queue> expandedQueues = queueRepository.findByNameIn(allCategoryNamesToExpand);
                    for (Queue eq : expandedQueues) {
                        userQueueSet.add(eq.getId());
                    }
                }
            }
            userQueues = new ArrayList<>(userQueueSet);
        }

        return new UserWithPermissionsDto(user, roleIds, userPermissions, userQueues);
    }

    public boolean hasPermission(UserWithPermissionsDto user, String permission){
        if(user == null || user.getPermissions() == null || user.getPermissions().isEmpty() || permission == null || permission.isBlank()){
            return false;
        }
        AppPermission appPermission = appPermissionRepository.findByName(permission);
        if(appPermission == null){
            return false;
        }
        return user.getPermissions().stream().anyMatch(p -> p.equals(appPermission.getId()));
    }

    public boolean hasPermissionIn(UserWithPermissionsDto user, List<String> permissions){
        if(user == null || user.getPermissions() == null || user.getPermissions().isEmpty() || permissions == null || permissions.isEmpty()){
            return false;
        }
        Set<Long> appPermissions = appPermissionRepository.findByNameIn(permissions)
                .stream()
                .map(AppPermission::getId)
                .collect(Collectors.toSet());
        if(appPermissions.isEmpty()){
            return false;
        }
        return user.getPermissions().stream().anyMatch(appPermissions::contains);
    }
}
