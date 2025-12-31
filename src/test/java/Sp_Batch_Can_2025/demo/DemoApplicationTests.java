package Sp_Batch_Can_2025.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@EntityScan(basePackages = "Entities")

class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
