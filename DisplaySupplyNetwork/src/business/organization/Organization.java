/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.organization;

import business.useraccount.UserAccountDirectory;
import business.person.PersonDirectory;
import business.role.Role;
import business.workqueue.WorkQueue;
import java.util.ArrayList;

/**
 *
 * @author jiahao zeng 
 * Abstract parent of every organization (department) inside an enterprise.
 * Each organization has its own people, its own user accounts,
 * and a fixed list of roles it supports.
 */
public abstract class Organization {

    public enum OrganizationType {
        SALES("Sales"),
        LOGISTICS("Logistics"),
        PRODUCTION("Production");

        private final String displayName;

        OrganizationType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private static int counter = 1;

    private final String organizationId;
    private String name;
    private final PersonDirectory personDirectory;
    private final UserAccountDirectory userAccountDirectory;
    private final WorkQueue workQueue;   // requests this organization must handle

    public Organization(String name) {
        this.organizationId = String.format("ORG%03d", counter++);
        this.name = name;
        this.personDirectory = new PersonDirectory();
        this.userAccountDirectory = new UserAccountDirectory();
        this.workQueue = new WorkQueue();
    }

    /**
     * Each subclass says which type it is.
     */
    public abstract OrganizationType getOrganizationType();

    /**
     * Each subclass says which roles can work in it.
     */
    public abstract ArrayList<Role.RoleType> getSupportedRoles();

    public boolean supportsRole(Role.RoleType roleType) {
        return roleType != null && getSupportedRoles().contains(roleType);
    }

    // ----- Getters / Setters -----
    public String getOrganizationId() {
        return organizationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PersonDirectory getPersonDirectory() {
        return personDirectory;
    }

    public UserAccountDirectory getUserAccountDirectory() {
        return userAccountDirectory;
    }

    public WorkQueue getWorkQueue() {
        return workQueue;
    }

    @Override
    public String toString() {
        return name;
    }
}
