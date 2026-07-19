package com.penjualan.model;

/**
 * Kelas User merepresentasikan pengguna aplikasi (admin/kasir) yang dapat login.
 * Merupakan subclass dari Orang (inheritance).
 */
public class User extends Orang {

    private String username;
    private String password;
    private String role; // ADMIN atau KASIR

    public User() {
        super();
    }

    public User(int id, String nama, String username, String password, String role) {
        super(id, nama);
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    /**
     * Implementasi method abstrak dari superclass Orang.
     * Ini adalah contoh POLIMORFISME (method overriding).
     */
    @Override
    public String tampilkanInfo() {
        return "User#" + getId() + " - " + getNama() + " (" + username + ") Role: " + role;
    }
}
