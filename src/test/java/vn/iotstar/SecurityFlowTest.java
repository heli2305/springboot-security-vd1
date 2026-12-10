package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserMapper userMapper;

    @Test
    void homeAndLoginPagesArePublic() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("IOTSTAR SHOP")));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đăng nhập")));
    }

    @Test
    void dashboardRedirectsToLoginWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "user@hcmute.edu.vn", roles = "USER")
    void dashboardForbiddenForNormalUser() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(username = "trungnh@hcmute.edu.vn", roles = "ADMIN")
    void dashboardAllowedForAdminAndShowsEmailInHeader() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("trungnh@hcmute.edu.vn")))
                .andExpect(content().string(containsString("Đăng xuất")));
    }

    @Test
    void formLoginWithSeededAdminEmailSucceeds() throws Exception {
        mockMvc.perform(formLogin("/login")
                        .user("email", "trungnh@hcmute.edu.vn")
                        .password("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void userMapperMapsRoleFields() {
        Role role = new Role("ADMIN");
        role.setId(1L);
        User user = new User();
        user.setId(10L);
        user.setEmail("admin@test.com");
        user.setFullName("Admin");
        user.setEnabled(true);
        user.setRole(role);

        UserDTO dto = userMapper.toDto(user);
        assertThat(dto.getEmail()).isEqualTo("admin@test.com");
        assertThat(dto.getRoleId()).isEqualTo(1L);
        assertThat(dto.getRoleName()).isEqualTo("ADMIN");
    }
}
