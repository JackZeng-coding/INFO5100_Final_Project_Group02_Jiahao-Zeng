/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.organization;

import java.util.ArrayList;

/**
 *
 * @author jiahao zeng 
 * Hold and manage the organizations of one enterprise.
 */
public class OrganizationDirectory {

    private final ArrayList<Organization> organizationList;

    public OrganizationDirectory() {
        organizationList = new ArrayList<>();
    }

    public ArrayList<Organization> getOrganizationList() {
        return organizationList;
    }

    /**
     * Creates the right subclass for the given type. Returns null if type is
     * null.
     */
    public Organization createOrganization(Organization.OrganizationType type, String name) {
        if (type == null) {
            return null;
        }
        Organization organization;
        switch (type) {
            case SALES:
                organization = new SalesOrganization(name);
                break;
            case LOGISTICS:
                organization = new LogisticsOrganization(name);
                break;
            case PRODUCTION:
                organization = new ProductionOrganization(name);
                break;
            default:
                return null;
        }
        organizationList.add(organization);
        return organization;
    }

    public Organization findById(String organizationId) {
        if (organizationId == null) {
            return null;
        }
        for (Organization organization : organizationList) {
            if (organization.getOrganizationId().equals(organizationId)) {
                return organization;
            }
        }
        return null;
    }

    /**
     * Returns the first organization of the given type, or null. Used later to
     * route work requests (e.g. Sales -> Logistics).
     */
    public Organization findByType(Organization.OrganizationType type) {
        for (Organization organization : organizationList) {
            if (organization.getOrganizationType() == type) {
                return organization;
            }
        }
        return null;
    }

    /**
     * Finds an organization by name (case-insensitive). Returns null if not
     * found.
     */
    public Organization findByName(String name) {
        if (name == null) {
            return null;
        }
        for (Organization organization : organizationList) {
            if (name.trim().equalsIgnoreCase(organization.getName())) {
                return organization;
            }
        }
        return null;
    }

    public boolean removeOrganization(Organization organization) {
        return organizationList.remove(organization);
    }
}
