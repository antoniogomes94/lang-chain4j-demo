package br.com.isiflix.ai.langchaindemo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "langchain4j.open-ai.chat-model.api-key=test-key")
class LangchaindemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
