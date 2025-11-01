package apap.ti._5.Insurance_2306203873_be;

import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306203873_be.repository.InsurancePlanRepository;
import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@SpringBootApplication
public class Insurance2306203873BeApplication {

	public static void main(String[] args) {
		SpringApplication.run(Insurance2306203873BeApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(InsurancePlanRepository insurancePlanRepository) {
		return args -> {
			Faker faker = new Faker();
			Random random = new Random();
			
			// Generate 10 dummy insurance plans
			for (int i = 0; i < 10; i++) {
				long count = insurancePlanRepository.count();
				String id = "INS" + (count + 1);
				
				// Generate random services (1-4 services)
				List<ServiceEnum> allServices = Arrays.asList(ServiceEnum.values());
				int numServices = random.nextInt(4) + 1; // 1 to 4 services
				List<ServiceEnum> applicableServices = new ArrayList<>();
				List<ServiceEnum> shuffledServices = new ArrayList<>(allServices);
				java.util.Collections.shuffle(shuffledServices);
				for (int j = 0; j < numServices; j++) {
					applicableServices.add(shuffledServices.get(j));
				}
				
				// Generate random price and coverage
				int price = faker.number().numberBetween(50000, 1000000) * 1000; // 50k - 1M (in thousands)
				int coverage = price * faker.number().numberBetween(10, 50); // Coverage 10-50x price
				
				InsurancePlan insurancePlan = InsurancePlan.builder()
						.id(id)
						.providerId("PROV" + String.format("%03d", faker.number().numberBetween(1, 100)))
						.planName(faker.commerce().productName() + " Insurance Plan")
						.price(price)
						.coverage(coverage)
						.coverageDetails("Coverage includes: " + faker.lorem().sentence(10))
						.applicableService(applicableServices)
						.expiredByDays(faker.number().numberBetween(7, 365))
						.build();
				
				insurancePlanRepository.save(insurancePlan);
			}
		};
	}
}
