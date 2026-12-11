/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.network;

import business.enterprise.EnterpriseDirectory;

/**
 *
 * @author jiahao zeng
 * A collaboration network that connects enterprises across countries.
 */
public class Network {

    private static int counter = 1;

    private final String networkId;
    private String name;
    private final EnterpriseDirectory enterpriseDirectory;

    public Network(String name) {
        this.networkId = String.format("NET%03d", counter++);
        this.name = name;
        this.enterpriseDirectory = new EnterpriseDirectory();
    }

    public String getNetworkId() {
        return networkId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EnterpriseDirectory getEnterpriseDirectory() {
        return enterpriseDirectory;
    }

    @Override
    public String toString() {
        return name;
    }
}