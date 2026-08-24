import java.util.LinkedList;
import java.util.Queue;

class Passenger {
    private String name;
    private String destination;

    public Passenger(String name) {
        this.name = name;
    }

    public void requestRide(String destination, DispatchCenter dispatchCenter) {
        this.destination = destination;
        System.out.println("Passenger " + name + " requested a ride to " + destination + ".");
        dispatchCenter.addPassengerRequest(this);
    }

    public String getName() {
        return name;
    }

    public String getDestination() {
        return destination;
    }
}

class Taxi {
    private String taxiId;
    private boolean available;
    private Passenger assignedPassenger;
    private DispatchCenter dispatchCenter;

    public Taxi(String taxiId) {
        this.taxiId = taxiId;
        this.available = false;
    }

    public void setDispatchCenter(DispatchCenter dispatchCenter) {
        this.dispatchCenter = dispatchCenter;
    }

    public void setAvailable(boolean available) {
        this.available = available;
        if (available) {
            System.out.println("Taxi " + taxiId + " is now available.");
            if (dispatchCenter != null) {
                dispatchCenter.addAvailableTaxi(this);
            }
        }
    }

    public void assignPassenger(Passenger passenger) {
        this.assignedPassenger = passenger;
        this.available = false;
    }

    public void respondToRide(boolean accepted) {
        if (assignedPassenger == null) {
            return;
        }

        if (accepted) {
            System.out.println("Taxi " + taxiId + " accepted the ride to " + assignedPassenger.getDestination() + ".");
            assignedPassenger = null;
        } else {
            Passenger rejectedPassenger = assignedPassenger;
            assignedPassenger = null;

            System.out.println("Taxi " + taxiId + " rejected the ride to " + rejectedPassenger.getDestination() + ". Searching for another taxi...");
            available = true;

            if (dispatchCenter != null) {
                dispatchCenter.requeueTaxiAfterRejection(this, rejectedPassenger);
            }
        }
    }

    public String getTaxiId() {
        return taxiId;
    }
}

class DispatchCenter {
    private Queue<Passenger> passengerQueue = new LinkedList<>();
    private Queue<Taxi> taxiQueue = new LinkedList<>();

    public void registerTaxi(Taxi taxi) {
        taxi.setDispatchCenter(this);
    }

    public void addPassengerRequest(Passenger passenger) {
        passengerQueue.add(passenger);
        assignTaxi();
    }

    public void addAvailableTaxi(Taxi taxi) {
        taxiQueue.add(taxi);
        assignTaxi();
    }

    public void requeueTaxiAfterRejection(Taxi taxi, Passenger passenger) {
        taxiQueue.add(taxi);

        if (!assignSpecificPassenger(passenger)) {
            passengerQueue.add(passenger);
        }
    }

    private void assignTaxi() {
        while (!passengerQueue.isEmpty() && !taxiQueue.isEmpty()) {
            Passenger passenger = passengerQueue.poll();
            Taxi taxi = taxiQueue.poll();

            taxi.assignPassenger(passenger);
            System.out.println("Dispatch assigned Taxi " + taxi.getTaxiId() + " to passenger " + passenger.getName() + ".");
        }
    }

    private boolean assignSpecificPassenger(Passenger passenger) {
        if (taxiQueue.isEmpty()) {
            return false;
        }

        Taxi taxi = taxiQueue.poll();
        taxi.assignPassenger(passenger);
        System.out.println("Dispatch assigned Taxi " + taxi.getTaxiId() + " to passenger " + passenger.getName() + ".");
        return true;
    }
}