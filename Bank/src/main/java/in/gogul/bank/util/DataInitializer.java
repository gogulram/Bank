package in.gogul.bank.util;

import in.gogul.bank.model.AppUser;
import in.gogul.bank.model.Card;
import in.gogul.bank.repo.AppUserRepository;
import in.gogul.bank.repo.CardRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            AppUserRepository userRepo,
            CardRepository cardRepo,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepo.count() == 0) {

                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ROLE_SUPER_ADMIN");

                AppUser cust = new AppUser();
                cust.setUsername("john");
                cust.setPassword(passwordEncoder.encode("john123"));
                cust.setRole("ROLE_CUSTOMER");

                userRepo.save(admin);
                userRepo.save(cust);

                System.out.println("Default users created");
            }

            // CARDS
            if (cardRepo.count() == 0) {

                Card c1 = new Card();
                c1.setCardNumber("4111111111111111");
                c1.setOwnerUsername("john");
                c1.setBalance(10000L);
                c1.setPinHash(PinHasher.sha256("1234"));

                Card c2 = new Card();
                c2.setCardNumber("4222222222222222");
                c2.setOwnerUsername("john");
                c2.setBalance(50000L);
                c2.setPinHash(PinHasher.sha256("4321"));

                cardRepo.save(c1);
                cardRepo.save(c2);

                System.out.println("Default cards created");
            }

        };
    }
}
