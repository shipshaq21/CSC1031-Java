import java.util.*;

class CellTower {
    String id;
    double x;
    double y;
    double coverageRadius;
    Set<String> supportedOperators;

    CellTower(String id, double x, double y, double coverageRadius) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.coverageRadius = coverageRadius;
        this.supportedOperators = new HashSet<>();
    }

    boolean isInRange(double clientX, double clientY) {
        double dx = x - clientX;
        double dy = y - clientY;
        return dx * dx + dy * dy <= coverageRadius * coverageRadius;
    }

    double distanceTo(double clientX, double clientY) {
        double dx = x - clientX;
        double dy = y - clientY;
        return Math.sqrt(dx * dx + dy * dy);
    }
}

class Operator {
    String name;
    Set<String> clientNumbers;
    Set<String> towerIds;

    Operator(String name) {
        this.name = name;
        this.clientNumbers = new HashSet<>();
        this.towerIds = new HashSet<>();
    }
}

class Client {
    String phoneNumber;
    double x;
    double y;
    String operatorName;
    String connectedTowerId;

    Client(String phoneNumber, String operatorName, double x, double y) {
        this.phoneNumber = phoneNumber;
        this.operatorName = operatorName;
        this.x = x;
        this.y = y;
        this.connectedTowerId = null;
    }
}

class Network {
    private final Map<String, CellTower> towers = new HashMap<>();
    private final Map<String, Operator> operators = new HashMap<>();
    private final Map<String, Client> clients = new HashMap<>();
    private final Map<String, Integer> towerClientCounts = new HashMap<>();

    public void addOperator(String operatorName) {
        if (operatorName == null || operators.containsKey(operatorName)) {
            return;
        }
        operators.put(operatorName, new Operator(operatorName));
    }

    public void addTower(String towerId, double x, double y, double coverageRadius) {
        if (towerId == null || towers.containsKey(towerId)) {
            return;
        }
        towers.put(towerId, new CellTower(towerId, x, y, coverageRadius));
        towerClientCounts.put(towerId, 0);
    }

    public void registerOperatorTower(String operatorName, String towerId) {
        Operator operator = operators.get(operatorName);
        CellTower tower = towers.get(towerId);

        if (operator == null || tower == null) {
            return;
        }

        operator.towerIds.add(towerId);
        tower.supportedOperators.add(operatorName);

        for (String phoneNumber : operator.clientNumbers) {
            reconnectClient(clients.get(phoneNumber));
        }
    }

    public void addClient(String phoneNumber, String operatorName, double x, double y) {
        if (phoneNumber == null || clients.containsKey(phoneNumber)) {
            return;
        }

        Operator operator = operators.get(operatorName);
        if (operator == null) {
            return;
        }

        Client client = new Client(phoneNumber, operatorName, x, y);
        clients.put(phoneNumber, client);
        operator.clientNumbers.add(phoneNumber);
        reconnectClient(client);
    }

    public void removeClient(String phoneNumber) {
        Client client = clients.get(phoneNumber);
        if (client == null) {
            return;
        }

        disconnectClient(client);

        Operator operator = operators.get(client.operatorName);
        if (operator != null) {
            operator.clientNumbers.remove(phoneNumber);
        }

        clients.remove(phoneNumber);
    }

    public void moveClient(String phoneNumber, double newX, double newY) {
        Client client = clients.get(phoneNumber);
        if (client == null) {
            return;
        }

        client.x = newX;
        client.y = newY;
        reconnectClient(client);
    }

    public void changeOperator(String phoneNumber, String newOperatorName) {
        Client client = clients.get(phoneNumber);
        Operator newOperator = operators.get(newOperatorName);

        if (client == null || newOperator == null) {
            return;
        }

        Operator oldOperator = operators.get(client.operatorName);
        if (oldOperator != null) {
            oldOperator.clientNumbers.remove(phoneNumber);
        }

        client.operatorName = newOperatorName;
        newOperator.clientNumbers.add(phoneNumber);
        reconnectClient(client);
    }

    public void removeTower(String towerId) {
        CellTower tower = towers.get(towerId);
        if (tower == null) {
            return;
        }

        for (Operator operator : operators.values()) {
            operator.towerIds.remove(towerId);
        }

        List<Client> affectedClients = new ArrayList<>();
        for (Client client : clients.values()) {
            if (towerId.equals(client.connectedTowerId)) {
                affectedClients.add(client);
            }
        }

        towers.remove(towerId);
        towerClientCounts.remove(towerId);

        for (Client client : affectedClients) {
            client.connectedTowerId = null;
            reconnectClient(client);
        }
    }

    public int towerClientCount(String towerId) {
        return towerClientCounts.getOrDefault(towerId, 0);
    }

    public int operatorSubscriberCount(String operatorName) {
        Operator operator = operators.get(operatorName);
        return operator == null ? 0 : operator.clientNumbers.size();
    }

    public void printNoSignalCount() {
        List<String> operatorNames = new ArrayList<>(operators.keySet());
        Collections.sort(operatorNames);

        for (String operatorName : operatorNames) {
            int count = 0;
            Operator operator = operators.get(operatorName);

            for (String phoneNumber : operator.clientNumbers) {
                Client client = clients.get(phoneNumber);
                if (client != null && client.connectedTowerId == null) {
                    count++;
                }
            }

            System.out.println(operatorName + ": " + count + " phones without signal.");
        }
    }

    private void reconnectClient(Client client) {
        if (client == null) {
            return;
        }

        String bestTowerId = findBestTower(client);

        if (Objects.equals(client.connectedTowerId, bestTowerId)) {
            return;
        }

        disconnectClient(client);

        if (bestTowerId != null) {
            client.connectedTowerId = bestTowerId;
            towerClientCounts.put(bestTowerId, towerClientCounts.get(bestTowerId) + 1);
        }
    }

    private void disconnectClient(Client client) {
        if (client == null || client.connectedTowerId == null) {
            return;
        }

        String towerId = client.connectedTowerId;
        Integer current = towerClientCounts.get(towerId);
        if (current != null) {
            towerClientCounts.put(towerId, current - 1);
        }
        client.connectedTowerId = null;
    }

    private String findBestTower(Client client) {
        String bestTowerId = null;
        double bestDistance = Double.MAX_VALUE;
        int bestLoad = Integer.MAX_VALUE;

        for (CellTower tower : towers.values()) {
            if (!tower.supportedOperators.contains(client.operatorName)) {
                continue;
            }

            if (!tower.isInRange(client.x, client.y)) {
                continue;
            }

            double distance = tower.distanceTo(client.x, client.y);
            int load = towerClientCounts.getOrDefault(tower.id, 0);

            if (distance < bestDistance) {
                bestDistance = distance;
                bestLoad = load;
                bestTowerId = tower.id;
            } else if (Double.compare(distance, bestDistance) == 0) {
                if (load < bestLoad) {
                    bestLoad = load;
                    bestTowerId = tower.id;
                }
            }
        }

        return bestTowerId;
    }
}

public class NetworkSimulation {
    private static void processCommand(String command, Scanner scanner, Network network) {
        switch (command) {
            case "ADD_OPERATOR":
                network.addOperator(scanner.next());
                break;

            case "ADD_TOWER":
                network.addTower(
                        scanner.next(),
                        scanner.nextDouble(),
                        scanner.nextDouble(),
                        scanner.nextDouble()
                );
                break;

            case "REGISTER_OPERATOR_TOWER":
                network.registerOperatorTower(scanner.next(), scanner.next());
                break;

            case "ADD_CLIENT":
                network.addClient(
                        scanner.next(),
                        scanner.next(),
                        scanner.nextDouble(),
                        scanner.nextDouble()
                );
                break;

            case "REMOVE_CLIENT":
                network.removeClient(scanner.next());
                break;

            case "MOVE_CLIENT":
                network.moveClient(
                        scanner.next(),
                        scanner.nextDouble(),
                        scanner.nextDouble()
                );
                break;

            case "CHANGE_OPERATOR":
                network.changeOperator(scanner.next(), scanner.next());
                break;

            case "REMOVE_TOWER":
                network.removeTower(scanner.next());
                break;

            case "TOWER_CLIENT_COUNT":
                System.out.println(network.towerClientCount(scanner.next()));
                break;

            case "OPERATOR_SUBSCRIBER_COUNT":
                System.out.println(network.operatorSubscriberCount(scanner.next()));
                break;

            case "NO_SIGNAL_COUNT":
                network.printNoSignalCount();
                break;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Network network = new Network();

        if (!scanner.hasNext()) {
            return;
        }

        String firstToken = scanner.next();

        if (firstToken.matches("\\d+")) {
            int commands = Integer.parseInt(firstToken);
            for (int i = 0; i < commands && scanner.hasNext(); i++) {
                String command = scanner.next();
                processCommand(command, scanner, network);
            }
        } else {
            processCommand(firstToken, scanner, network);
            while (scanner.hasNext()) {
                String command = scanner.next();
                processCommand(command, scanner, network);
            }
        }
    }
}