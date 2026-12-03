[READ_ME.txt](https://github.com/user-attachments/files/35586106/READ_ME.txt)
# Kitchen-Panic-A-Taste-of-Saudi-Arabia
Cooking fever inspired game using foods from Saudi Arabia's most popular dishes
Copy all Java files into kitchenpanicmainpage package. Replace GameEngine.java and ChefSelect.java only; other Java files are additions or identical package-corrected versions from earlier ZIP. Put style.css at resource root. Requires javafx.media. Do not overwrite teammate main page or levels.
Main menu integration: GameEngine.setMainMenuAction(s -> s.setScene(mainMenu)); connect CHEFS, HOW TO PLAY, SETTINGS, PROFILE, LEADERBOARD via new Class().createScene(stage, mainMenu). Start with new Login().createScene(stage, mainMenu). Connect FestivalLevel via level selection; refresh locked buttons on return using LevelProgress.isUnlocked. Music: SoundManager.playMusic("/sounds/music.mp3"); effects paths in engine. Add game-data/ to .gitignore.
Keyboard: Esc pause, C cook, S serve, Delete discard. Customers arrive every five seconds, starting with one. No final artwork/audio included. JavaFX runtime not tested.
