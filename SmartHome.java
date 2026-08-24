import java.util.ArrayList;
import java.util.List;

class Appliance {
    private final int id;
    private String brand;
    private double powerConsumption;
    private boolean isOn;
    private static int nextId = 1;

    public Appliance(String brand, double powerConsumption) {
        this.id = nextId++;
        this.brand = brand;
        this.powerConsumption = powerConsumption;
        this.isOn = false;
    }

    public int getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        if (brand != null && !brand.isEmpty()) {
            this.brand = brand;
        } else {
            System.out.println("Invalid value. Must be positive.");
        }
    }

    public double getPowerConsumption() {
        return powerConsumption;
    }

    public void setPowerConsumption(double powerConsumption) {
        if (powerConsumption > 0) {
            this.powerConsumption = powerConsumption;
        } else {
            System.out.println("Invalid value. Must be positive.");
        }
    }

    public void turnOn() {
        if (!isOn) {
            isOn = true;
            System.out.println("Turning on " + brand + " appliance (ID: " + id + ")");
        } else {
            System.out.println(brand + " appliance (ID: " + id + ") is already ON");
        }
    }

    public void turnOff() {
        if (isOn) {
            isOn = false;
            System.out.println("Turning off " + brand + " appliance (ID: " + id + ")");
        } else {
            System.out.println(brand + " appliance (ID: " + id + ") is already OFF");
        }
    }

    public boolean isOn() {
        return isOn;
    }
}

class WashingMachine extends Appliance {
    private int drumSize;

    public WashingMachine(String brand, double powerConsumption, int drumSize) {
        super(brand, powerConsumption);
        this.drumSize = drumSize;
    }

    public int getDrumSize() {
        return drumSize;
    }

    public void setDrumSize(int drumSize) {
        if (drumSize > 0) {
            this.drumSize = drumSize;
        } else {
            System.out.println("Invalid value. Must be positive.");
        }
    }

    public void washClothes() {
        if (isOn()) {
            System.out.println("Washing clothes in a " + getBrand() + " washing machine");
        } else {
            System.out.println("Cannot wash clothes. The washing machine is OFF.");
        }
    }
}

class Refrigerator extends Appliance {
    private double temperature;

    public Refrigerator(String brand, double powerConsumption, double temperature) {
        super(brand, powerConsumption);
        this.temperature = temperature;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public void coolItems() {
        if (isOn()) {
            System.out.println("Cooling items in " + getBrand() + " refrigerator at " + temperature + "°C (ID: " + getId() + ")");
        } else {
            System.out.println("Cannot cool items. The refrigerator is OFF.");
        }
    }
}

class SmartWashingMachine extends WashingMachine {
    private boolean hasWiFi;

    public SmartWashingMachine(String brand, double powerConsumption, int drumSize, boolean hasWiFi) {
        super(brand, powerConsumption, drumSize);
        this.hasWiFi = hasWiFi;
    }

    public void connectToWiFi() {
        if (isOn()) {
            System.out.println("Smart Washing Machine (ID: " + getId() + ") connected to WiFi.");
        } else {
            System.out.println("Cannot connect to WiFi. The machine is OFF.");
        }
    }

    public boolean hasWiFi() {
        return hasWiFi;
    }
}

public class SmartHome {
    private String ownerName;
    private List<Appliance> appliances;

    public SmartHome(String ownerName) {
        this.ownerName = ownerName;
        this.appliances = new ArrayList<>();
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        if (ownerName != null && !ownerName.isEmpty()) {
            this.ownerName = ownerName;
        } else {
            System.out.println("Invalid value. Must be positive.");
        }
    }

    public void addAppliance(Appliance appliance) {
        if (appliance != null) {
            appliances.add(appliance);
        }
    }

    public void removeAppliance(Appliance appliance) {
        appliances.remove(appliance);
    }

    public int getTotalAppliancesInHome() {
        return appliances.size();
    }

    public void turnOnAllAppliances() {
        for (Appliance appliance : appliances) {
            appliance.turnOn();
        }
    }

    public void turnOffAllAppliances() {
        for (Appliance appliance : appliances) {
            appliance.turnOff();
        }
    }
}