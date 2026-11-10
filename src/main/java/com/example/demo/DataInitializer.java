package com.example.demo;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {
    private final RoleRepository roleRepository;
    private final AppPermissionRepository appPermissionRepository;
    private final QueueRepository queueRepository;
    private final RoleQueueRepository roleQueueRepository;
    private final RoleAppPermissionRepository roleAppPermissionRepository;

    public DataInitializer(RoleRepository roleRepository, AppPermissionRepository appPermissionRepository, QueueRepository queueRepository, RoleQueueRepository roleQueueRepository, RoleAppPermissionRepository roleAppPermissionRepository){
        this.roleRepository = roleRepository;
        this.appPermissionRepository = appPermissionRepository;
        this.queueRepository = queueRepository;
        this.roleQueueRepository = roleQueueRepository;
        this.roleAppPermissionRepository = roleAppPermissionRepository;
    }

    private Queue createQueue(String name, String sub, String description, Boolean hidden){
        Queue result = queueRepository.findByNameAndSub(name, sub);
        if(result == null){
            result = queueRepository.save(new Queue(null, name, sub, description, hidden));
        }
        return result;
    }

    private AppPermission createPermission(String name, String description){
        AppPermission result = appPermissionRepository.findByName(name);
        if(result == null){
            result = appPermissionRepository.save(new AppPermission(null, name, description));
        }
        return result;
    }

    private Role createRole(String name, String description){
        Role result = roleRepository.findByName(name);
        if(result == null){
            result = roleRepository.save(new Role(null, name, description));
        }
        return result;
    }

    private void linkRoleQueues(Role role, List<Queue> queues){
        for(Queue queue : queues) {
            RoleQueue result = roleQueueRepository.findByRoleIdAndQueueId(role.getId(), queue.getId());
            if (result == null) {
                roleQueueRepository.save(new RoleQueue(null, role.getId(), queue.getId()));
            }
        }
    }

    private void linkRolePermissions(Role role, List<AppPermission> permissions){
        for(AppPermission permission : permissions) {
            RoleAppPermission result = roleAppPermissionRepository.findByRoleIdAndAppPermissionId(role.getId(), permission.getId());
            if (result == null) {
                roleAppPermissionRepository.save(new RoleAppPermission(null, role.getId(), permission.getId()));
            }
        }
    }

    @Bean
    CommandLineRunner initDatabase(RoleRepository roleRepository, AppPermissionRepository appPermissionRepository, QueueRepository queueRepository, RoleQueueRepository roleQueueRepository, RoleAppPermissionRepository roleAppPermissionRepository) {
        return args -> {
            // Core
            AppPermission ticketAdmin = createPermission("Ticket:Admin", "Manage all tickets in all queues.");
            AppPermission userAdmin = createPermission("User:Admin", "Manage users and assign them to roles.");
            AppPermission queueAdmin = createPermission("Queue:Admin", "Manage queues and assign them to roles.");
            AppPermission roleAdmin = createPermission("Role:Admin", "Manage roles and assign permissions and queues to them.");
            AppPermission reportView = createPermission("Report:View", "Can view helpdesk reporting.");
            Queue defaultQueue = createQueue("Default", "Default", "Frontline triage queue.", true);
            Role adminRole = createRole("Admin", "Super user with all permissions.");

            if(roleRepository.findAll().size() > 1){
                return;
            }

            // Optional
            Queue itHelpdeskQueue = createQueue("IT", "Helpdesk", "General IT helpdesk tickets such as password resets and general troubleshooting.", false);
            Queue itHardwareQueue = createQueue("IT", "Hardware", "Physical hardware and peripherals.", false);
            Queue itSoftwareQueue = createQueue("IT", "Software", "Software installations, troubleshooting, and licensing.", false);
            Queue itOnboardingQueue = createQueue("IT", "Onboarding", "User provisioning and employee lifecycle.", false);
            Queue itAllQueue = createQueue("IT", "All", "All IT queues.", true);
            Queue networkOutageQueue = createQueue("Network", "Outage", "Network outages", false);
            Queue networkHardwareQueue = createQueue("Network", "Hardware", "Physical switches, routers, hotspots, cables.", false);
            Queue networkVpnQueue = createQueue("Network", "VPN", "VPN access and troubleshooting.", false);
            Queue networkConfigurationQueue = createQueue("Network", "Configuration", "Configuration of network infrastructure.", false);
            Queue networkAllQueue = createQueue("Network", "All", "All network queues.", true);
            Queue facilitiesAccessQueue = createQueue("Facilities", "Access", "Keying, badging, and access.", false);
            Queue facilitiesMaintenanceQueue = createQueue("Facilities", "Maintenance", "Facility maintenance such as fixtures, power, heating, and cooling.", false);
            Queue facilitiesAllQueue = createQueue("Facilities", "All", "All facilities queue", true);

            Role triageRole = createRole("Triage", "Frontline technician that triages and categorizes tickets.");
            Role reportRole = createRole("Report", "Can view helpdesk reporting.");
            Role helpdeskTechnicianRole = createRole("Helpdesk Technician", "Handles all IT tickets and can triage tickets.");
            Role networkTechnicianRole = createRole("Network Technician", "Handles basic networking tickets.");
            Role networkEngineerRole = createRole("Network Engineer", "Handles all networking tickets.");
            Role buildingManagerRole = createRole("Building Manager", "Handles all facilities tickets.");
            Role itManagerRole = createRole("IT Manager", "Manages all tickets and queues.");
            Role cisoRole = createRole("CISO", "Manages users and roles.");
            Role hrRole = createRole("HR", "Manages users and onboarding.");

            linkRoleQueues(triageRole, List.of(defaultQueue));
            linkRolePermissions(reportRole, List.of(reportView));
            linkRoleQueues(helpdeskTechnicianRole, List.of(defaultQueue, itAllQueue));
            linkRoleQueues(networkTechnicianRole, List.of(networkHardwareQueue, networkOutageQueue, networkVpnQueue));
            linkRoleQueues(networkEngineerRole, List.of(networkAllQueue));
            linkRoleQueues(buildingManagerRole, List.of(facilitiesAllQueue));
            linkRolePermissions(itManagerRole, List.of(ticketAdmin, queueAdmin));
            linkRolePermissions(cisoRole, List.of(userAdmin, roleAdmin));
            linkRolePermissions(hrRole, List.of(userAdmin));
            linkRoleQueues(hrRole, List.of(itOnboardingQueue));
        };
    }
}
