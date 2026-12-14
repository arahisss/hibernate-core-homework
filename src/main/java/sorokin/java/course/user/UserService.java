package sorokin.java.course.user;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;
import sorokin.java.course.account.AccountService;
import sorokin.java.course.config.TransactionHelper;

import java.util.*;

@Component
public class UserService {
    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;
    private final Map<Integer, User> userMap;
    private final AccountService accountService;

    public UserService(SessionFactory sessionFactory,
                       TransactionHelper transactionHelper,
                       AccountService accountService) {
        this.userMap = new HashMap<>();
        this.sessionFactory = sessionFactory;
        this.accountService = accountService;
        this.transactionHelper = transactionHelper;
    }

    public User createUser(String login) {
        String normalizedLogin = validateLogin(login);
        User user = new User(normalizedLogin);

        try {
            return transactionHelper.executeInTransactionOrJoin(() -> {
                sessionFactory.getCurrentSession().persist(user);
                accountService.createAccount(user);
                return user;
            });
        } catch (org.hibernate.exception.ConstraintViolationException e) {
            throw new IllegalArgumentException(
                    "Error: user with login=" + normalizedLogin + " already exists"
            );
        }
    }

    public User findUserById(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("user id must be > 0");
        }
        var user = userMap.get(id);
        if (user == null) {
            throw new IllegalArgumentException("No such user with id=%s".formatted(id));
        }
        return user;
    }

    public List<User> findAll() {
        return transactionHelper.executeInTransactionOrJoin(() ->
            sessionFactory.getCurrentSession()
                    .createQuery("select u from User u left join fetch u.accountList", User.class)
                    .list()
        );
    }

    private String validateLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("login must not be blank");
        }
        return login.trim();
    }
}
