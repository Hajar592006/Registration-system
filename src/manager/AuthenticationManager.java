package manager;

import java.util.List;

import model.User;
import enums.Role;
import enums.Permission;

public class AuthenticationManager {
    private List<User> users;
    private User currentUser;

    public AuthenticationManager(List<User> users) {
        this.users = users;
        this.currentUser = null;
    }

    public boolean login(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username)
                    && user.checkPassword(password)) {
                currentUser = user;
                return true;
            }
        }
        currentUser = null;
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean checkRoleAndPermissions(
            Role requiredRole, Permission requiredPermission) {
        if (currentUser == null) {
            return false;
        }
        boolean roleMatches =
                currentUser.getRole() == requiredRole;
        boolean permissionMatches =
                currentUser.getPermissions().contains(requiredPermission);
        return roleMatches && permissionMatches;
    }

    public User getCurrentUser() {
        return currentUser;
    }


}
