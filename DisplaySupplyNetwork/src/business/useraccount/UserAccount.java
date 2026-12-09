/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.useraccount;

import business.person.Person;
import business.role.Role;

/**
 *
 * @author jiahao zeng
 * A login account: username + password, WHO it belongs to (Person),
 * and WHAT it can do (Role).
 */
public class UserAccount {

    private static int counter = 1;

    private final String accountId;
    private String username;
    private String password;
    private Person person;
    private Role role;

    public UserAccount(String username, String password, Person person, Role role) {
        this.accountId = String.format("U%04d", counter++);
        this.username = username;
        this.password = password;
        this.person = person;
        this.role = role;
    }

    /**
     * Checks a login attempt. There is deliberately NO getPassword():
     * other classes can ask "is this the right password?" but can never read it.
     */
    public boolean matchesPassword(String input) {
        return input != null && input.equals(password);
    }

    // ----- Getters -----
    public String getAccountId() {
        return accountId;
    }

    public String getUsername() {
        return username;
    }

    public Person getPerson() {
        return person;
    }

    public Role getRole() {
        return role;
    }

    // ----- Setters (used by admin CRUD) -----
    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return username;
    }
}
