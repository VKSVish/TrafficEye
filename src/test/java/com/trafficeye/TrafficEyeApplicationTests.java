package com.trafficeye;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TrafficEyeApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void contextLoads() {
	}

	@Test
	void testUserRegistration() throws Exception {
		String uniqueBadge = "TEST" + UUID.randomUUID().toString().substring(0, 8);
		String registerPayload = String.format("""
			{
				"badgeNumber": "%s",
				"name": "Test Officer",
				"rank": "Inspector",
				"role": "ROLE_OFFICER",
				"password": "testPassword123"
			}
		""", uniqueBadge);

		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(registerPayload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").exists());
	}

	@Test
	void testUserLogin() throws Exception {
		String uniqueBadge = "LOGIN" + UUID.randomUUID().toString().substring(0, 8);
		
		// First register a user
		String registerPayload = String.format("""
			{
				"badgeNumber": "%s",
				"name": "Login Test",
				"rank": "Sergeant",
				"role": "ROLE_OFFICER",
				"password": "loginPassword123"
			}
		""", uniqueBadge);

		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(registerPayload))
				.andExpect(status().isOk());

		// Then try to login
		String loginPayload = String.format("""
			{
				"badgeNumber": "%s",
				"password": "loginPassword123"
			}
		""", uniqueBadge);

		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginPayload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").exists())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.badgeNumber").value(uniqueBadge));
	}

	@Test
	void testInvalidLogin() throws Exception {
		String loginPayload = """
			{
				"badgeNumber": "INVALID_NONEXISTENT",
				"password": "wrongPassword"
			}
		""";

		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginPayload))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void testDuplicateRegistration() throws Exception {
		String uniqueBadge = "DUP" + UUID.randomUUID().toString().substring(0, 8);
		String registerPayload = String.format("""
			{
				"badgeNumber": "%s",
				"name": "Duplicate Test",
				"rank": "Officer",
				"role": "ROLE_OFFICER",
				"password": "duplicatePassword123"
			}
		""", uniqueBadge);

		// First registration should succeed
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(registerPayload))
				.andExpect(status().isOk());

		// Second registration with same badge number should fail
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(registerPayload))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").exists());
	}

	@Test
	void testGetOfficersWithoutAuth() throws Exception {
		mockMvc.perform(get("/officers"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void testGetVehiclesWithoutAuth() throws Exception {
		mockMvc.perform(get("/vehicles"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void testGetViolationsWithoutAuth() throws Exception {
		mockMvc.perform(get("/violations"))
				.andExpect(status().isUnauthorized());
	}

}
