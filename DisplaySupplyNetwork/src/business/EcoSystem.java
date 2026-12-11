/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business;

import business.enterprise.Enterprise;
import business.network.Network;
import business.organization.Organization;
import business.person.PersonDirectory;
import business.useraccount.UserAccountDirectory;
import java.util.ArrayList;

/**
 *
 * @author jiahao zeng
 * Root object of the whole system. Everything (networks,
 * enterprises, organizations, accounts) can be reached from here. It also holds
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
