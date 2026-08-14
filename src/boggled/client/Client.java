package boggled.client;

import boggled.client.app.ClientApp;
import boggled.client.app.ClientAppHelper;
import boggled.client.views.*;
import boggled.server.app.ServerApp;
import boggled.server.app.ServerAppHelper;

import boggled.server.models.tables.game.Game;
import boggled.server.models.tables.leaderboard.Leaderboard;
import org.omg.CORBA.ORB;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;

import javax.swing.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;

public class Client {
    static ServerApp servant;
    static int playerId;
    private static String playerUsername;
    private static ORB orb;
    public static Game currentGame;
    public static InGameView gameView;
    public static boolean isGameMaster = false;
    public static int gameDuration;

     public static void main(String[] args) {
        while (true) {
            try {
                Properties props = new Properties();
                props.load(Files.newInputStream(Paths.get("src/boggled/client/config.properties")));

                String serverIP = props.getProperty("server.ip");
                String serverPort = props.getProperty("server.port");

                // Initialize ORB with server IP and port
                props.put("org.omg.CORBA.ORBInitialHost", serverIP);
                props.put("org.omg.CORBA.ORBInitialPort", serverPort);
                orb = ORB.init(args, props);

                org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
                NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);
                String name = "Boggled";
                servant = ServerAppHelper.narrow(ncRef.resolve_str(name));

                new PlayerLoginView();
                break;
            } catch (org.omg.CORBA.ORBPackage.InvalidName e) {
                JOptionPane.showMessageDialog(null, "Invalid CORBA name service. Please check the server settings.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (org.omg.CORBA.COMM_FAILURE e) {
                JOptionPane.showMessageDialog(null, "Failed to connect to the server. Please check the IP address and port.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (org.omg.CosNaming.NamingContextPackage.NotFound e) {
                JOptionPane.showMessageDialog(null, "The game server is offline. Please try again later.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                System.err.println("An error occurred during communication with the server.");
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "An unexpected error occurred. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static int login(String username, String password) {
        int res = -1;
        try {
            res = servant.login(username, password);
            if (res == 0) {
                playerId = servant.registerCallback(createCallback(), username);
                playerUsername = username;
            }
        } catch (Exception e) {
            if (e instanceof org.omg.CORBA.COMM_FAILURE) {
                JOptionPane.showMessageDialog(null,
                                              "The game server is offline. Please try again later.",
                                              "Error",
                                              JOptionPane.ERROR_MESSAGE);
                Client.logout();
                System.exit(0);
            } else {
                throw new RuntimeException(e);
            }
        }
        return res;
    }

    private static ClientApp createCallback() {
        try {
            ClientImplementation callback = new ClientImplementation();

            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(callback);
            ClientApp cref = ClientAppHelper.narrow(ref);
            return cref;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String getPlayerUsername() {
        return playerUsername;
    }

    public static boolean register(String username, String password) {
        try {
            return servant.register(username, password);
        } catch (Exception e) {
            if (e instanceof org.omg.CORBA.COMM_FAILURE) {
                JOptionPane.showMessageDialog(null,
                                              "The game server is offline. Please try again later.",
                                              "Error",
                                              JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            } else {
                throw new RuntimeException(e);
            }
        }
        return false;
    }

    public static void logout() {
        try {
            servant.logout(playerId);
            new PlayerLoginView();
        } catch (Exception e) {
            if (e instanceof org.omg.CORBA.COMM_FAILURE) {
                JOptionPane.showMessageDialog(null,
                                              "The game server is offline. Please try again later.",
                                              "Error",
                                              JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            } else {
                throw new RuntimeException(e);
            }
        }
    }

    public static ArrayList<Leaderboard> getLeaderboards() {
        return new ArrayList<>(Arrays.asList(servant.getLeaderboards()));
    }

    public static void findGame() {
        currentGame = servant.findGame(playerId);
        System.out.println("gameid: " + currentGame.gameId);
    }

    public static int getWaitingTime() {
        if (currentGame.gameId == 0) {
            return -999;
        }
        int[] settings = servant.getTimeSettings();
        int waitingTime = settings[0];
        gameDuration = settings[1];
        long differenceInMillis = new Timestamp(System.currentTimeMillis()).getTime() - Timestamp.valueOf(currentGame.startTime).getTime();
        System.out.println("second diffs: " + (int) differenceInMillis/1000);
        System.out.println("wait time: " + waitingTime);
        return (waitingTime - (int) differenceInMillis/1000);
    }

    public static void createNewGame() {
        currentGame = servant.createGame(playerId);
        System.out.println("new gameid: " + currentGame.gameId);
    }

    public static void startGame() {
        servant.startGame(currentGame.gameId);
    }

    public static void startRound(String letters) {
        if (gameView == null) {
            System.out.println("Starting InGameView");
            gameView = new InGameView();
            gameView.setVisible(true);
        }
        gameView.generateGameBoard(letters);
    }

    public static void invalidGame() {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null,
                                          "No other players joined your game. Please start another game",
                                          "Game Cancelled",
                                          JOptionPane.WARNING_MESSAGE);
            new PlayerMainMenuView(Client.playerUsername);
        });
    }

    public static boolean checkWord(String word) {
        return servant.validateWord(currentGame.gameId, playerId, word);
    }

    public static void calculateScores() {
        servant.getRoundScore(currentGame.gameId);
    }

    public static void showRoundScore(int score, String winner, boolean isGameEnd) {
        gameView.showRoundScore(score, winner.equals(playerUsername) ? "You are " : winner + " is ", isGameEnd);
    }

    public static void getGameRankings() {
        servant.endGame(currentGame.gameId);
    }

    public static void showGameResult(String[] usernames, int[] scores) {
        System.out.println(Arrays.toString(usernames));
        System.out.println(Arrays.toString(scores));
    }

    public static void showGameWinner(String username, int score) {
        SwingUtilities.invokeLater(() -> WinnerView.createAndShowGUI(username, score));
        new PlayerLoaderView();
    }
}
