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
            if (user.getUsername().equals(username) && user.checkPassword(password)) {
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

    public boolean checkRoleAndPermissions(Role requiredRole, Permission requiredPermission) {
        if (currentUser == null) {
            return false;
        }
        boolean roleMatches = currentUser.getRole() == requiredRole;
        boolean permissionMatches = currentUser.getPermissions().contains(requiredPermission);
        return roleMatches && permissionMatches;
    }
    public boolean isUsernameTaken(String username, String ignoreId) {
        for (User user : users) {
            if (user.getUsername().equals(username) && !user.getUserId().equals(ignoreId)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasPermission(Permission permission) {
        return currentUser != null && currentUser.getPermissions().contains(permission);
    }

    public boolean isUsernameTaken(String username, String ignoreId) {
        for (User user : users) {
            if (user.getUsername().equals(username) && !user.getUserId().equals(ignoreId)) {
                return true;
            }
        }
        return false;
    }

    public boolean isIdTaken(String id) {
        for (User user : users) {
            if (user.getUserId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    public List<model.Admin> getAdmins() {
        List<model.Admin> admins = new java.util.ArrayList<>();
        for (User user : users) {
            if (user instanceof model.Admin) {
                admins.add((model.Admin) user);
            }
        }
        return admins;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void addUser(User user) {
        if (user != null) {
            users.add(user);
        }
    }

    public boolean updateUser(String id, User updatedUser) {
        if (id == null || updatedUser == null) {
            return false;
        }

        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(id)) {
                users.set(i, updatedUser);
                return true;
            }
        }

        return false;
    }

    public boolean removeUser(String id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(id)) {
                users.remove(i);
                return true;
            }
        }

        return false;
    }


}
