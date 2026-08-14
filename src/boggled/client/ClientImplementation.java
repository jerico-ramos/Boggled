package boggled.client;

import boggled.client.app.ClientAppPOA;

import javax.swing.*;

public class ClientImplementation extends ClientAppPOA {
    @Override
    public void sendLetters(String letters) {
        Client.startRound(letters);
    }

    @Override
    public void invalidGame() {
        Client.invalidGame();
    }

    @Override
    public void sendRoundScore(int score, String winner, boolean isGameEnd) {
        Client.showRoundScore(score, winner, isGameEnd);
    }

    @Override
    public void sendGameRankings(String[] usernames, int[] scores) {
        Client.showGameResult(usernames, scores);
    }

    @Override
    public void sendGameWinner(String username, int score) {
        Client.showGameWinner(username, score);
    }

    @Override
    public boolean login(String username, String password) {
        return false;
    }

    @Override
    public void waitPlayers(int timeout) {
        System.out.println("hello");
    }

    @Override
    public void joinGame(int game_id) {

    }

    @Override
    public boolean submitWord(String word) {
        return false;
    }

    @Override
    public void banPlayer() {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null, "You have been banned. Logging you out...", "Error", JOptionPane.ERROR_MESSAGE);
            Client.logout();
            System.exit(0);
        });

    }

}