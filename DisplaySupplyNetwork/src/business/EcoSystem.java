/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business;

import business.enterprise.Enterprise;
import business.network.Network;
import business.organization.Organization;
import business.person.PersonDirectory;
import business.useraccount.UserAccount;
import business.useraccount.UserAccountDirectory;
import java.util.ArrayList;

/**
 *
 * @author jiahao zeng 
 * Root object of the whole system. Everything (networks,
 * enterprises, organizations, accounts) can be reached from here. It also holds
 * the System Admin's own people and accounts.
 */
public class EcoSystem {

    private final ArrayList<Network> networkList;
    private final PersonDirectory personDirectory;           // system admins (people)
    private final UserAccountDirectory userAccountDirectory; // system admins (accounts)

    public EcoSystem() {
        networkList = new ArrayList<>();
        personDirectory = new PersonDirectory();
        userAccountDirectory = new UserAccountDirectory();
    }

    // ----- Network CRUD -----
    public Network createNetwork(String name) {
        Network network = new Network(name);
        networkList.add(network);
        return network;
    }

    public Network findNetworkById(String networkId) {
        if (networkId == null) {
            return null;
        }
        for (Network network : networkList) {
            if (network.getNetworkId().equals(networkId)) {
                return network;
            }
        }
        return null;
    }

    public boolean removeNetwork(Network network) {
        return networkList.remove(network);
    }

    /**
     * Checks EVERY account directory in the system: system admins -> each
     * enterprise's admins -> each organization's staff. Returns true only if
     * nobody is using this username yet.
     */
    public boolean isUsernameAvailable(String username) {
        if (username == null) {
            return false;
        }
        // 1. System admin accounts
        if (userAccountDirectory.findByUsername(username) != null) {
            return false;
        }
        // 2. Walk down: network -> enterprise -> organization
        for (Network network : networkList) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                if (enterprise.getUserAccountDirectory().findByUsername(username) != null) {
                    return false;
                }
                for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    if (organization.getUserAccountDirectory().findByUsername(username) != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // ----- Login -----
    /**
     * Login for the whole system. Looks in every account directory (same order
     * as isUsernameAvailable) and returns the account whose username AND
     * password match, or null if there is none.
     */
    public UserAccount authenticateUser(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        // 1. System admin accounts
        UserAccount account = userAccountDirectory.authenticateUser(username, password);
        if (account != null) {
            return account;
        }
        // 2. Walk down: network -> enterprise -> organization
        for (Network network : networkList) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                account = enterprise.getUserAccountDirectory().authenticateUser(username, password);
                if (account != null) {
                    return account;
                }
                for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    account = organization.getUserAccountDirectory().authenticateUser(username, password);
                    if (account != null) {
                        return account;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Which enterprise does this account belong to? Enterprise admins are in
     * the enterprise's own directory, staff are in one of its organizations.
     * System admins: null.
     */
    public Enterprise findEnterpriseOf(UserAccount account) {
        if (account == null) {
            return null;
        }
        for (Network network : networkList) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                if (enterprise.getUserAccountDirectory().getUserAccountList().contains(account)) {
                    return enterprise;
                }
                for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    if (organization.getUserAccountDirectory().getUserAccountList().contains(account)) {
                        return enterprise;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Which network is this enterprise in? Returns null if it is in none.
     * The work areas use it to reach the network's purchase orders.
     */
    public Network findNetworkOf(Enterprise enterprise) {
        if (enterprise == null) {
            return null;
        }
        for (Network network : networkList) {
            if (network.getEnterpriseDirectory().getEnterpriseList().contains(enterprise)) {
                return network;
            }
        }
        return null;
    }

    /**
     * Which organization does this account belong to? Only staff accounts have
     * one. System and enterprise admins: null.
     */
    public Organization findOrganizationOf(UserAccount account) {
        if (account == null) {
            return null;
        }
        for (Network network : networkList) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    if (organization.getUserAccountDirectory().getUserAccountList().contains(account)) {
                        return organization;
                    }
                }
            }
        }
        return null;
    }

    // ----- Getters -----
    public ArrayList<Network> getNetworkList() {
        return networkList;
    }

    public PersonDirectory getPersonDirectory() {
        return personDirectory;
    }

    public UserAccountDirectory getUserAccountDirectory() {
        return userAccountDirectory;
    }
}
