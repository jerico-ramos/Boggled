package boggled.server;

import boggled.client.app.ClientApp;
import boggled.server.app.ServerAppPOA;
import boggled.server.models.tables.BoggledDB;
import boggled.server.models.tables.game.Game;
import boggled.server.models.tables.leaderboard.Leaderboard;
import boggled.server.models.tables.player.Player;
import boggled.server.views.ServerManageView;

import javax.swing.*;
import java.util.*;
import java.util.stream.Collectors;

public class ServerImplementation extends ServerAppPOA {

	private static HashMap<Integer, ClientApp> callbacks = new HashMap<>();
	public static int waitingTime = 20;
	public static int roundDuration = 60;
	private static int NUM_LETTERS = 20;
	private static ServerImplementation instance;

	public ServerImplementation() {}
	public static ServerImplementation getInstance() {
		 if (instance == null) {
			  instance = new ServerImplementation();
		 }
		 return instance;
	}
	@Override
	public Leaderboard[] getLeaderboards() {

		return BoggledDB.getLeaderboard();
	}

	@Override
	public int login(String username, String password) {
		return BoggledDB.loginPlayer(username, password);

	}

	@Override
	public boolean register(String username, String password) {
		Player newPlayer = new Player();
		newPlayer.username = username;
		newPlayer.password = password;
		boolean res = BoggledDB.registerPlayer(newPlayer);
		ServerManageView.updatePlayerTable();
		return res;

	}

	 public boolean isPlayerExists(String username) throws Exception {
		  return BoggledDB.isPlayerExists(username);
	 }

	 public boolean addPlayer(String username, String password) {
		  Player player = new Player(0, username, password, "offline", false, 0);
		  boolean res = BoggledDB.registerPlayer(player);
		  SwingUtilities.invokeLater(() -> ServerManageView.updatePlayerTable());
		  return res;
	 }

	@Override
	public int registerCallback(ClientApp callback, String username) {
		try {
			for (Player p : BoggledDB.getPlayers()) {
				if (p.username.equals(username)) {
					callbacks.put(p.playerId, callback);
					ServerManageView.updatePlayerTable();
					return p.playerId;
				}
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return 0;
	}

	@Override
	public void logout(int player_id) {
		callbacks.remove(player_id);
		BoggledDB.setPlayerOffline(player_id);
		ServerManageView.updatePlayerTable();
	}

	@Override
	public int[] getTimeSettings() {
		return new int[]{waitingTime, roundDuration};
	}


	@Override
	public Game createGame(int player_id) {
		BoggledDB.createNewGame();
		ServerManageView.updateGameTable();
		return BoggledDB.findNewGame(player_id);
	}

	@Override
	public void startGame(int gameId) {
		if (sendLettersToPlayers(gameId)) {
			BoggledDB.startGame(gameId);
		} else {
			BoggledDB.updateGameStatus(gameId, "CANCELLED");
		}
		ServerManageView.updateGameTable();
	}

	private boolean sendLettersToPlayers(int gameId) {
		ArrayList<Player> players = BoggledDB.getPlayersFromGameId(gameId);
		if (players.size() < 2) {
			callbacks.get(players.get(0).playerId).invalidGame();
			return false;
		}
		String letters = generateLetters();
		for (Player p: players) {
			ClientApp callback = callbacks.get(p.playerId);
			if (callback != null) {
				callback.sendLetters(letters);
			}
		}
		return true;
	}

	private String generateLetters() {
		Random random = new Random();
		StringBuilder letters = new StringBuilder();
		String vowels = "aeiou";
		String consonants = "bcdfghjklmnpqrstvwxyz";

		// Generate 7 vowels
		for (int i = 0; i < 7; i++) {
			char vowel = vowels.charAt(random.nextInt(vowels.length()));
			letters.append(vowel);
		}

		// Generate 13 consonants
		for (int i = 0; i < 13; i++) {
			char consonant = consonants.charAt(random.nextInt(consonants.length()));
			letters.append(consonant);
		}

		// Shuffle the letters to randomize the order
		List<Character> letterList = letters.chars().mapToObj(c -> (char) c).collect(Collectors.toList());
		Collections.shuffle(letterList);

		// Convert the shuffled list back to a string
		StringBuilder shuffledLetters = new StringBuilder();
		for (char c : letterList) {
			shuffledLetters.append(c);
		}

		return shuffledLetters.toString();
	}

	@Override
	public Game findGame(int player_id) {
		return BoggledDB.findNewGame(player_id);
	}

	@Override
	public void endGame(int gameId) {
		ArrayList<Player> players = BoggledDB.getPlayersFromGameId(gameId);

		int playerWinner = BoggledDB.checkGameWinner(gameId);
		String uname = BoggledDB.getPlayerfromId(playerWinner).username;
		int score = BoggledDB.getGameScore(gameId, playerWinner);

		for (Player p: players) {
//			callbacks.get(p.playerId).sendGameRankings(usernames, scores);
			BoggledDB.updateLeaderboards(p.playerId);
			callbacks.get(p.playerId).sendGameWinner(uname, score);
		}

		System.out.println(uname + " won Game" + gameId);
		BoggledDB.updateGameStatus(gameId, "FINISHED");
		BoggledDB.updateGameWinner(gameId, playerWinner);
		ServerManageView.updateGameTable();
	}

	 @Override
	 public void stopGame(int gameId) {
		  ArrayList<Player> players = BoggledDB.getPlayersFromGameId(gameId);

		  if (players.size() < 2) {
				BoggledDB.updateGameStatus(gameId, "CANCELLED");
				System.out.println("Game " + gameId + " has been stopped due to less than 2 players.");
				if (players.size() < 2) {
					 callbacks.get(players.get(0).playerId).invalidGame();
				}
				String letters = generateLetters();
				for (Player p: players) {
					 ClientApp callback = callbacks.get(p.playerId);
					 if (callback != null) {
						  callback.sendLetters(letters);
					 }
				}
		  } else {
				for (Player p : players) {
					 if (p.isBanned) {
						  BoggledDB.updateGameStatus(gameId, "CANCELLED");
						  callbacks.get(players.get(0).playerId).invalidGame();
						  System.out.println("Game " + gameId + " has been stopped due to a banned player.");
						  logout(p.playerId);
						  return;
					 }
				}

				boolean isAnyPlayerPlaying = false;
				for (Player p : players) {
					 if (p.status.equals("online")) {
						  isAnyPlayerPlaying = true;
						  break;
					 }
				}

				if (!isAnyPlayerPlaying) {
					 BoggledDB.updateGameStatus(gameId, "CANCELLED");
					 System.out.println("Game " + gameId + " has been stopped due to no players playing.");
					 callbacks.get(players.get(0).playerId).invalidGame();
				}
		  }
	 }

	@Override
	public boolean validateWord(int game_id, int player_id, String word) {
		return BoggledDB.addWord(game_id, player_id, word);
	}


	@Override
	public void getRoundScore(int game_id) {
		ArrayList<ArrayList<Integer>> scores = BoggledDB.getRoundScore(game_id);
		String winner = "No one";
		int s1 = scores.get(0).get(1);
		int s2 = scores.get(1).get(1);
		int gameWinner = 0; //player id winner if game end
		if (s1 > s2) { //someone won
			winner = Objects.requireNonNull(BoggledDB.getPlayerfromId(scores.get(0).get(0))).username;
			BoggledDB.setRoundWinner(game_id, scores.get(0).get(0));
			gameWinner = BoggledDB.checkGameWinner(game_id);
			if (gameWinner != 0) {
				//increase num of wins in Player table
				BoggledDB.increaseNumOfWins(gameWinner);
			}
		}

		for (ArrayList<Integer> s : scores) {
			callbacks.get(s.get(0)).sendRoundScore(s.get(1), winner, gameWinner != 0);
		}
	}

	@Override
	public void startRound() {

	}

	@Override
	public void endRound() {

	}

	@Override
	public int editRoundDuration(int roundDuration) {
		return 0;
	}

	@Override
	public int editWaitingTime(int waitingTime) {
		return 0;
	}

	@Override
	public int editMaxPlayers(int numPlayers) {
		return 0;
	}

	public static void notifyBannedPlayer(int playerId) {
		if (callbacks.containsKey(playerId)) {
			callbacks.get(playerId).banPlayer();
		}
	}

}
