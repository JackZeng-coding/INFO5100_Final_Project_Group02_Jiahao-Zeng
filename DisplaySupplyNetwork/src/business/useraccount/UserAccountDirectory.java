/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.useraccount;

import business.person.Person;
import business.role.Role;
import business.util.Validator;
import java.util.ArrayList;

/**
 * @author jiahao zeng 
 * Holds and manages a list of UserAccounts (create / find /
 * login / delete).
 */
public class UserAccountDirectory {

    private final ArrayList<UserAccount> userAccountList;

    public UserAccountDirectory() {
        userAccountList = new ArrayList<>();
    }

    public ArrayList<UserAccount> getUserAccountList() {
        return userAccountList;
    }

    /**
     * Creates and stores a new account. Returns null (nothing is created) if:
     * the username is not a strong username, the password is not a strong password,
     * the role is null, or the username is already used in this directory.
     */
    public UserAccount createUserAccount(String username, String password, Person person, Role role) {
        if (!Validator.isValidUsername(username) || !Validator.isStrongPassword(password, username)) {
            return null;
        }
        if (role == null || findByUsername(username) != null) {
            return null;
        }
        UserAccount account = new UserAccount(username, password, person, role);
        userAccountList.add(account);
        return account;
    }

    /**
     * Finds an account by username (case-insensitive). Returns null if not found.
     */
    public UserAccount findByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (UserAccount account : userAccountList) {
            if (account.getUsername().equalsIgnoreCase(username)) {
                return account;
            }
        }
        return null;
    }

    /**
     * Login check. Returns the account if username AND password match,
     * otherwise null.
     */
    public UserAccount authenticateUser(String username, String password) {
        UserAccount account = findByUsername(username);
        if (account != null && account.matchesPassword(password)) {
            return account;
        }
        return null;
    }

    public boolean removeUserAccount(UserAccount account) {
        return userAccountList.remove(account);
    }
}
