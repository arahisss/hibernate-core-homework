package sorokin.java.course.config;

import org.hibernate.SessionFactory;
import org.springframework.core.env.Environment;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import sorokin.java.course.account.Account;
import sorokin.java.course.user.User;

import java.util.Scanner;

@Configuration
@PropertySource("classpath:application.properties")
public class ApplicationConfiguration {

    @Bean
    public Scanner scanner() {
        return new Scanner(System.in);
    }

    @Bean(destroyMethod = "close")
    public SessionFactory sessionFactory(Environment env) {
        org.hibernate.cfg.Configuration cfg =
                new org.hibernate.cfg.Configuration();

        String currentSessionContext = env.getRequiredProperty(
                "hibernate.current_session_context_class");

        cfg.addAnnotatedClass(User.class)
                .addAnnotatedClass(Account.class)
                .setProperty("hibernate.connection.driver_class",
                        env.getRequiredProperty("db.driver"))
                .setProperty("hibernate.connection.url",
                        env.getRequiredProperty("db.url"))
                .setProperty("hibernate.connection.username",
                        env.getRequiredProperty("db.username"))
                .setProperty("hibernate.connection.password",
                        env.getRequiredProperty("db.password"))
                .setProperty("hibernate.dialect",
                        env.getRequiredProperty("db.dialect"))
                .setProperty("hibernate.hbm2ddl.auto",
                        env.getRequiredProperty("hibernate.hbm2ddl.auto"))
                .setProperty("hibernate.show_sql",
                        env.getRequiredProperty("hibernate.show_sql"))
                .setProperty("hibernate.format_sql",
                        env.getRequiredProperty("hibernate.format_sql"))
                .setProperty("hibernate.current_session_context_class",
                        currentSessionContext);
        return cfg.buildSessionFactory();
    }
}
