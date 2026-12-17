package osu.search;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import osu.auth.service.JwtService;
import osu.config.JwtAuthenticationFilter;
import osu.config.SecurityConfiguration;
import osu.employee.service.EmployeeService;
import osu.project.service.ProjectService;
import osu.user.model.User;

import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        osu.employee.controller.EmployeeController.class,
        osu.project.controller.ProjectController.class
})
@Import({SecurityConfiguration.class, JwtAuthenticationFilter.class})
class SearchEndpointsMvcTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private ProjectService projectService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    private User authenticatedUser;
    private RequestPostProcessor authentication;

    @BeforeEach
    void setUp() {
        authenticatedUser = new User();
        authenticatedUser.setId(7L);
        authenticatedUser.setEmail("search@example.com");
        authenticatedUser.setRole("USER");
        authenticatedUser.setIsActive(true);
        Authentication token = new UsernamePasswordAuthenticationToken(
                authenticatedUser, null, authenticatedUser.getAuthorities());
        authentication = authentication(token);
    }

    @Test
    void projectNameSearchRouteBindsEncodedSpaces() throws Exception {
        mockMvc.perform(get("/api/v1/projects/search/name/{projectName}", "New Project")
                        .with(authentication))
                .andExpect(status().isOk());

        verify(projectService).getProjectsByProjectName("New Project", authenticatedUser);
    }

    @Test
    void projectCodeStatusAndSortRoutesDispatchToTheirServices() throws Exception {
        mockMvc.perform(get("/api/v1/projects/search/code/ABC").with(authentication))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/projects/search/status/IN_PROGRESS").with(authentication))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/projects/sort/start-date/asc").with(authentication))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/projects/sort/start-date/desc").with(authentication))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/projects/sort/end-date/asc").with(authentication))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/projects/sort/end-date/desc").with(authentication))
                .andExpect(status().isOk());

        verify(projectService).getProjectsByProjectCode("ABC", authenticatedUser);
        verify(projectService).getProjectsByProjectStatus(
                osu.project.enums.ProjectStatus.IN_PROGRESS, authenticatedUser);
        verify(projectService).getAllProjectsOrderedByStartDateAsc(authenticatedUser);
        verify(projectService).getAllProjectsOrderedByStartDateDesc(authenticatedUser);
        verify(projectService).getAllProjectsOrderedByEndDateAsc(authenticatedUser);
        verify(projectService).getAllProjectsOrderedByEndDateDesc(authenticatedUser);
    }

    @Test
    void employeeNameAndSalaryRoutesBindParametersAndDefaults() throws Exception {
        mockMvc.perform(get("/api/v1/employees/name-search")
                        .param("firstName", "Alice")
                        .param("lastName", "Smith")
                        .with(authentication))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/employees/by-salary").with(authentication))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/employees/by-salary")
                        .param("order", "desc")
                        .with(authentication))
                .andExpect(status().isOk());

        verify(employeeService).findEmployeesByName("Alice", "Smith", authenticatedUser);
        verify(employeeService).getEmployeesSortedBySalary("asc", authenticatedUser);
        verify(employeeService).getEmployeesSortedBySalary("desc", authenticatedUser);
    }
}
