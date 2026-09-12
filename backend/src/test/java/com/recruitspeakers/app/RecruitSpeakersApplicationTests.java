package com.recruitspeakers.app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@org.springframework.test.context.ActiveProfiles("test")
@SpringBootTest(properties="spring.config.import=")
class RecruitSpeakersApplicationTests {

	@Test
	void contextLoads() {
	}

}
