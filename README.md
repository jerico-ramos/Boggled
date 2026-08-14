# 2024-2_9472-finBusRetro_Java
___

Welcome to the BusRetro Finals project repository! 
This repository contains the codebase for our Word Factory Game **"Boggled"**, developed as part of the finals project for IT course 9472 Integrative Technologies.

## System Overview
___

The Word Factory Game **"Boggled"** is designed using the Common Object Request Broker Architecture (CORBA) in Java. It follows the Model-View-Controller (MVC) pattern for efficient and organized development. The system consists of two main modules:

- **Client/Player**: Allows players to log in, start games, submit words, and interact with the game interface.

- **Server/Admin**: Manages game sessions, validates players, handles game logic, and provides administrative functionalities.

## Project Details
___

- **Project Type**: Java-based application using **CORBA** for distributed system communication.

- **Database Processing**: Utilizes **MySQL** database for storing player information, game sessions, and configurations.

## Getting Started
In the command line interface (CLI) issue the commands below:
1. `idlj -fall boggled.idl`
2. `tnameserv -ORBInitialPort [port number]`
3. `start orbd –ORBInitialPort 10050 –ORBInitialHost [localhost]`
4. `start java Server –ORBInitialPort 10050 –ORBInitialHost [localhost]`
5. `start java Client –ORBInitialPort 10050 –ORBInitialHost [localhost]`

### To get started with the project:

1. Clone this repository to your local machine.
2. Set up your Java development environment (JDK 8 or higher) and ensure Maven is installed.
3. Configure and set up the MySQL database according to the provided database schema (`boggled.sql`).
4. Follow the instructions in the `client/` and `server/` directories to set up and run each component.

## Directory Structure
___
- `client/`: Contains the client-side code for players to interact with the game.
- `server/`: Contains the server-side code for game management and administration.

## Testing and Deployment
___
Continuous integration is integrated into this project using GitLab CI/CD. 
Unit tests and integration tests are automatically run to ensure code quality and stability. 
Deployment instructions will be provided in the respective module directories.

## Contributors
___
**Instructor:** Ramel Cabanilla

- ANGWAY, Gerald
- LEDDA, Micko
- RAGOS, Jirah
- RAMOS, Jericho
- TAGORDA, Anthony

## Views / Visuals
___
### Client/Player Interface:
* Login View

  ![login_ui.png](doc/login_ui.png)
* Register View

  ![reg_ui.png](doc/reg_ui.png)
* Loading View
  ![load_ui.png](doc/load_ui.png)
* Main Menu
  ![menu_ui.png](doc/menu_ui.png)
* Lobby View
  ![lobby.png](doc/lobby_ui.png)
* Game View
  ![game_ui.png](doc/game_ui.png)
* Game Winner
  ![game_win.png](doc/game_win.png)

### Server/Admin Interface:
* Admin Dashboard
  ![server_main.png](doc/server_main.png)
* Admin Manage Users Dashboard
  ![manage_users.png](doc/manage_users.png)
* Admin Manage Game Dashboard
  ![manage_game.png](doc/manage_game.png)
* Admin Manage Game Dashboard
  ![manage_game.png](doc/manage_game.png)
* Admin Add Player

  ![server_main.png](doc/add_player.png)
* 
## Project Status
___
Development on this project is **FINISHED**. The team has implemented game features, testing functionalities, and refining user interfaces.
"# Boggled" 
