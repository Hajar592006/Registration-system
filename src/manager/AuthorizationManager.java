package manager;

import enums.Permission;
import enums.Role;

public class AuthorizationManager {

    private AuthenticationManager authenticationManager;

    public AuthorizationManager(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    public boolean hasPermission(Permission permission) {

        if (authenticationManager == null || authenticationManager.getCurrentUser() == null) {
            return false;
        }

        return authenticationManager.getCurrentUser().getPermissions().contains(permission);
    }

    public boolean hasRole(Role role) {

        if (authenticationManager == null || authenticationManager.getCurrentUser() == null) {
            return false;
        }

        return authenticationManager.getCurrentUser().getRole() == role;
    }
}
