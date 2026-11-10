package com.example.demo.service;

import com.example.demo.dto.QueueRequestDto;
import com.example.demo.dto.ResponseDto;
import com.example.demo.dto.UserDto;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class QueueService {
    private final QueueRepository queueRepository;
    private final RoleQueueRepository roleQueueRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;
    private final AppPermissionRepository appPermissionRepository;
    private final RoleRepository roleRepository;
    private final RoleAppPermissionRepository roleAppPermissionRepository;

    public QueueService(QueueRepository queueRepository,
                        RoleQueueRepository roleQueueRepository,
                        UserRoleRepository userRoleRepository,
                        UserRepository userRepository,
                        AppPermissionRepository appPermissionRepository,
                        RoleRepository roleRepository, RoleAppPermissionRepository roleAppPermissionRepository) {
        this.queueRepository = queueRepository;
        this.roleQueueRepository = roleQueueRepository;
        this.userRoleRepository = userRoleRepository;
        this.userRepository = userRepository;
        this.appPermissionRepository = appPermissionRepository;
        this.roleRepository = roleRepository;
        this.roleAppPermissionRepository = roleAppPermissionRepository;
    }

    public List<Queue> getQueues() {
        return queueRepository.findAll();
    }

    public List<UserDto> getUsersByQueue(Long id) {
        Queue queue = queueRepository.findById(id).orElse(null);
        if(queue == null){
            return Collections.emptyList();
        }
        Queue allQueue = queueRepository.findByNameAndSub(queue.getName(), "All");
        List<Long> roleIds;
        if(allQueue != null){
            roleIds =  new java.util.ArrayList<>(roleQueueRepository.findByQueueIdIn(List.of(id, allQueue.getId())).stream().map(RoleQueue::getRoleId).toList());
        } else {
            roleIds = new java.util.ArrayList<>(roleQueueRepository.findByQueueId(id).stream().map(RoleQueue::getRoleId).toList());
        }
        Role adminRole = roleRepository.findByName("Admin");
        AppPermission ticketAdmin = appPermissionRepository.findByName("Ticket:Admin");
        List<Long> adminRoles = roleAppPermissionRepository.findByAppPermissionId(ticketAdmin.getId()).stream().map(RoleAppPermission::getRoleId).toList();
        roleIds.addAll(adminRoles);
        roleIds.add(adminRole.getId());
        List<Long> userIds = userRoleRepository.findByRoleIdIn(roleIds).stream().map(UserRole::getUserId).toList();
        if (userIds.isEmpty()) {
            return Collections.emptyList();
        }
        return userRepository.findAllById(userIds).stream().map(u -> new UserDto(u.getId(), u.getName(), u.getEmail(), u.getDisabled())).toList();
    }

    public ResponseDto createQueue(QueueRequestDto req) {
        Queue check = queueRepository.findByNameAndSub(req.getName(), req.getSub());
        if(check != null){
            return new ResponseDto(409, "A queue with the name " + req.getName() + " and subcategory " + req.getSub() + " already exists!");
        }
        queueRepository.save(new Queue(null, req.getName(), req.getSub(), req.getDescription(), req.getHidden() || req.getSub().equals("All")));
        return new ResponseDto(200, "Success!");
    }

    @Transactional
    public ResponseDto updateQueue(QueueRequestDto req){
        Queue queue = queueRepository.findById(req.getId()).orElse(null);
        if(queue == null){
            return new ResponseDto(404, "Queue not found!");
        }
        boolean isDefault = queue.getName().equals("Default") && queue.getSub().equals("Default");
        if(!queue.getName().equals(req.getName()) || !queue.getSub().equals(req.getSub())){
            if(isDefault){
                return new ResponseDto(403, "The default queue can't be renamed!");
            }
            Queue check = queueRepository.findByNameAndSub(req.getName(), req.getSub());
            if(check != null){
                return new ResponseDto(409, "A queue with the name " + req.getName() + " and subcategory " + req.getSub() + " already exists!");
            }
            queue.setName(req.getName());
            queue.setSub(req.getSub());
        }
        queue.setDescription(req.getDescription());
        queue.setHidden(req.getHidden() || isDefault || queue.getSub().equals("All"));
        roleQueueRepository.deleteByQueueId(queue.getId());
        if(req.getRoles() != null) {
            List<RoleQueue> roles = req.getRoles().stream().map(r -> new RoleQueue(null, r, queue.getId())).toList();
            roleQueueRepository.saveAll(roles);
        }
        return new ResponseDto(200, "Success!");
    }

}
