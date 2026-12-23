package com.devconnect.DevConnect;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DevConnectApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private Validator validator;

	@Autowired
	private DeveloperRepository developerRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void contextLoads() {
		String encoded = passwordEncoder.encode("secret123");
		assertThat(passwordEncoder.matches("secret123", encoded)).isTrue();
	}

	@Test
	void createDeveloperRequestValidationWorks() {
		CreateDeveloperRequest invalid = new CreateDeveloperRequest();
		invalid.setName("A");
		invalid.setEmail("bad-email");
		invalid.setPhoneNumber("12345");
		invalid.setBio("");
		invalid.setYearsOfExperience(-1.0);

		Set<ConstraintViolation<CreateDeveloperRequest>> violations = validator.validate(invalid);
		assertThat(violations).hasSizeGreaterThanOrEqualTo(5);
	}

	@Test
	void developerEndToEndApiAndPostgres() throws Exception {
		String createBody1 = """
				{
				  "name": "Alice Test",
				  "email": "alice.test@devconnect.local",
				  "phoneNumber": "+91-9876543210",
				  "bio": "Full-stack Java and PostgreSQL developer",
				  "city": "Bengaluru",
				  "yearsOfExperience": 4.0,
				  "githubUrl": "https://github.com/alice",
				  "linkedInUrl": "https://linkedin.com/in/alice",
				  "skills": [
				    {"name": "Java", "category": "Language"},
				    {"name": "PostgreSQL", "category": "Database"}
				  ]
				}
				""";

		MvcResult createResult = mockMvc.perform(post("/api/v1/developers")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createBody1))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value("Alice Test"))
				.andExpect(jsonPath("$.email").value("alice.test@devconnect.local"))
				.andExpect(jsonPath("$.skills[*].name", containsInAnyOrder("Java", "PostgreSQL")))
				.andExpect(jsonPath("$.ownedProjects").doesNotExist())
				.andReturn();

		long aliceId = ((Number) JsonPath.read(createResult.getResponse().getContentAsString(), "$.id")).longValue();

		// Second developer sharing PostgreSQL skill
		String createBody2 = """
				{
				  "name": "Bob Test",
				  "email": "bob.test@devconnect.local",
				  "phoneNumber": "+91-9876543211",
				  "bio": "Database specialist",
				  "yearsOfExperience": 2.0,
				  "skills": [
				    {"name": "PostgreSQL", "category": "Database"}
				  ]
				}
				""";

		mockMvc.perform(post("/api/v1/developers")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createBody2))
				.andExpect(status().isCreated());

		// Duplicate email/phone conflict -> 409 with ErrorResponseDTO
		mockMvc.perform(post("/api/v1/developers")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createBody1))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));

		// Validation failure -> 400 with ErrorResponseDTO field errors
		mockMvc.perform(post("/api/v1/developers")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"A\",\"email\":\"bad\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errors.email").exists());

		// Third developer with NO skills should still appear in paginated list (LEFT JOIN FETCH)
		long charlieId = createDeveloperViaApi("Charlie NoSkills", "charlie@devconnect.local", "+91-9876543212");

		// List all (paginated PageResponseDTO)
		mockMvc.perform(get("/api/v1/developers")
						.param("page", "0")
						.param("size", "20")
						.param("sort", "name")
						.param("order", "asc"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id", hasItems((int) aliceId, (int) charlieId)))
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(20))
				.andExpect(jsonPath("$.totalElements").isNumber());

		// Get by ID & unknown ID -> 404
		mockMvc.perform(get("/api/v1/developers/{id}", aliceId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Alice Test"));

		mockMvc.perform(get("/api/v1/developers/{id}", 999999L))
				.andExpect(status().isNotFound());

		// Skill search (paginated matching & nonmatching) + paginated repository query check
		mockMvc.perform(get("/api/v1/developers/search").param("skill", "postgresql"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].email", hasItems("alice.test@devconnect.local", "bob.test@devconnect.local")))
				.andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(2)));

		Page<Developer> pagedSkillResult = developerRepository.getDeveloperBySkill("postgresql", PageRequest.of(0, 10));
		assertThat(pagedSkillResult.getTotalElements()).isGreaterThanOrEqualTo(2);

		// Invalid sort property returns 400 instead of 500
		mockMvc.perform(get("/api/v1/developers").param("sort", "nonexistentField"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errors").doesNotExist());

		// Unknown route -> 404, unsupported HTTP method -> 405
		mockMvc.perform(get("/api/v1/does-not-exist"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));

		mockMvc.perform(delete("/api/v1/developers/{id}", aliceId))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.status").value(405));

		mockMvc.perform(get("/api/v1/developers/search").param("skill", "COBOL"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(0)));

		// PUT full replacement
		String replaceBody = """
				{
				  "name": "Alice Replaced",
				  "email": "alice.test@devconnect.local",
				  "phoneNumber": "+91-9876543210",
				  "bio": "Senior backend engineer",
				  "city": "Pune",
				  "yearsOfExperience": 5.0,
				  "githubUrl": "https://github.com/alice-new",
				  "linkedInUrl": "https://linkedin.com/in/alice-new",
				  "skills": [
				    {"name": "Spring Boot", "category": "Framework"}
				  ]
				}
				""";

		mockMvc.perform(put("/api/v1/developers/{id}", aliceId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(replaceBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Alice Replaced"))
				.andExpect(jsonPath("$.city").value("Pune"))
				.andExpect(jsonPath("$.skills[*].name", contains("Spring Boot")));

		mockMvc.perform(put("/api/v1/developers/{id}", 999999L)
						.contentType(MediaType.APPLICATION_JSON)
						.content(replaceBody))
				.andExpect(status().isNotFound());

		// PATCH partial update (untouched fields remain unchanged)
		String patchBody = """
				{
				  "city": "Hyderabad",
				  "yearsOfExperience": 5.5
				}
				""";

		mockMvc.perform(patch("/api/v1/developers/{id}", aliceId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(patchBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.city").value("Hyderabad"))
				.andExpect(jsonPath("$.yearsOfExperience").value(5.5))
				.andExpect(jsonPath("$.name").value("Alice Replaced"))
				.andExpect(jsonPath("$.bio").value("Senior backend engineer"))
				.andExpect(jsonPath("$.skills[*].name", contains("Spring Boot")));
	}

	@Test
	void projectEndToEndApiAndPostgres() throws Exception {
		// Create owner and two member developers
		long ownerId = createDeveloperViaApi("Owner Dev", "owner@devconnect.local", "+91-9876543220");
		long memberId = createDeveloperViaApi("Member Dev", "member@devconnect.local", "+91-9876543221");
		long mentorId = createDeveloperViaApi("Mentor Dev", "mentor@devconnect.local", "+91-9876543222");

		String createProjectBody = """
				{
				  "projectTitle": "DevConnect API",
				  "projectDescription": "Developer collaboration platform",
				  "projectOwnerId": %d,
				  "gitHubUrl": "https://github.com/devconnect/api",
				  "skills": ["Java", "REST"],
				  "techStack": [
				    {"name": "Spring Boot", "category": "Framework"},
				    {"name": "PostgreSQL", "category": "Database"}
				  ],
				  "memberIds": [%d]
				}
				""".formatted(ownerId, memberId);

		MvcResult projectResult = mockMvc.perform(post("/api/v1/projects")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createProjectBody))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.projectId").isNumber())
				.andExpect(jsonPath("$.projectTitle").value("DevConnect API"))
				.andExpect(jsonPath("$.status").value("PLANNING"))
				.andExpect(jsonPath("$.projectOwner.id").value(ownerId))
				.andExpect(jsonPath("$.projectOwner.name").value("Owner Dev"))
				.andExpect(jsonPath("$.members", hasSize(1)))
				.andExpect(jsonPath("$.members[0].id").isNumber())
				.andExpect(jsonPath("$.members[0].joinedAt").isNotEmpty())
				.andExpect(jsonPath("$.members[0].developerId").value(memberId))
				.andExpect(jsonPath("$.techStack[*].name", containsInAnyOrder("Spring Boot", "PostgreSQL")))
				.andReturn();

		long projectId = ((Number) JsonPath.read(projectResult.getResponse().getContentAsString(), "$.projectId")).longValue();

		// Duplicate (title, ownerId) -> 409 Conflict
		mockMvc.perform(post("/api/v1/projects")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createProjectBody))
				.andExpect(status().isConflict());

		// Unknown owner -> 404 Not Found
		mockMvc.perform(post("/api/v1/projects")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createProjectBody.replace("\"projectOwnerId\": " + ownerId, "\"projectOwnerId\": 999999")))
				.andExpect(status().isNotFound());

		// List all & get by ID & unknown ID
		mockMvc.perform(get("/api/v1/projects"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].projectId", hasItem((int) projectId)));

		mockMvc.perform(get("/api/v1/projects/{projectId}", projectId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.projectTitle").value("DevConnect API"));

		mockMvc.perform(get("/api/v1/projects/{projectId}", 999999L))
				.andExpect(status().isNotFound());

		// Skill search (matching & nonmatching)
		mockMvc.perform(get("/api/v1/projects/search").param("skill", "spring boot"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].projectId", hasItem((int) projectId)));

		mockMvc.perform(get("/api/v1/projects/search").param("skill", "Haskell"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		// Add mentor via /members endpoint & verify duplicate member -> 409
		String addMemberBody = """
				{
				  "developerId": %d,
				  "role": "MENTOR"
				}
				""".formatted(mentorId);

		mockMvc.perform(post("/api/v1/projects/{projectId}/members", projectId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(addMemberBody))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.developerId").value(mentorId))
				.andExpect(jsonPath("$.role").value("MENTOR"));

		mockMvc.perform(post("/api/v1/projects/{projectId}/members", projectId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(addMemberBody))
				.andExpect(status().isConflict());

		// Projects by developer ID (owner, member, mentor, and unknown developer)
		mockMvc.perform(get("/api/v1/projects/developer/{developerId}", ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].projectId", hasItem((int) projectId)));

		mockMvc.perform(get("/api/v1/projects/developer/{developerId}", memberId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].projectId", hasItem((int) projectId)));

		mockMvc.perform(get("/api/v1/projects/developer/{developerId}", mentorId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].projectId", hasItem((int) projectId)));

		mockMvc.perform(get("/api/v1/projects/developer/{developerId}", 999999L))
				.andExpect(status().isNotFound());

		// PUT full replacement
		String replaceProjectBody = """
				{
				  "projectTitle": "DevConnect API v2",
				  "projectDescription": "Updated description",
				  "projectOwnerId": %d,
				  "status": "IN_PROGRESS",
				  "gitHubUrl": "https://github.com/devconnect/api-v2",
				  "skills": ["Java"],
				  "techStack": [{"name": "Docker", "category": "DevOps"}],
				  "memberIds": [%d]
				}
				""".formatted(ownerId, memberId);

		mockMvc.perform(put("/api/v1/projects/{projectId}", projectId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(replaceProjectBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.projectTitle").value("DevConnect API v2"))
				.andExpect(jsonPath("$.status").value("IN_PROGRESS"))
				.andExpect(jsonPath("$.members", hasSize(1)))
				.andExpect(jsonPath("$.techStack[*].name", contains("Docker")));

		// PATCH partial update (untouched fields remain unchanged)
		String patchProjectBody = """
				{
				  "status": "COMPLETED"
				}
				""";

		mockMvc.perform(patch("/api/v1/projects/{projectId}", projectId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(patchProjectBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("COMPLETED"))
				.andExpect(jsonPath("$.projectTitle").value("DevConnect API v2"))
				.andExpect(jsonPath("$.projectDescription").value("Updated description"))
				.andExpect(jsonPath("$.techStack[*].name", contains("Docker")));
	}

	@Test
	void authRegisterAndLoginEndToEnd() throws Exception {
		String registerBody = """
				{
				  "name": "Auth User",
				  "email": "Auth.User@DevConnect.local",
				  "password": "Password@1"
				}
				""";

		// Register with minimal payload (name, email, password) -> 201 Created, email normalized
		mockMvc.perform(post("/api/v1/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(registerBody))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.userId").isNumber())
				.andExpect(jsonPath("$.email").value("auth.user@devconnect.local"))
				.andExpect(jsonPath("$.role").value("DEVELOPER"))
				.andExpect(jsonPath("$.message").value("Welcome to DevConnect. Registration successful"));

		// Duplicate email (case-insensitive) -> 409 Conflict
		mockMvc.perform(post("/api/v1/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(registerBody))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));

		// Weak password validation failure -> 400 Bad Request
		String weakBody = """
				{
				  "name": "Weak User",
				  "email": "weak@devconnect.local",
				  "password": "weak"
				}
				""";
		mockMvc.perform(post("/api/v1/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(weakBody))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errors.password").exists());

		// Login success -> 200 OK
		String loginBody = """
				{
				  "email": "AUTH.USER@devconnect.local",
				  "password": "Password@1"
				}
				""";
		mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(loginBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").isNumber())
				.andExpect(jsonPath("$.email").value("auth.user@devconnect.local"))
				.andExpect(jsonPath("$.role").value("DEVELOPER"))
				.andExpect(jsonPath("$.message").value("Login successful"));

		// Wrong password -> 401 Unauthorized
		String badPasswordBody = """
				{
				  "email": "auth.user@devconnect.local",
				  "password": "WrongPassword@1"
				}
				""";
		mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(badPasswordBody))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));
	}

	private long createDeveloperViaApi(String name, String email, String phone) throws Exception {
		String body = """
				{
				  "name": "%s",
				  "email": "%s",
				  "phoneNumber": "%s",
				  "bio": "Test developer bio",
				  "yearsOfExperience": 3.0
				}
				""".formatted(name, email, phone);

		MvcResult result = mockMvc.perform(post("/api/v1/developers")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andReturn();

		return ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.id")).longValue();
	}
}
