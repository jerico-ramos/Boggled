package boggled.server.models.tables;

import boggled.server.models.tables.game.Game;
import boggled.server.models.tables.leaderboard.Leaderboard;
import boggled.server.models.tables.player.Player;

import javax.swing.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("all")
public class BoggledDB {
	private static Connection connection;

	public BoggledDB() {

	}

	// Server Connection
	public static void setConnection() {
		String URL = "jdbc:mysql://localhost:3306/boggled";
		String USER = "root";
		String PASSWORD = "";

		try {
			connection = DriverManager.getConnection(URL, USER, PASSWORD);
			System.out.println("Successful connection to database.");
		} catch (SQLException e) {
			System.err.println("Boggled Database connection failed");
			e.printStackTrace();
		}
	} // end of setConnection method

	public static ArrayList<Player> getPlayers() throws Exception {
		ArrayList<Player> players = new ArrayList<>();
		String query = "SELECT * FROM player ORDER BY player_id";

		try (Statement stmt = connection.createStatement();
			 ResultSet rs = stmt.executeQuery(query)) {
			while (rs.next()) {
				Player p = new Player(
						rs.getInt("player_id"),
						rs.getString("username"),
						rs.getString("password"),
						rs.getString("status"),
						rs.getBoolean("isBanned"),
						rs.getInt("numOfWins"));
				players.add(p);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw e;
		}
		return players;
	} // end of getPlayers method

	public static boolean registerPlayer(Player player) {
		String query = "INSERT INTO player(username, password, status) VALUES (?, ?, 'offline')";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, player.username);
			ps.setString(2, player.password);
			ps.execute();
			System.out.println("A new player has registered. Username: " + player.username);
		} catch (SQLException e) {
			// Check if the exception is due to a duplicate entry violation
			if (e.getSQLState().equals("23000")) {

			} else {
				JOptionPane.showMessageDialog(
						null,
						"An error occurred while registering the player. Please try again later.",
						"Failed",
						JOptionPane.ERROR_MESSAGE);
				e.printStackTrace();
				System.out.println("An error occurred while registering the player: " + player.username);
			}
			return false;
		}
		return true;
	} // end of registerPlayer method


	public static void updatePlayer(Player player) {
		String query = "UPDATE player SET username = ? , password = ? , status = ? WHERE player_id = ?";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, player.username);
			ps.setString(2, player.password);
			ps.setString(3, player.status);
			ps.setInt(4, player.playerId);
			ps.executeUpdate();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(
					null,
					"Could not update Player",
					"Failed",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	} // end of updatePlayer method

	 public static boolean isPlayerExists (String username) throws Exception {
		  for (Player p : getPlayers()) {
				if (p.username.equals(username)) {
					 return true;
				}
		  }
		  return false;
	 } // end of isPlayerExists

	public static void banPlayer(Player player) {
		String query = "UPDATE player SET isBanned = TRUE WHERE player_id = ?";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, player.playerId);
			ps.executeUpdate();
		} catch (SQLException e) {
			System.out.println("Could not ban player");
		}
	} // end of banPlayer method


	public static void unbanPlayer(Player player) {
		String query = "UPDATE player SET isBanned = FALSE WHERE player_id = ?";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, player.playerId);
			ps.executeUpdate();
		} catch (SQLException e) {
			System.out.println("Could not unban player");
			e.printStackTrace();
		}
	} // end of banPlayer method

	public static int loginPlayer(String username, String password) {
		String query = "SELECT * FROM player WHERE username = ? AND password = ?";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, username);
			ps.setString(2, password);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					if (rs.getString("status").equals("online")) {
						System.out.println("Login Error: " + username + " is already logged in.");
						return 1;
					} else if (rs.getBoolean("isBanned")) {
						return 3;
					}
					setPlayerOnline(rs.getInt("player_id"));
					return 0; //successful
				} else {
					return 2; // player does not exist
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return -1;
		}
	} // end of loginPlayer method

	 public static void setPlayerOnline(int playerId) {
		  String query = "UPDATE player SET status = 'online' WHERE player_id =?";
		  try (PreparedStatement ps = connection.prepareStatement(query)) {
				ps.setInt(1, playerId);
				ps.executeUpdate();

				// Retrieve the player's name
				String playerNameQuery = "SELECT username FROM player WHERE player_id =?";
				try (PreparedStatement playerNamePs = connection.prepareStatement(playerNameQuery)) {
					 playerNamePs.setInt(1, playerId);
					 try (ResultSet resultSet = playerNamePs.executeQuery()) {
						  if (resultSet.next()) {
								String playerName = resultSet.getString("username");
								System.out.println("Player " + playerId + ", " + playerName + " logged in.");
						  } else {
								System.out.println("Player not found.");
						  }
					 }
				} catch (SQLException e) {
					 e.printStackTrace();
				}
		  } catch (SQLException e) {
				e.printStackTrace();
		  }
	 }

	public static void setPlayerOffline(int playerId) {
		String query = "UPDATE player SET status = 'offline' WHERE player_id = ?";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, playerId);
			ps.executeUpdate();
			System.out.println("Player " + playerId + " logged out.");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static void closeConnection() {
		if (connection != null) {
			try {
				connection.close();
				System.out.println("Connection to database closed.");
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	} // end of closeConnection method

	public static void logoutAllPlayers() {
		String query = "UPDATE player SET status = 'offline'";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.executeUpdate();
			System.out.println("Logged out all players.");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static void deletePlayer(int playerId) {
		 // Delete player data from player table
		 String query = "DELETE FROM player WHERE player_id =?";
		 try (PreparedStatement ps = connection.prepareStatement(query)) {
			  ps.setInt(1, playerId);
			  ps.executeUpdate();
			  System.out.println("Deleted Player " + playerId);
		 } catch (SQLException e) {
			  e.printStackTrace();
		 }

		 // Delete player's leaderboard entries from leaderboard table
		 query = "DELETE FROM leaderboard WHERE player_id =?";
		 try (PreparedStatement ps = connection.prepareStatement(query)) {
			  ps.setInt(1, playerId);
			  ps.executeUpdate();
			  System.out.println("Deleted leaderboard entries for Player " + playerId);
		 } catch (SQLException e) {
			  e.printStackTrace();
		 }

		 // Delete player's participation in games from round table
		 query = "DELETE FROM round WHERE player_id =?";
		 try (PreparedStatement ps = connection.prepareStatement(query)) {
			  ps.setInt(1, playerId);
			  ps.executeUpdate();
			  System.out.println("Deleted player's participation in games");
		 } catch (SQLException e) {
			  e.printStackTrace();
		 }

	}

	public static Leaderboard[] getLeaderboard() {
		ArrayList<Leaderboard> leaderboards = new ArrayList<>();
		String query = "SELECT username, numOfWins, coalesce(longest_word, \"\") FROM player p LEFT JOIN leaderboard l ON p.player_id = l.player_id ORDER BY 2 DESC;";

		try (Statement stmt = connection.createStatement();
			 ResultSet rs = stmt.executeQuery(query)) {
			while (rs.next()) {
				Leaderboard l = new Leaderboard();
				l.username = rs.getString(1);
				l.playerWins = rs.getInt(2);
				l.longestWord = rs.getString(3);
				leaderboards.add(l);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return leaderboards.toArray(new Leaderboard[0]);
	}

	public static Player getPlayerfromId(int id) {
		try {
			for (Player p : getPlayers()) {
				if (p.playerId == id) {
					return p;
				}
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return null;
	}

	public static Game findNewGame(int playerId) {
		String query = "SELECT * FROM game WHERE game_status = ? ORDER BY game_id";
		Game g = new Game();
		g.startTime = "";
		g.endTime = "";
		g.numRounds = 0;
		g.gameStatus = "";
		g.playerWinner = "";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, "FINDING");
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					g.gameId = rs.getInt("game_id");
					g.startTime = DateTimeConverter.timestampToString(rs.getTimestamp("start_time"));
					g.gameStatus = rs.getString("game_status");
					addPlayerToGame(g.gameId, playerId);
                }
                return g;
            }
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return g;
	} // end of BoggledDB class

	private static void addPlayerToGame(int gameId ,int playerId) {
		String query = "INSERT INTO round(player_id, game_id) VALUES (?, ?)";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, playerId);
			ps.setInt(2, gameId);
			ps.execute();
			System.out.println("Player " + playerId + " joined Game " + gameId + ".");
		} catch (SQLException e) {
			System.err.println(e);
		}
	}

	public static void createNewGame() {
		String query = "INSERT INTO game(start_time) VALUES (?)";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
			ps.execute();
			System.out.println("A new game has been created.");
		} catch (SQLException e) {
			System.err.println(e);
		}
	}

	 public static void checkGameStatus(int gameId) {
		  String query = "SELECT COUNT(DISTINCT player_id) FROM round WHERE game_id =?";
		  try (PreparedStatement ps = connection.prepareStatement(query)) {
				ps.setInt(1, gameId);
				try (ResultSet rs = ps.executeQuery()) {
					 if (rs.next()) {
						  int numPlayers = rs.getInt(1);
						  if (numPlayers < 2) {
								updateGameStatus(gameId, "CANCELLED");
								System.out.println("Game " + gameId + " has been cancelled due to insufficient players.");
						  }
					 }
				}
		  } catch (SQLException e) {
				e.printStackTrace();
		  }
	 }

	public static void updateGameStatus(int gameId, String status) {
		String query = "UPDATE game SET game_status = ? WHERE game_id = ?";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, status);
			ps.setInt(2, gameId);
			ps.executeUpdate();
			System.out.println("Set Game " + gameId + " status to " + status + ".");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static ArrayList<Player> getPlayersFromGameId(int gameId) {
		ArrayList<Player> players = new ArrayList<>();
		String query = "SELECT p.player_id FROM round LEFT JOIN player p ON round.player_id = p.player_id WHERE round.game_id = ?;";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, gameId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Player p = new Player();
					p.playerId = rs.getInt(1);
					players.add(p);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return players;
	}

	 public static List<Game> getGames() {
		  ArrayList<Game> games = new ArrayList<>();
		  String query = "SELECT g.game_id, g.start_time, g.end_time, g.game_status, p.username FROM game g LEFT JOIN player p ON g.game_winner = p.player_id ORDER BY g.game_id DESC;";

		  try (PreparedStatement ps = connection.prepareStatement(query)) {
				try (ResultSet rs = ps.executeQuery()) {
					 while (rs.next()) {
						  Game g = new Game();
						  g.gameId = rs.getInt(1);
						  g.startTime = DateTimeConverter.timestampToString(rs.getTimestamp(2));
						  g.endTime = DateTimeConverter.timestampToString(rs.getTimestamp(3));
						  g.gameStatus = rs.getString(4);
						  g.playerWinner = rs.getString(5);
						  games.add(g);
					 }
				}
		  } catch (SQLException e) {
				e.printStackTrace();
		  }

		  return games;
	 }

	 public static void startGame(int gameId) {
		  String query = "SELECT COUNT(DISTINCT player_id) FROM round WHERE game_id =?";
		  try (PreparedStatement ps = connection.prepareStatement(query)) {
				ps.setInt(1, gameId);
				try (ResultSet rs = ps.executeQuery()) {
					 if (rs.next()) {
						  int numPlayers = rs.getInt(1);
						  if (numPlayers >= 2) {
								String updateQuery = "UPDATE game SET game_status =?, num_rounds = num_rounds + 1 WHERE game_id =?";
								try (PreparedStatement updatePs = connection.prepareStatement(updateQuery)) {
									 updatePs.setString(1, "ACTIVE");
									 updatePs.setInt(2, gameId);
									 updatePs.executeUpdate();
									 System.out.println("Game " + gameId + " has started.");
								}
						  } else {
								System.out.println("Not enough players to start the game.");
						  }
					 }
				}
		  } catch (SQLException e) {
				e.printStackTrace();
		  }
	 }

	public static boolean addWord(int gameId, int playerId, String word) {
		String query = "INSERT INTO word(game_id, round_number, player_id, word, score) VALUES (?, ?, ?, ?, ?)";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, gameId);
			ps.setInt(2, getCurrentRoundFromGameId(gameId));
			ps.setInt(3, playerId);
			ps.setString(4, word);
			ps.setInt(5, word.length());
			ps.execute();
			return true;
		} catch (SQLIntegrityConstraintViolationException e) {
			return false;
		}catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	private static int getCurrentRoundFromGameId(int gameId) {
		String query = "SELECT num_rounds FROM game WHERE game_id = ?";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, gameId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return 0;
	}

	public static ArrayList<ArrayList<Integer>> getRoundScore(int gameId) {
		// Backup query: returns scores of players who were able to submit a word
		// String query = "SELECT player_id, SUM(score) FROM word WHERE game_id = ? and round_number = (SELECT num_rounds FROM game WHERE game_id = ?) GROUP BY player_id ORDER BY 2 DESC";
		String query = "SELECT r.player_id, COALESCE(SUM(score) , 0) FROM boggled.round r LEFT JOIN boggled.word w ON r.player_id = w.player_id AND r.game_id = w.game_id AND round_number = (SELECT num_rounds FROM boggled.game WHERE game_id = ?) WHERE r.game_id = ? GROUP BY r.player_id ORDER BY 2 DESC";

		ArrayList<ArrayList<Integer>> scores = new ArrayList<>();
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, gameId);
			ps.setInt(2, gameId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					ArrayList<Integer> s = new ArrayList<>();
					s.add(rs.getInt(1));
					s.add(rs.getInt(2));
					scores.add(s);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return scores;
	}

	public static void setRoundWinner(int gameId, int playerId) {
		String query = "UPDATE round SET round_wins = round_wins + 1 WHERE game_id = ? AND player_id = ?";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, gameId);
			ps.setInt(2, playerId);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static int checkGameWinner(int gameId) {
		String query = "SELECT player_id FROM round WHERE game_id = ? AND round_wins >= 3;";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, gameId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return 0; // no winner

	}

	public static int getGameScore(int gameId, int playerId) {
		String query = "SELECT SUM(score) FROM word WHERE game_id = ? AND player_id = ?;";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, gameId);
			ps.setInt(2, playerId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return 0;
	}


	public static void increaseNumOfWins(int gameWinner) {
		String query = "UPDATE player SET numOfWins = numOfWins + 1 WHERE player_id = ?";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, gameWinner);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static void updateLeaderboards(int playerId) {
		String query = "INSERT INTO leaderboard (player_id, longest_word) Select player_id, word FROM word WHERE player_id = ? ORDER BY LENGTH(word) DESC LIMIT 1 ON DUPLICATE KEY UPDATE longest_word = VALUES(longest_word);";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, playerId);
			ps.executeUpdate();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(
					null,
					"Could not update Player",
					"Failed",
					JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}

	public static void updateGameWinner(int gameId, int playerWinner) {
		String query = "UPDATE game SET game_winner = ?, end_time = ? WHERE game_id = ?";
		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, playerWinner);
			ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
			ps.setInt(3, gameId);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}

	}

	static class DateTimeConverter {
		public static String timestampToString(Timestamp timestamp) {
			if (timestamp != null) {
				String format = "yyyy-MM-dd HH:mm:ss";
				SimpleDateFormat dateFormat = new SimpleDateFormat(format);
				return dateFormat.format(timestamp);
			}
			return "";
		}
	}


}

