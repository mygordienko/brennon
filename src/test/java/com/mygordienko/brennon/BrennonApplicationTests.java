package com.mygordienko.brennon;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class BrennonApplicationTests {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:18.4"))
			.withDatabaseName("brennon")
			.withUsername("postgres")
			.withPassword("example")
			.withUrlParam("currentSchema", "brennon")
			.withInitScript("init.sql");

	@Container
	static GenericContainer<?> redisContainer = new GenericContainer<>(DockerImageName.parse("redis:8-alpine"))
			.withExposedPorts(6379);

	/**
	 * NOTE: THere is no official Rustfs testcontainer yet.
	 */
	@Container
	static GenericContainer<?> rustFsContainer = new GenericContainer<>(DockerImageName.parse("rustfs/rustfs:1.0.1"))
            .withExposedPorts(9000)
            .withEnv("RUSTFS_VOLUMES", "/data/rustfs")
			.withEnv("RUSTFS_ADDRESS", "0.0.0.0:9000")
			.withEnv("RUSTFS_CONSOLE_ENABLE", "false")
			.withEnv("RUSTFS_ACCESS_KEY", "rustfsadmin")
			.withEnv("RUSTFS_SECRET_KEY", "rustfsadminpassword");

	@DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.data.redis.host", redisContainer::getHost);
		registry.add("spring.data.redis.port", () -> redisContainer.getMappedPort(6379));

		String host = rustFsContainer.getHost();
        Integer mappedPort = rustFsContainer.getMappedPort(9000);

        String accessKeyId = rustFsContainer.getEnvMap().get("RUSTFS_ACCESS_KEY");
		String secretAccessKey = rustFsContainer.getEnvMap().get("RUSTFS_SECRET_KEY");
        registry.add("brennon.ticket.attachments.storage.s3.endpoint", () -> "http://%s:%s".formatted(host, mappedPort));
        registry.add("brennon.ticket.attachments.storage.s3.credentials.accessKeyId", () -> accessKeyId);
		registry.add("brennon.ticket.attachments.storage.s3.credentials.secretAccessKey", () -> secretAccessKey);
        registry.add("brennon.profile.images.storage.s3.endpoint", () -> "http://%s:%s".formatted(host, mappedPort));
        registry.add("brennon.profile.images.storage.s3.credentials.accessKeyId", () -> accessKeyId);
        registry.add("brennon.profile.images.storage.s3.credentials.secretAccessKey", () -> secretAccessKey);
    }

	@Test
	void contextLoads() {
	}

	@Test
	void profilePageRenders() throws Exception {
		mockMvc.perform(get("/profile").with(user("john@mail.com").authorities(
				new SimpleGrantedAuthority("user:read"),
				new SimpleGrantedAuthority("user:write"))))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Choose profile image")));
	}

	@Test
	void currentUserProfileFragmentRenders() throws Exception {
		mockMvc.perform(get("/current-user-profile").with(user("john@mail.com").authorities(
				new SimpleGrantedAuthority("user:read"),
				new SimpleGrantedAuthority("user:write"))))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("John Smith")));
	}

	@Test
	void ticketDetailsWithReplyRendersReplyAuthorAvatar() throws Exception {
		var ticketId = 9001L;
		jdbcTemplate.update("""
				insert into tickets (id, subject, text, status, author_id, version, created, updated, last_attachment_id, last_reply_id)
				values (?, ?, ?, ?, ?, ?, now(), now(), 0, 1)
				""", ticketId, "Ticket with reply", "Ticket text", "0010", "1", 0);
		jdbcTemplate.update("""
				insert into ticket_replies (id, ticket_id, text, author_id, created, updated)
				values (?, ?, ?, ?, now(), now())
				""", 1, ticketId, "Reply text", "2");
		jdbcTemplate.update("update user_profiles set profile_image_file_id = ? where id = ?", "file-2", "2");

		mockMvc.perform(get("/tickets/" + ticketId).with(user("john@mail.com").authorities(
				new SimpleGrantedAuthority("user:read"),
				new SimpleGrantedAuthority("user:write"),
				new SimpleGrantedAuthority("support:read"),
				new SimpleGrantedAuthority("support:write"))))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("/api/v1/profile/2/images/file-2")));
	}

	@Test
	void ticketDetailsRendersAttachmentDownloadUrl() throws Exception {
		var ticketId = 9002L;
		var attachmentId = 7;
		jdbcTemplate.update("""
				insert into tickets (id, subject, text, status, author_id, version, created, updated, last_attachment_id, last_reply_id)
				values (?, ?, ?, ?, ?, ?, now(), now(), 7, 0)
				""", ticketId, "Ticket with attachment", "Ticket text", "0010", "1", 0);
		jdbcTemplate.update("""
				insert into ticket_attachments (id, ticket_id, file_id, name, author_id, created)
				values (?, ?, ?, ?, ?, now())
				""", attachmentId, ticketId, "file-7", "screenshot.png", "2");

		mockMvc.perform(get("/tickets/" + ticketId).with(user("john@mail.com").authorities(
				new SimpleGrantedAuthority("user:read"),
				new SimpleGrantedAuthority("user:write"),
				new SimpleGrantedAuthority("support:read"),
				new SimpleGrantedAuthority("support:write"))))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("/api/v1/tickets/9002/attachments/7")));
	}
}