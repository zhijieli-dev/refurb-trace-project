package it.zhijieli.refurb_trace;

import it.zhijieli.refurb_trace.user.InitialAdminRunner;
import it.zhijieli.refurb_trace.user.Role;
import it.zhijieli.refurb_trace.user.User;
import it.zhijieli.refurb_trace.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
		"app.initial-admin.first-name=Mario",
		"app.initial-admin.last-name=Rossi",
		"app.initial-admin.email=admin@example.com",
		"app.initial-admin.password=TestPassword123!"
})
@Testcontainers
class RefurbTraceApplicationTests {

	@Container
	@ServiceConnection
	private static final MySQLContainer mySQLContainer = new MySQLContainer("mysql:8.4");

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private InitialAdminRunner initialAdminRunner;

	@Test
	void shouldCreateInitialAdminOnStartup() {
		assertThat(userRepository.count()).isEqualTo(1L);

		User admin = userRepository.findByEmail("admin@example.com").orElseThrow();

		assertThat(admin.getFirstName()).isEqualTo("Mario");
		assertThat(admin.getLastName()).isEqualTo("Rossi");
		assertThat(admin.getEmail()).isEqualTo("admin@example.com");
		assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
		assertThat(admin.isActive()).isTrue();

		assertThat(admin.getPasswordHash()).isNotEqualTo("TestPassword123!");
		assertThat(passwordEncoder.matches("TestPassword123!", admin.getPasswordHash())).isTrue();
	}

	@Test
	void shouldKeepExistingAdminWhenRunnerRunsAgain() throws Exception {
		User admin = userRepository.findByEmail("admin@example.com").orElseThrow(()
				-> new UsernameNotFoundException("Admin not found"));

		Long id = admin.getId();
		String passwordHash = admin.getPasswordHash();

		initialAdminRunner.run(new DefaultApplicationArguments());

		User adminAfter = userRepository.findByEmail("admin@example.com").orElseThrow(()
				-> new UsernameNotFoundException("Admin not found"));

		assertThat(userRepository.count()).isEqualTo(1L);
		assertThat(adminAfter.getId()).isEqualTo(id);
		assertThat(adminAfter.getPasswordHash()).isEqualTo(passwordHash);
	}
}
