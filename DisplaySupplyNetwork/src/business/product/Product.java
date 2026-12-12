package business.product;

import business.enterprise.ManufacturerEnterprise;

/**
 * @author jiahao zeng 
 * One display model that a manufacturer can produce, e.g. a
 * 10.1-inch touch display for a patrol robot. All models and prices are
 * fictional.
 */
public class Product {

    private static int counter = 1;

    private final String productId;
    private final String modelNumber;
    private final String description;
    private final double factoryPrice;   // USD per unit: what the manufacturer charges the importer
    private final double listPrice;      // USD per unit: the importer's normal selling price in the US
    private final ManufacturerEnterprise manufacturer;

    public Product(String modelNumber, String description, double factoryPrice, double listPrice,
            ManufacturerEnterprise manufacturer) {
        this.productId = String.format("PRD%03d", counter++);
        this.modelNumber = modelNumber;
        this.description = description;
        this.factoryPrice = factoryPrice;
        this.listPrice = listPrice;
        this.manufacturer = manufacturer;
    }

    public String getProductId() {
        return productId;
    }

    public String getModelNumber() {
        return modelNumber;
    }

    public String getDescription() {
        return description;
    }

    public double getFactoryPrice() {
        return factoryPrice;
    }

    public double getListPrice() {
        return listPrice;
    }

    public ManufacturerEnterprise getManufacturer() {
        return manufacturer;
    }

    // Shown in a JComboBox, e.g. "CD-101T - 10.1-inch IPS touch display, 1280x800"
    @Override
    public String toString() {
        return modelNumber + " - " + description;
    }
}
