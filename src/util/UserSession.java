package util;

import model.User;

public class UserSession {
    private static UserSession instance;
    private User currentUser;

    private UserSession(User user) {
        this.currentUser = user;
    }

    public static void createInstance(User user) {
        if (instance == null) {
            instance = new UserSession(user);
        }
    }

    public static UserSession getInstance() {
        return instance;
    }

    public static void clearInstance() {
        instance = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public boolean isAdmin() {
        // Giả sử email admin@gmail.com là admin
        return currentUser != null && "admin@gmail.com".equalsIgnoreCase(currentUser.getEmail());
    }
}