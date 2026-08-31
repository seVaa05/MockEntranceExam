package rs.ac.bg.fon.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@SpringBootTest
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

	@TestConfiguration
	static class MailTestConfiguration {
		@Bean
		JavaMailSender javaMailSender() {
			return new JavaMailSenderImpl();
		}
	}

}
