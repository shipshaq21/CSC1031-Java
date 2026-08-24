import java.util.ArrayList;
import java.util.List;

interface Player {
    void joinGame();
    void leaveGame();
    void sendMessage(String message);
    void receiveMessage(String message);
    String getPlayerType();
    String getName();
}

abstract class AbstractPlayer implements Player {
    protected String name;
    protected GameLobby lobby;

    public AbstractPlayer(String name, GameLobby lobby) {
        this.name = name;
        this.lobby = lobby;
    }

    @Override
    public void joinGame() {
        lobby.registerPlayer(this);
        System.out.printf("[GameLobby] %s %s has joined the lobby.%n", getPlayerType(), name);
    }

    @Override
    public void leaveGame() {
        System.out.printf("[GameLobby] %s %s has left the lobby.%n", getPlayerType(), name);
        lobby.removePlayer(this);
    }

    @Override
    public void sendMessage(String message) {
        System.out.printf("[%s] sends: \"%s\"%n", name, message);
        System.out.printf("[GameLobby] Message from %s: \"%s\"%n", name, message);
        lobby.sendMessage(message, this);
    }

    @Override
    public void receiveMessage(String message) {
        System.out.printf("[%s] received: \"%s\"%n", name, message);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public abstract String getPlayerType();
}

class HumanPlayer extends AbstractPlayer {
    public HumanPlayer(String name, GameLobby lobby) {
        super(name, lobby);
    }

    @Override
    public String getPlayerType() {
        return "HumanPlayer";
    }
}

class AIPlayer extends AbstractPlayer {
    public AIPlayer(String name, GameLobby lobby) {
        super(name, lobby);
    }

    @Override
    public String getPlayerType() {
        return "AIPlayer";
    }
}

class Spectator extends AbstractPlayer {
    public Spectator(String name, GameLobby lobby) {
        super(name, lobby);
    }

    @Override
    public String getPlayerType() {
        return "Spectator";
    }

    @Override
    public void sendMessage(String message) {
        System.out.println("[GameLobby] Spectators cannot send messages.");
    }
}

public class GameLobby {
    private final List<Player> lobby = new ArrayList<>();

    public void registerPlayer(Player player) {
        lobby.add(player);
    }

    public void removePlayer(Player player) {
        lobby.remove(player);
    }

    public void sendMessage(String message, Player sender) {
        for (Player player : lobby) {
            if (player != sender) {
                player.receiveMessage(message);
            }
        }
    }

    public void startMatch() {
        int playerCount = 0;
        List<String> activePlayers = new ArrayList<>();

        for (Player player : lobby) {
            if (!player.getPlayerType().equals("Spectator")) {
                playerCount++;
                activePlayers.add(player.getName());
            }
        }

        if (playerCount >= 2) {
            System.out.println("[GameLobby] Starting game with players: " +
                    String.join(", ", activePlayers));
        } else {
            System.out.println("[GameLobby] Not enough players to start a match.");
        }
    }
}