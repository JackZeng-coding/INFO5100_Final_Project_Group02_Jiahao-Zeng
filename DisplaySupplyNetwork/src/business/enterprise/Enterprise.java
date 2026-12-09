/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.enterprise;

import business.organization.Organization;
import business.organization.OrganizationDirectory;
import business.person.PersonDirectory;
import business.useraccount.UserAccountDirectory;
import java.util.ArrayList;

/**
 *
 * @author jiahao zeng
 * Abstract parent of every enterprise in the network.
 * An enterprise owns its organizations, plus its own people/accounts for
 * Enterprise Admins.
 */
public abstract class Enterprise {

    public enum EnterpriseType {
        IMPORTER("Importer / Brand Owner"),
        MANUFACTURER("Manufacturer");

        private final String displayName;

        EnterpriseType(String displayName) {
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

    private final String enterpriseId;
    private String name;
    private String country;
    private final OrganizationDirectory organizationDirectory;
    private final PersonDirectory personDirectory;           // enterprise admins (people)
    private final UserAccountDirectory userAccountDirectory; // enterprise admins (accounts)

    public Enterprise(String name, String country) {
        this.enterpriseId = String.format("ENT%03d", counter++);
        this.name = name;
        this.country = country;
        this.organizationDirectory = new OrganizationDirectory();
        this.personDirectory = new PersonDirectory();
        this.userAccountDirectory = new UserAccountDirectory();
    }

    public abstract EnterpriseType getEnterpriseType();

    /**
     * Which organization types this enterprise is allowed to have.
     */
    public abstract ArrayList<Organization.OrganizationType> getSupportedOrganizationTypes();

    public boolean supportsOrganizationType(Organization.OrganizationType type) {
        return type != null && getSupportedOrganizationTypes().contains(type);
    }

    /**
     * Creates an organization only if this enterprise supports that type.
     * Returns null otherwise.
     */
    public Organization createOrganization(Organization.OrganizationType type, String name) {
        if (!supportsOrganizationType(type)) {
            return null;
        }
        return organizationDirectory.createOrganization(type, name);
    }

    // ----- Getters / Setters -----
    public String getEnterpriseId() {
        return enterpriseId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public OrganizationDirectory getOrganizationDirectory() {
        return organizationDirectory;
    }

    public PersonDirectory getPersonDirectory() {
        return personDirectory;
    }

    public UserAccountDirectory getUserAccountDirectory() {
        return userAccountDirectory;
    }

    @Override
    public String toString() {
        return name;
    }
}
