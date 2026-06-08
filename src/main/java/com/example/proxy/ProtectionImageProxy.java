package com.example.proxy;

import java.util.Objects;
import java.util.Set;

public class ProtectionImageProxy implements Image {

    private final Image delegate;
    private final Set<String> allowedRoles;
    private final String currentUserRole;

    public ProtectionImageProxy(Image delegate, Set<String> allowedRoles, String currentUserRole) {
        this.delegate = Objects.requireNonNull(delegate);
        this.allowedRoles = Objects.requireNonNull(allowedRoles);
        this.currentUserRole = Objects.requireNonNull(currentUserRole);
    }

    @Override
    public String render() {
        if (!allowedRoles.contains(currentUserRole)) {
            throw new SecurityException(
                    "Acesso negado para role '" + currentUserRole + "' a " + delegate.getPath());
        }
        return delegate.render();
    }

    @Override
    public String getPath() {
        return delegate.getPath();
    }

    @Override
    public int getSizeBytes() {
        return delegate.getSizeBytes();
    }
}
