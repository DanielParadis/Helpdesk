package com.example.demo;

import com.example.demo.dto.*;
import com.example.demo.entity.Queue;
import com.example.demo.entity.Role;
import com.example.demo.entity.Ticket;
import com.example.demo.entity.User;
import com.example.demo.repository.QueueRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.UserRoleRepository;
import com.example.demo.service.AuthService;
import com.example.demo.service.TicketService;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import jakarta.servlet.http.Cookie;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DemoApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QueueRepository queueRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    private Cookie getAdminSession() throws Exception {
        String jsonBody = "{\"email\": \"admin@contoso.com\", \"password\": \"abc123\"}";
        return mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                ).andExpect(status().is3xxRedirection())
                .andExpect(cookie().exists("jwt"))
                .andReturn().getResponse().getCookie("jwt");
    }

    private Cookie getUserSession() throws Exception {
        String jsonBody = "{\"email\": \"jsmith@contoso.com\", \"password\": \"abc123\"}";
        return mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody)
                ).andExpect(status().is3xxRedirection())
                .andExpect(cookie().exists("jwt"))
                .andReturn().getResponse().getCookie("jwt");
    }

    // return 200 on success or duplicate to prevent enumeration
    @Test
    @Order(1)
    void registerUser200() throws Exception {
        // register the admin first as the first user is bootstrapped to admin
        String jsonBody = "{\"name\": \"Admin\", \"email\": \"admin@contoso.com\", \"password\": \"abc123\", \"verification\": \"abc123\"}";
        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody)).andExpect(status().is2xxSuccessful());
        // register another user as they will inherit 0 permissions
        jsonBody = "{\"name\": \"John Smith\", \"email\": \"jsmith@contoso.com\", \"password\": \"abc123\", \"verification\": \"abc123\"}";
        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody)).andExpect(status().is(200));
    }

    // return 400 on password mismatch or bad email
    @Test
    @Order(2)
    void registerUser400() throws Exception {
        String jsonBody = "{\"name\": \"Admin\", \"email\": \"admin@contoso.com\", \"password\": \"abc123\", \"verification\": \"abc124\"}";
        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody)).andExpect(status().is(400));
    }

    // redirects the user on successful login
    @Test
    @Order(3)
    void loginUser302() throws Exception {
        String jsonBody = "{\"email\": \"admin@contoso.com\", \"password\": \"abc123\"}";
        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody)
        ).andExpect(status().is(302));
    }

    // 400 on fail
    @Test
    @Order(4)
    void loginUser400() throws Exception {
        String jsonBody = "{\"email\": \"admin@contoso.com\", \"password\": \"abc124\"}";
        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody)
        ).andExpect(status().is(400));
    }

    // always passes and redirects, it clears the cookie
    @Test
    @Order(5)
    void logoutUser302() throws Exception {
        mockMvc.perform(
                        get("/api/auth/logout"))
                .andExpect(status().is(302));
    }

    // should return 200 and a list of permissions
    @Test
    @Order(6)
    void getPermissions200() throws Exception {
        Cookie session = getAdminSession();
        mockMvc.perform(get("/api/permission").cookie(session))
                .andExpect(status().is(200)).andExpect(jsonPath("$", not(empty())));
    }

    // no cookie should return 401
    @Test
    @Order(7)
    void getPermissions401() throws Exception {
        mockMvc.perform(get("/api/permission"))
                .andExpect(status().is(401));
    }

    // should return 403 without permissions
    @Test
    @Order(8)
    void getPermissions403() throws Exception {
        Cookie session = getUserSession();
        mockMvc.perform(get("/api/permission").cookie(session))
                .andExpect(status().is(403));
    }

    // should always return 200 with json regardless of session
    @Test
    @Order(9)
    void getNav200() throws Exception {
        mockMvc.perform(get("/api/nav"))
                .andExpect(status().is(200)).andExpect(jsonPath("$", not(empty())));
    }

    // returns 200 with json of all queues for any authenticated user
    @Test
    @Order(10)
    void getQueues200() throws Exception {
        Cookie session = getUserSession();
        mockMvc.perform(get("/api/queue").cookie(session))
                .andExpect(status().is(200)).andExpect(jsonPath("$", not(empty())));
    }

    // return 401 if there is no session
    @Test
    @Order(11)
    void getQueues401() throws Exception {
        mockMvc.perform(get("/api/queue")).andExpect(status().is(401));
    }

    // returns 200 with a list of users if there is an active user session
    // if there is no queue with the given queueId, 200 will still be returned with an empty list
    @Test
    @Order(12)
    void getUsersByQueue200() throws Exception {
        Cookie session = getUserSession();
        Queue defaultQueue = queueRepository.findByNameAndSub("Default", "Default");
        mockMvc.perform(get("/api/queue/users/" + defaultQueue.getId()).cookie(session))
                .andExpect(status().is(200)).andExpect(jsonPath("$", not(empty())));
    }

    // returns 401 without a session
    @Test
    @Order(13)
    void getUsersByQueue401() throws Exception {
        Queue defaultQueue = queueRepository.findByNameAndSub("Default", "Default");
        mockMvc.perform(get("/api/queue/users/" + defaultQueue.getId()))
                .andExpect(status().is(401));
    }

    // returns 200 if an admin user submits a valid request
    // we assert the queue has been created by performing a lookup and asserting it's not null
    @Test
    @Order(14)
    void createQueue200() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        String jsonBody = "{\"name\": \"Test\", \"sub\": \"Test\", \"description\": \"Test\", \"hidden\": false}";
        Cookie session = getAdminSession();
        mockMvc.perform(post("/api/queue").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(200));
        Queue result = queueRepository.findByNameAndSub("Test", "Test");
        assertNotNull(result);
    }

    // returns 400 if the request is bad
    @Test
    @Order(15)
    void createQueue400() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        String jsonBody = "{\"name\": \"\", \"sub\": \"Test\", \"description\": \"Test\", \"hidden\": false}";
        Cookie session = getAdminSession();
        mockMvc.perform(post("/api/queue").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(400));
    }

    // returns 401 if there is no user session
    @Test
    @Order(16)
    void createQueue401() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        String jsonBody = "{\"name\": \"Test\", \"sub\": \"Test\", \"description\": \"Test\", \"hidden\": false}";
        mockMvc.perform(post("/api/queue").contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(401));
    }

    // returns 403 if a user doesn't have correct permissions
    @Test
    @Order(17)
    void createQueue403() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        String jsonBody = "{\"name\": \"Test\", \"sub\": \"Test\", \"description\": \"Test\", \"hidden\": false}";
        Cookie session = getUserSession();
        mockMvc.perform(post("/api/queue").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(403));
    }

    // returns 409 if an admin user attempts to create a duplicate queue
    @Test
    @Order(18)
    void createQueue409() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue == null) {
            queueRepository.save(new Queue(null, "Test", "Test", "Test", false));
        }
        String jsonBody = "{\"name\": \"Test\", \"sub\": \"Test\", \"description\": \"Test\", \"hidden\": false}";
        Cookie session = getAdminSession();
        mockMvc.perform(post("/api/queue").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(409));
    }

    // returns 200 if an admin user submits a valid request
    // we assert the queue has been updated by performing a lookup using the updated data
    // we assert the lookup is not null
    @Test
    @Order(19)
    void updateQueue200() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test2", "Test2");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue == null) {
            queue = queueRepository.save(new Queue(null, "Test", "Test", "Test", false));
        }
        String jsonBody = "{\"id\": " + queue.getId() + ", \"name\": \"Test2\", \"sub\": \"Test2\", \"description\": \"Test2\", \"hidden\": false}";
        Cookie session = getAdminSession();
        mockMvc.perform(put("/api/queue").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(200));
        Queue result = queueRepository.findByNameAndSub("Test2", "Test2");
        assertNotNull(result);
    }

    // returns 400 if an admin user submits a bad request
    @Test
    @Order(20)
    void updateQueue400() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test2", "Test2");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue == null) {
            queue = queueRepository.save(new Queue(null, "Test", "Test", "Test", false));
        }
        String jsonBody = "{\"id\": " + queue.getId() + ", \"name\": \"\", \"sub\": \"Test2\", \"description\": \"Test2\", \"hidden\": false}";
        Cookie session = getAdminSession();
        mockMvc.perform(put("/api/queue").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(400));
    }

    // returns 401 if there is no session
    @Test
    @Order(21)
    void updateQueue401() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test2", "Test2");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue == null) {
            queue = queueRepository.save(new Queue(null, "Test", "Test", "Test", false));
        }
        String jsonBody = "{\"id\": " + queue.getId() + ", \"name\": \"Test2\", \"sub\": \"Test2\", \"description\": \"Test2\", \"hidden\": false}";
        mockMvc.perform(put("/api/queue").contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(401));
    }

    // returns 403 if a user without permissions attempts to modify a queue
    @Test
    @Order(22)
    void updateQueue403() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test2", "Test2");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue == null) {
            queue = queueRepository.save(new Queue(null, "Test", "Test", "Test", false));
        }
        String jsonBody = "{\"id\": " + queue.getId() + ", \"name\": \"Test2\", \"sub\": \"Test2\", \"description\": \"Test2\", \"hidden\": false}";
        Cookie session = getUserSession();
        mockMvc.perform(put("/api/queue").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(403));
    }

    // returns 404 if an admin user attempts to modify a queue that doesn't exist
    @Test
    @Order(23)
    void updateQueue404() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test2", "Test2");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue == null) {
            queueRepository.save(new Queue(null, "Test", "Test", "Test", false));
        }
        String jsonBody = "{\"id\": " + -1 + ", \"name\": \"Test2\", \"sub\": \"Test2\", \"description\": \"Test2\", \"hidden\": false}";
        Cookie session = getAdminSession();
        mockMvc.perform(put("/api/queue").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(404));
    }

    // returns 409 if an admin user attempts to rename a queue to an existing queue
    @Test
    @Order(24)
    void updateQueue409() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Test2", "Test2");
        if (queue != null) {
            queueRepository.delete(queue);
        }
        queue = queueRepository.findByNameAndSub("Test", "Test");
        if (queue == null) {
            queue = queueRepository.save(new Queue(null, "Test", "Test", "Test", false));
        }
        String jsonBody = "{\"id\": " + queue.getId() + ", \"name\": \"Default\", \"sub\": \"Default\", \"description\": \"Test2\", \"hidden\": false}";
        Cookie session = getAdminSession();
        mockMvc.perform(put("/api/queue").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(409));
    }

    // returns 200 with json if a user with Report:View permissions makes a request
    @Test
    @Order(25)
    void getReport200() throws Exception {
        Cookie session = getAdminSession();
        mockMvc.perform(get("/api/report").cookie(session))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$", notNullValue()));
    }

    // returns a 401 without a user session
    @Test
    @Order(26)
    void getReport401() throws Exception {
        mockMvc.perform(get("/api/report"))
                .andExpect(status().is(401));
    }

    // returns 403 if a user doesn't have permissions
    @Test
    @Order(27)
    void getReport403() throws Exception {
        Cookie session = getUserSession();
        mockMvc.perform(get("/api/report").cookie(session))
                .andExpect(status().is(403));
    }

    // returns 200 and json if a user with permissions performs the request
    @Test
    @Order(28)
    void getRoles200() throws Exception {
        Cookie session = getAdminSession();
        mockMvc.perform(get("/api/role").cookie(session))
                .andExpect(status().is(200)).andExpect(jsonPath("$", notNullValue()));
    }

    @Test
    @Order(29)
    void getRoles401() throws Exception {
		mockMvc.perform(get("/api/role"))
                .andExpect(status().is(401));
    }

    // returns 403 if a user doesn't have permissions
    @Test
    @Order(30)
    void getRoles403() throws Exception {
        Cookie session = getUserSession();
        mockMvc.perform(get("/api/role").cookie(session))
                .andExpect(status().is(403));
    }

    // returns 200 and JSON if a user with User:Admin performs the request
    // returns 200 even if no roles were found
    @Test
    @Order(31)
    void getRolesByUser200() throws Exception {
        User user = userRepository.findByEmail("admin@contoso.com");
        Cookie session = getAdminSession();
        mockMvc.perform(get("/api/role/user/" + user.getId()).cookie(session))
                .andExpect(status().is(200)).andExpect(jsonPath("$", notNullValue()));
    }

    // returns 401 if there is no user session
    @Test
    @Order(32)
    void getRolesByUser401() throws Exception {
        User user = userRepository.findByEmail("admin@contoso.com");
        mockMvc.perform(get("/api/role/user/" + user.getId()))
                .andExpect(status().is(401));
    }

    @Test
    @Order(33)
    void getRolesByUser403() throws Exception {
        User user = userRepository.findByEmail("admin@contoso.com");
        Cookie session = getUserSession();
        mockMvc.perform(get("/api/role/user/" + user.getId()).cookie(session))
                .andExpect(status().is(403));
    }

    // returns 200 when a user with User:Admin performs the request
    // we assert the modified user's roles are equal to size 1
    // because the API's behavior only grants specified roles
    @Test
    @Order(34)
    void setUserRoles200() throws Exception {
        User user = userRepository.findByEmail("jsmith@contoso.com");
        Cookie session = getAdminSession();
        Role adminRole = roleRepository.findByName("Admin");
        String jsonBody = "{ \"userId\": " + user.getId() + ", \"roles\": [ " + adminRole.getId() + " ]}";
        mockMvc.perform(put("/api/role/user").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(200));
        assertEquals(1, userRoleRepository.findByUserId(user.getId()).size());
        userRoleRepository.deleteByUserId(user.getId());
    }

    // returns 401 without a user session
    @Test
    @Order(35)
    void setUserRoles401() throws Exception {
        User user = userRepository.findByEmail("jsmith@contoso.com");
        Role adminRole = roleRepository.findByName("Admin");
        String jsonBody = "{ \"userId\": " + user.getId() + ", \"roles\": [ " + adminRole.getId() + " ]}";
        mockMvc.perform(put("/api/role/user").contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(401));
    }

    // returns 403 without User:Admin permissions
    @Test
    @Order(36)
    void setUserRoles403() throws Exception {
        User user = userRepository.findByEmail("jsmith@contoso.com");
        Cookie session = getUserSession();
        Role adminRole = roleRepository.findByName("Admin");
        String jsonBody = "{ \"userId\": " + user.getId() + ", \"roles\": [ " + adminRole.getId() + " ]}";
        mockMvc.perform(put("/api/role/user").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(403));

    }

    // returns 404 if the specified user isn't found
    @Test
    @Order(37)
    void setUserRoles404() throws Exception {
        Cookie session = getAdminSession();
        Role adminRole = roleRepository.findByName("Admin");
        String jsonBody = "{ \"userId\": " + -1 + ", \"roles\": [ " + adminRole.getId() + " ]}";
        mockMvc.perform(put("/api/role/user").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(404));
    }

    // return 200 with json if the user has Role:Admin permissions
    @Test
    @Order(38)
    void getRolePermissionsQueues200() throws Exception{
        Cookie session = getAdminSession();
        Role adminRole = roleRepository.findByName("Admin");
        mockMvc.perform(get("/api/role/" + adminRole.getId()).cookie(session))
                .andExpect(status().is(200)).andExpect(jsonPath("$", notNullValue()));
    }

    // returns 401 if there is no user session
    @Test
    @Order(39)
    void getRolePermissionsQueues401() throws Exception{
        Role adminRole = roleRepository.findByName("Admin");
        mockMvc.perform(get("/api/role/" + adminRole.getId()))
                .andExpect(status().is(401));
    }

    // returns 403 if the user doesn't have Role:Admin permissions
    @Test
    @Order(40)
    void getRolePermissionsQueues403() throws Exception{
        Cookie session = getUserSession();
        Role adminRole = roleRepository.findByName("Admin");
        mockMvc.perform(get("/api/role/" + adminRole.getId()).cookie(session))
                .andExpect(status().is(403));
    }

    // returns 404 if the role isn't found
    @Test
    @Order(41)
    void getRolePermissionsQueues404() throws Exception{
        Cookie session = getAdminSession();
        mockMvc.perform(get("/api/role/" + -1).cookie(session))
                .andExpect(status().is(404));
    }

    // returns 200 if a user with Role:Admin permissions submits a valid request
    // We verify functionality by performing a role lookup and asserting it's not null
    @Test
    @Order(42)
    void createRole200() throws Exception {
        Cookie session = getAdminSession();
        Role role = roleRepository.findByName("Test");
        if(role != null) {
            roleRepository.delete(role);
        }
        String jsonBody = "{\"name\": \"Test\", \"description\": \"Test\"}";
        mockMvc.perform(post("/api/role").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(200));
        Role check = roleRepository.findByName("Test");
        assertNotNull(check);
        roleRepository.delete(check);
    }

    // returns 400 if a user with Role:Admin permissions submits an invalid request
    @Test
    @Order(43)
    void createRole400() throws Exception {
        Cookie session = getAdminSession();
        Role role = roleRepository.findByName("Test");
        if(role != null) {
            roleRepository.delete(role);
        }
        String jsonBody = "{\"name\": \"\", \"description\": \"Test\"}";
        mockMvc.perform(post("/api/role").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(400));
    }

    // returns 401 if there is no user session
    @Test
    @Order(44)
    void createRole401() throws Exception {
        Role role = roleRepository.findByName("Test");
        if(role != null) {
            roleRepository.delete(role);
        }
        String jsonBody = "{\"name\": \"Test\", \"description\": \"Test\"}";
        mockMvc.perform(post("/api/role").contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(401));
    }

    // returns 403 if the user doesn't have Role:Admin permissions
    @Test
    @Order(45)
    void createRole403() throws Exception {
        Cookie session = getUserSession();
        Role role = roleRepository.findByName("Test");
        if(role != null) {
            roleRepository.delete(role);
        }
        String jsonBody = "{\"name\": \"Test\", \"description\": \"Test\"}";
        mockMvc.perform(post("/api/role").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(403));
    }

    // returns 409 if a user with Role:Admin permissions submits a role with a duplicate name
    @Test
    @Order(46)
    void createRole409() throws Exception {
        Cookie session = getAdminSession();
        Role role = roleRepository.findByName("Test");
        if(role == null) {
            role = roleRepository.save(new Role(null, "Test", "Test"));
        }
        String jsonBody = "{\"name\": \"Test\", \"description\": \"Test\"}";
        mockMvc.perform(post("/api/role").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(409));
        roleRepository.delete(role);
    }

    // returns 200 if a user with Role:Admin permissions modifies a role
    // We perform a lookup and asser the modified role exists
    @Test
    @Order(47)
    void updateRole200() throws Exception {
        Cookie session = getAdminSession();
        Role role = roleRepository.findByName("Test2");
        if(role != null){
            roleRepository.delete(role);
        }
        role = roleRepository.findByName("Test");
        if(role == null) {
            role = roleRepository.save(new Role(null, "Test", "Test"));
        }
        String jsonBody = "{ \"id\": " + role.getId() + ", \"name\": \"Test2\", \"description\": \"Test2\"}";
        mockMvc.perform(put("/api/role").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(200));
        Role check = roleRepository.findByName("Test2");
        assertNotNull(check);
        roleRepository.delete(check);
    }

    // return 400 if a user with Role:Admin performs a bad request
    @Test
    @Order(48)
    void updateRole400() throws Exception {
        Cookie session = getAdminSession();
        Role role = roleRepository.findByName("Test2");
        if(role != null){
            roleRepository.delete(role);
        }
        role = roleRepository.findByName("Test");
        if(role == null) {
            role = roleRepository.save(new Role(null, "Test", "Test"));
        }
        String jsonBody = "{ \"id\": " + role.getId() + ", \"name\": \"\", \"description\": \"Test2\"}";
        mockMvc.perform(put("/api/role").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(400));
    }

    // returns 401 is there is no user session
    @Test
    @Order(49)
    void updateRole401() throws Exception {

        Role role = roleRepository.findByName("Test2");
        if(role != null){
            roleRepository.delete(role);
        }
        role = roleRepository.findByName("Test");
        if(role == null) {
            role = roleRepository.save(new Role(null, "Test", "Test"));
        }
        String jsonBody = "{ \"id\": " + role.getId() + ", \"name\": \"Test2\", \"description\": \"Test2\"}";
        mockMvc.perform(put("/api/role").contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(401));
    }

    // return 403 if the user doesn't have Role:Admin permissions
    @Test
    @Order(50)
    void updateRole403() throws Exception {
        Cookie session = getUserSession();
        Role role = roleRepository.findByName("Test2");
        if(role != null){
            roleRepository.delete(role);
        }
        role = roleRepository.findByName("Test");
        if(role == null) {
            role = roleRepository.save(new Role(null, "Test", "Test"));
        }
        String jsonBody = "{ \"id\": " + role.getId() + ", \"name\": \"Test2\", \"description\": \"Test2\"}";
        mockMvc.perform(put("/api/role").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(403));
    }

    // returns 404 if the role is not found
    @Test
    @Order(51)
    void updateRole404() throws Exception {
        Cookie session = getAdminSession();
        String jsonBody = "{ \"id\": " + -1 + ", \"name\": \"Test2\", \"description\": \"Test2\"}";
        mockMvc.perform(put("/api/role").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(404));
    }

    // returns 409 if the another role is found with the same name
    @Test
    @Order(52)
    void updateRole409() throws Exception {
        Cookie session = getAdminSession();
        Role test = roleRepository.findByName("Test");
        if(test == null){
            test = roleRepository.save(new Role(null, "Test", "Test"));
        }
        Role test2 = roleRepository.findByName("Test2");
        if(test2 == null) {
            test2 = roleRepository.save(new Role(null, "Test2", "Test2"));
        }
        String jsonBody = "{ \"id\": " + test.getId() + ", \"name\": \"Test2\", \"description\": \"Test2\"}";
        mockMvc.perform(put("/api/role").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(409));
        roleRepository.delete(test);
        roleRepository.delete(test2);
    }

    // returns 200 is a user has Role:Admin permissions
    // we look up the deleted object and assert it's null
    @Test
    @Order(53)
    void deleteRole200() throws Exception {
        Cookie session = getAdminSession();
        Role role = roleRepository.findByName("Test");
        if(role == null){
            role = roleRepository.save(new Role(null, "Test", "Test"));
        }
        mockMvc.perform(delete("/api/role/" + role.getId()).cookie(session))
                .andExpect(status().is(200));
        assertNull(roleRepository.findById(role.getId()).orElse(null));
    }

    // returns 401 is there is no user session
    @Test
    @Order(54)
    void deleteRole401() throws Exception {
        Role role = roleRepository.findByName("Test");
        if(role == null){
            role = roleRepository.save(new Role(null, "Test", "Test"));
        }
        mockMvc.perform(delete("/api/role/" + role.getId()))
                .andExpect(status().is(401));
        roleRepository.delete(role);
    }

    // returns 403 if the user doesn't have Role:Admin permissions
    @Test
    @Order(55)
    void deleteRole403() throws Exception {
        Cookie session = getUserSession();
        Role role = roleRepository.findByName("Test");
        if(role == null){
            role = roleRepository.save(new Role(null, "Test", "Test"));
        }
        mockMvc.perform(delete("/api/role/" + role.getId()).cookie(session))
                .andExpect(status().is(403));
        roleRepository.delete(role);
    }

    // returns 404 if the specified role isn't found
    @Test
    @Order(56)
    void deleteRole404() throws Exception {
        Cookie session = getAdminSession();
        mockMvc.perform(delete("/api/role/" + -1).cookie(session))
                .andExpect(status().is(404));
    }

    // return 200 and json if user has Queue:Admin permissions
    @Test
    @Order(57)
    void getRolesByQueue200() throws Exception {
        Cookie session = getAdminSession();
        Queue queue = queueRepository.findByNameAndSub("Default", "Default");
        mockMvc.perform(get("/api/role/queue/" + queue.getId()).cookie(session))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$", notNullValue()));
    }

    // returns 401 if there is no user session
    @Test
    @Order(58)
    void getRolesByQueue401() throws Exception {
        Queue queue = queueRepository.findByNameAndSub("Default", "Default");
        mockMvc.perform(get("/api/role/queue/" + queue.getId()))
                .andExpect(status().is(401));
    }

    // returns 403 if the user doesn't have Queue:Admin permissions
    @Test
    @Order(59)
    void getRolesByQueue403() throws Exception {
        Cookie session = getUserSession();
        Queue queue = queueRepository.findByNameAndSub("Default", "Default");
        mockMvc.perform(get("/api/role/queue/" + queue.getId()).cookie(session))
                .andExpect(status().is(403));
    }

    // returns 404 is the specified queue can't be found
    @Test
    @Order(60)
    void getRolesByQueue404() throws Exception {
        Cookie session = getAdminSession();
        mockMvc.perform(get("/api/role/queue/" + -1).cookie(session))
                .andExpect(status().is(404))
                .andExpect(jsonPath("$", notNullValue()));
    }

    // returns 200 and json of tickets a user has access to
    @Test
    @Order(61)
    void getUserTickets200() throws Exception{
        Cookie session = getUserSession();
        mockMvc.perform(get("/api/ticket/me").cookie(session))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$", notNullValue()));
    }

    // returns 401 if there is no user session
    @Test
    @Order(62)
    void getUserTickets401() throws Exception{
        mockMvc.perform(get("/api/ticket/me"))
                .andExpect(status().is(401));
    }

    // returns 200 with json of ticket and messages if the user has access to the ticket
    @Test
    @Order(63)
    void getTicketWithMessages200() throws Exception {
        Cookie session = getAdminSession();
        UserWithPermissionsDto user;
        try {
            user = authService.auth(session.getValue());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Ticket ticket = ticketService.createTicket(new TicketRequestDto(null, "Test", null, null, null, "Test", false, null),user);
        mockMvc.perform(get("/api/ticket/" + ticket.getId()).cookie(session))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$", notNullValue()));
    }

    // returns 401 without a user session
    @Test
    @Order(64)
    void getTicketWithMessages401() throws Exception {
        Cookie session = getAdminSession();
        UserWithPermissionsDto user;
        try {
            user = authService.auth(session.getValue());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Ticket ticket = ticketService.createTicket(new TicketRequestDto(null, "Test", null, null, null, "Test", false, null),user);
        mockMvc.perform(get("/api/ticket/" + ticket.getId()))
                .andExpect(status().is(401));
    }

    // returns 403 if you don't have access to the ticket
    @Test
    @Order(65)
    void getTicketWithMessages403() throws Exception {
        Cookie session = getAdminSession();
        UserWithPermissionsDto user;
        try {
            user = authService.auth(session.getValue());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Ticket ticket = ticketService.createTicket(new TicketRequestDto(null, "Test", null, null, null, "Test", false, null),user);
        mockMvc.perform(get("/api/ticket/" + ticket.getId()).cookie(getUserSession()))
                .andExpect(status().is(403));
    }

    // returns 404 if the ticket can't be found
    @Test
    @Order(66)
    void getTicketWithMessages404() throws Exception {
        Cookie session = getAdminSession();
        mockMvc.perform(get("/api/ticket/" + -1).cookie(session))
                .andExpect(status().is(404));
    }

    // returns 302 redirect if a ticket is successfully submitted
    @Test
    @Order(67)
    void submitTicket302() throws  Exception {
        Cookie session = getUserSession();
        TicketRequestDto body = new TicketRequestDto(null, "Test", null, null, null, "Test", false, null);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(post("/api/ticket/new").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(302));
    }

    // returns 400 if a ticket is submitted with invalid information
    @Test
    @Order(68)
    void submitTicket400() throws  Exception {
        Cookie session = getUserSession();
        TicketRequestDto body = new TicketRequestDto(null, "", null, null, null, "Test", false, null);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(post("/api/ticket/new").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(400));
    }

    // returns 401 is there is no user session
    @Test
    @Order(69)
    void submitTicket401() throws  Exception {
        TicketRequestDto body = new TicketRequestDto(null, "Test", null, null, null, "Test", false, null);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(post("/api/ticket/new").contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(401));
    }

    // return 302 redirect on successful ticket update
    // We assert that the ticket contains 2 messages
    @Test
    @Order(70)
    void updateTicket302() throws Exception {
        Cookie session = getUserSession();
        UserWithPermissionsDto user;
        try {
            user = authService.auth(session.getValue());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Ticket ticket = ticketService.createTicket(new TicketRequestDto(null, "Test", null, null, null, "Test", false, null),user);
        TicketRequestDto body = new TicketRequestDto(ticket.getId(), null, null, null, null, "Test", false, null);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/ticket/" + ticket.getId()).cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(302));
        TicketWithMessagesDto result = ticketService.getTicketWithMessages(ticket.getId(), user);
        assertEquals(2, result.getMessages().size());
    }

    // returns 400 on bad request
    // assert ticket contains 1 message
    @Test
    @Order(71)
    void updateTicket400() throws Exception {
        Cookie session = getUserSession();
        UserWithPermissionsDto user;
        try {
            user = authService.auth(session.getValue());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Ticket ticket = ticketService.createTicket(new TicketRequestDto(null, "Test", null, null, null, "Test", false, null),user);
        TicketRequestDto body = new TicketRequestDto(ticket.getId(), null, null, null, null, "", false, null);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/ticket/" + ticket.getId()).cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(400));
        TicketWithMessagesDto result = ticketService.getTicketWithMessages(ticket.getId(), user);
        assertEquals(1, result.getMessages().size());
    }

    // returns 401 without a user session
    // assert ticket contains 1 message
    @Test
    @Order(72)
    void updateTicket401() throws Exception {
        Cookie session = getUserSession();
        UserWithPermissionsDto user;
        try {
            user = authService.auth(session.getValue());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Ticket ticket = ticketService.createTicket(new TicketRequestDto(null, "Test", null, null, null, "Test", false, null),user);
        TicketRequestDto body = new TicketRequestDto(ticket.getId(), null, null, null, null, "Test", false, null);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/ticket/" + ticket.getId()).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(401));
        TicketWithMessagesDto result = ticketService.getTicketWithMessages(ticket.getId(), user);
        assertEquals(1, result.getMessages().size());
    }

    // return 403 if you don't have ticket access
    // assert ticket contains 1 message
    @Test
    @Order(73)
    void updateTicket403() throws Exception {
        Cookie session = getAdminSession();
        UserWithPermissionsDto user;
        try {
            user = authService.auth(session.getValue());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Ticket ticket = ticketService.createTicket(new TicketRequestDto(null, "Test", null, null, null, "Test", false, null),user);
        TicketRequestDto body = new TicketRequestDto(ticket.getId(), null, null, null, null, "Test", false, null);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/ticket/" + ticket.getId()).cookie(getUserSession()).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(403));
        TicketWithMessagesDto result = ticketService.getTicketWithMessages(ticket.getId(), user);
        assertEquals(1, result.getMessages().size());
    }

    // throws 404 if the ticket can't be found
    @Test
    @Order(74)
    void updateTicket404() throws Exception {
        Cookie session = getUserSession();
        TicketRequestDto body = new TicketRequestDto(-1L, null, null, null, null, "Test", false, null);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/ticket/" + -1).cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(404));
    }

    // returns 200 and all users if there's a valid session
    @Test
    @Order(75)
    void getUsers200() throws Exception {
        Cookie session = getUserSession();
        mockMvc.perform(get("/api/user").cookie(session))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$", notNullValue()));
    }

    // returns 401 if there is no user session
    @Test
    @Order(76)
    void getUsers401() throws Exception {
        mockMvc.perform(get("/api/user"))
                .andExpect(status().is(401));
    }

    // returns 200 on success
    // we assert the user's name has changed according to the request
    // we then revert the change
    @Test
    @Order(77)
    void updateUser200() throws Exception {
        Cookie session = getAdminSession();
        User user = userRepository.findByEmail("jsmith@contoso.com");
        UserDto body = new UserDto(user.getId(), "Rusty Shackleford", "jsmith@contoso.com", false);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(200));
        user = userRepository.findByEmail("jsmith@contoso.com");
        assertEquals("Rusty Shackleford", user.getName());
        user.setName( "John Smith");
        userRepository.save(user);
    }

    // returns 400 on bad request
    @Test
    @Order(78)
    void updateUser400() throws Exception {
        Cookie session = getAdminSession();
        User user = userRepository.findByEmail("jsmith@contoso.com");
        UserDto body = new UserDto(user.getId(), "", "jsmith@contoso.com", false);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(400));
    }

    // returns 401 without user session
    @Test
    @Order(79)
    void updateUser401() throws Exception {
        User user = userRepository.findByEmail("jsmith@contoso.com");
        UserDto body = new UserDto(user.getId(), "Rusty Shackleford", "jsmith@contoso.com", false);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user").contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(401));
    }

    // returns 403 if the user doesn't have User:Admin permissions
    @Test
    @Order(80)
    void updateUser403() throws Exception {
        Cookie session = getUserSession();
        User user = userRepository.findByEmail("jsmith@contoso.com");
        UserDto body = new UserDto(user.getId(), "Rusty Shackleford", "jsmith@contoso.com", false);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(403));
    }

    // returns 404 if the user isn't found
    @Test
    @Order(81)
    void updateUser404() throws Exception {
        Cookie session = getAdminSession();
        UserDto body = new UserDto(-1L, "Rusty Shackleford", "jsmith@contoso.com", false);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(404));
    }

    // returns 200 and json containing user info if there's a valid session
    @Test
    @Order(82)
    void getMe200() throws Exception {
        Cookie session = getUserSession();
        mockMvc.perform(get("/api/user/me").cookie(session))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$.name", is("John Smith")));
    }

    // returns 401 with no session
    @Test
    @Order(83)
    void getMe401() throws Exception {
        mockMvc.perform(get("/api/user/me")).andExpect(status().is(401));
    }

    // returns 200 on success
    // we assert it's true by authenticating with new credentials
    // we then revert the change receiving another 200
    @Test
    @Order(84)
    void setUserPassword200() throws Exception {
        Cookie session = getAdminSession();
        LoginRequestDto body = new LoginRequestDto("jsmith@contoso.com", "q1w2e3");
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user/password").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(200));
        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody)
        ).andExpect(status().is(302));
        body.setPassword("abc123");
        jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user/password").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(200));
    }

    // returns 400 if the request is bad
    @Test
    @Order(85)
    void setUserPassword400() throws Exception {
        Cookie session = getAdminSession();
        LoginRequestDto body = new LoginRequestDto("jsmith@contoso.com", "");
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user/password").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(400));
    }

    // returns 401 is there is no user session
    @Test
    @Order(86)
    void setUserPassword401() throws Exception {
        LoginRequestDto body = new LoginRequestDto("jsmith@contoso.com", "q1w2e3");
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user/password").contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(401));
    }

    // returns 403 if the user is missing User:Admin permissions
    @Test
    @Order(87)
    void setUserPassword403() throws Exception {
        Cookie session = getUserSession();
        LoginRequestDto body = new LoginRequestDto("jsmith@contoso.com", "q1w2e3");
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user/password").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(403));
    }

    // returns 404 if the user is not found
    @Test
    @Order(88)
    void setUserPassword404() throws Exception {
        Cookie session = getAdminSession();
        LoginRequestDto body = new LoginRequestDto("NotARealUserabc123@contoso.com", "q1w2e3");
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user/password").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(404));
    }

    // returns 409 if the user email conflicts
    @Test
    @Order(89)
    void updateUser409() throws Exception {
        Cookie session = getAdminSession();
        User user = userRepository.findByEmail("jsmith@contoso.com");
        UserDto body = new UserDto(user.getId(), "Rusty Shackleford", "admin@contoso.com", false);
        String jsonBody = objectMapper.writeValueAsString(body);
        mockMvc.perform(put("/api/user").cookie(session).contentType(MediaType.APPLICATION_JSON).content(jsonBody))
                .andExpect(status().is(409));
    }
}
