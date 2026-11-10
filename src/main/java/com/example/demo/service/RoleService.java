package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class RoleService {
    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RoleAppPermissionRepository roleAppPermissionRepository;
    private final AppPermissionRepository appPermissionRepository;
    private final RoleQueueRepository roleQueueRepository;
    private final QueueRepository queueRepository;

    public RoleService(UserRoleRepository userRoleRepository,
                       UserRepository userRepository,
                       RoleRepository roleRepository,
                       RoleAppPermissionRepository roleAppPermissionRepository,
                       AppPermissionRepository appPermissionRepository,
                       RoleQueueRepository roleQueueRepository,
                       QueueRepository queueRepository){
        this.userRoleRepository = userRoleRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.roleAppPermissionRepository = roleAppPermissionRepository;
        this.appPermissionRepository = appPermissionRepository;
        this.roleQueueRepository = roleQueueRepository;
        this.queueRepository = queueRepository;
    }

    @Transactional
    public ResponseDto setRoles(UserRoleRequestDto request){
        User user = userRepository.findById(request.getUserId()).orElse(null);
        if(user == null){
            return new ResponseDto(404, "The specified user couldn't be found!");
        }
        List<Role> roles = roleRepository.findByIdIn(request.getRoles());
        userRoleRepository.deleteByUserId(user.getId());
        List<UserRole> userRoles = roles.stream().map(r -> new UserRole(null, user.getId(), r.getId())).toList();
        userRoleRepository.saveAll(userRoles);
        return new ResponseDto(200, "Success!");
    }

    public RoleListResponseDto getRoles(){
        return new RoleListResponseDto(200, "Success!", roleRepository.findAll());
    }

    public RoleListResponseDto getRolesByUser(Long id) {
        List<Long> userRoles = userRoleRepository.findByUserId(id).stream().map(UserRole::getRoleId).toList();
        List<Role> result = roleRepository.findByIdIn(userRoles);
        return new RoleListResponseDto(200, "Success!", result);
    }

    public RolePermissionsQueuesResponseDto getRolePermissionsQueues(Long id){
        Role role = roleRepository.findById(id).orElse(null);
        if(role == null)
        {
            return new RolePermissionsQueuesResponseDto();
        }
        List<Long> appPermissionIds = roleAppPermissionRepository.findByRoleId(role.getId()).stream().map(RoleAppPermission::getAppPermissionId).toList();
        List<AppPermission> appPermissions = appPermissionRepository.findByIdIn(appPermissionIds);
        List<Long> queueIds = roleQueueRepository.findByRoleId(role.getId()).stream().map(RoleQueue::getQueueId).toList();
        List<Queue> queues = queueRepository.findAllById(queueIds);
        return new RolePermissionsQueuesResponseDto(role, appPermissions, queues);
    }

    public ResponseDto createRole(RolePermissionsQueuesRequestDto req){
        Role role = new Role(null, req.getName(), req.getDescription());
        Role check = roleRepository.findByName(role.getName());
        if(check != null){
            return new ResponseDto(409, "A role with the name " + role.getName() + " already exists!");
        }
        roleRepository.save(role);
        return new ResponseDto(200, "Success!");
    }

    @Transactional
    public ResponseDto updateRole(RolePermissionsQueuesRequestDto req){
        Role role = roleRepository.findById(req.getId()).orElse(null);
        if(role == null){
            return new ResponseDto(404, "Role not found!");
        }
        if(Objects.equals(role.getName(), "Admin")){
            return new ResponseDto(403, "The 'Admin' role can't be edited!");
        }
        if(!role.getName().equals(req.getName())){
            Role check = roleRepository.findByName(req.getName());
            if(check != null) {
                return new ResponseDto(409, "A role with the name " + req.getName() + " already exists!");
            }
            role.setName(req.getName());
        }
        role.setDescription(req.getDescription());
        roleAppPermissionRepository.deleteByRoleId(role.getId());
        roleQueueRepository.deleteByRoleId(role.getId());
        if(req.getPermissions() != null) {
            List<RoleAppPermission> permissions = req.getPermissions().stream().map(p -> new RoleAppPermission(null, role.getId(), p)).toList();
            roleAppPermissionRepository.saveAll(permissions);
        }
        if(req.getQueues() != null){
            List<RoleQueue> queues = req.getQueues().stream().map(q -> new RoleQueue(null, role.getId(), q)).toList();
            roleQueueRepository.saveAll(queues);
        }
        roleRepository.save(role);
        return new ResponseDto(200, "Success!");
    }

    @Transactional
    public ResponseDto deleteRole(Long id){
        Role role = roleRepository.findById(id).orElse(null);
        if(role == null){
            return new ResponseDto(404, "Role not found!");
        }
        if(role.getName().equals("Admin")){
            return new ResponseDto(403, "The 'Admin' role can't be deleted!");
        }
        roleAppPermissionRepository.deleteByRoleId(id);
        roleQueueRepository.deleteByRoleId(id);
        roleRepository.delete(role);
        return new ResponseDto(200, "Success!");
    }

    public RoleListResponseDto getRolesByQueue(Long id){
        Queue queue = queueRepository.findById(id).orElse(null);
        if(queue == null){
            return new RoleListResponseDto(404, "Queue not found!", null);
        }
        List<Long> roleIds = roleQueueRepository.findByQueueId(queue.getId()).stream().map(RoleQueue::getRoleId).toList();
        List<Role> roles = roleRepository.findByIdIn(roleIds);
        return new RoleListResponseDto(200, "Success!", roles);
    }

}
