package com.library.users.model;

public enum Role {
    ADMIN(1, "ADMIN"),
    USER(2, "USER");

    private final long roleId;
    private final String role;

    Role(long roleId, String role) {
        this.roleId = roleId;
        this.role = role;
    }

    public long getRoleId() {
        return roleId;
    }

    public String getRole() {
        return role;
    }

    public static Role fromRoleId(long id) {
        for (Role role : values()) {
            if (role.roleId == id) {
                return role;
            }
        }
        throw new IllegalArgumentException("Rol no válido Id: " + id);
    }
}