package com.corentin.view;

import com.corentin.model.Board;
import com.corentin.model.Board.RevealResult;
import com.corentin.model.Cell;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class DemineurApp extends Application {
  private static final int SONAR_COST = 45;
  private static final int SHIELD_COST = 75;
  /** Rayon du sonar : 2 => zone de 5 x 5 cases */
  private static final int SONAR_RADIUS = 2;
  private static final int SONAR_SIDE = SONAR_RADIUS * 2 + 1;
  /** Secondes d'inactivite avant que la jauge combo commence a se vider */
  private static final double IDLE_BEFORE_DRAIN = 5.0;
  private static final int MAX_PARTICLES = 700;

  private Stage stage;
  private Board board;
  private CellView[][] views;
  private boolean[][] flagRewarded;
  private GridPane boardGrid;
  private StackPane boardHolder;
  private Pane effectsLayer;
  private Label statusLabel;
  private Label mineCounter;
  private Label timerLabel;
  private Label comboValue;
  private Label shieldLabel;
  private ProgressBar comboBar;
  private Button sonarButton;
  private Button shieldButton;
  private ComboBox<String> difficultyBox;
  private Timeline clock;

  private int combo;
  private int shieldCharges;
  private int flagCount;
  private int seconds;
  private boolean started;
  private boolean gameOver;
  private boolean sonarMode;
  private int previewRow = -1;
  private int previewColumn = -1;
  private Difficulty difficulty = Difficulty.NORMAL;

  // Effets dynamiques
  private Pane marksLayer;
  private final List<Particle> particles = new ArrayList<>();
  private AnimationTimer particleTimer;
  private long lastParticleFrame;
  private Timeline comboPulse;
  private DropShadow comboGlow;
  private boolean comboIsFull;
  private boolean draining;
  private long lastActionNanos;
  private int gameId;
  private TranslateTransition activeShake;
  private final Random random = new Random();

  // Construit la fenetre, les minuteries et lance la premiere partie
  @Override
  public void start(Stage stage) {
    this.stage = stage;

    BorderPane root = new BorderPane();
    root.getStyleClass().add("app");
    root.setStyle("-fx-padding: 18;");

    root.setTop(buildHeader());
    root.setCenter(buildBoardArea());
    root.setBottom(buildPowerPanel());

    clock = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
      seconds++;
      updateTimer();
    }));
    clock.setCycleCount(Animation.INDEFINITE);

    // La jauge se vide doucement si on reste inactif trop longtemps
    Timeline drainTicker = new Timeline(new KeyFrame(Duration.millis(250), event -> drainCombo()));
    drainTicker.setCycleCount(Animation.INDEFINITE);
    drainTicker.play();

    // Pulsation lumineuse de la jauge quand elle est pleine
    comboGlow = new DropShadow(0, Color.web("#c77dff"));
    comboGlow.setSpread(0.35);
    comboBar.setEffect(comboGlow);
    comboPulse = new Timeline(
        new KeyFrame(Duration.ZERO,
            new KeyValue(comboGlow.radiusProperty(), 6),
            new KeyValue(comboBar.scaleYProperty(), 1)),
        new KeyFrame(Duration.millis(450),
            new KeyValue(comboGlow.radiusProperty(), 26, Interpolator.EASE_BOTH),
            new KeyValue(comboBar.scaleYProperty(), 1.25, Interpolator.EASE_BOTH)));
    comboPulse.setAutoReverse(true);
    comboPulse.setCycleCount(Animation.INDEFINITE);

    particleTimer = new AnimationTimer() {
      // Appelee a chaque image pour faire bouger les particules
      @Override
      public void handle(long now) {
        updateParticles(now);
      }
    };

    startNewGame();

    Scene scene = new Scene(root);
    scene.getStylesheets().add(getClass().getResource("demineur.css").toExternalForm());
    scene.setOnKeyPressed(e -> {
      if (e.getCode() == KeyCode.ESCAPE) {
        if (sonarMode) {
          cancelSonar();
        } else {
          Platform.exit();
        }
      } else if (e.getCode() == KeyCode.F2) {
        startNewGame();
      }
    });

    stage.setTitle("Demineur - Pouvoirs");
    stage.setScene(scene);
    stage.sizeToScene();
    stage.show();
  }

  // ---------------------------------------------------------------- Interface

  // Construit le haut de la fenetre : titre, compteurs, difficulte et bouton
  private VBox buildHeader() {
    Label title = new Label("DEMI");
    title.getStyleClass().add("title");
    Label titleAccent = new Label("NEUR");
    titleAccent.getStyleClass().add("title-accent");
    HBox titleBox = new HBox(0, title, titleAccent);
    titleBox.setAlignment(Pos.CENTER_LEFT);

    mineCounter = new Label();
    mineCounter.getStyleClass().add("counter");
    HBox minePill = new HBox(8, Icons.mine(30), mineCounter);
    minePill.getStyleClass().add("pill");

    Label timeTag = new Label("TEMPS");
    timeTag.getStyleClass().add("tag");
    timerLabel = new Label("000");
    timerLabel.getStyleClass().addAll("counter", "time");
    HBox timePill = new HBox(8, timeTag, timerLabel);
    timePill.getStyleClass().add("pill");

    difficultyBox = new ComboBox<>();
    difficultyBox.getItems().addAll("Facile", "Normal", "Expert");
    difficultyBox.setValue("Normal");
    difficultyBox.setOnAction(event -> {
      difficulty = switch (difficultyBox.getValue()) {
        case "Facile" -> Difficulty.EASY;
        case "Expert" -> Difficulty.EXPERT;
        default -> Difficulty.NORMAL;
      };
      startNewGame();
    });

    Button newGameButton = new Button("Nouvelle partie");
    newGameButton.getStyleClass().add("primary");
    newGameButton.setOnAction(event -> startNewGame());

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    HBox header = new HBox(12, titleBox, spacer, minePill, timePill, difficultyBox, newGameButton);
    header.setAlignment(Pos.CENTER_LEFT);

    statusLabel = new Label();
    statusLabel.getStyleClass().add("status");
    statusLabel.setMaxWidth(Double.MAX_VALUE);
    statusLabel.setAlignment(Pos.CENTER);

    VBox top = new VBox(14, header, statusLabel);
    top.setStyle("-fx-padding: 0 0 14 0;");
    return top;
  }

  // Construit la zone du plateau avec ses calques d'effets
  private StackPane buildBoardArea() {
    boardGrid = new GridPane();
    boardGrid.getStyleClass().add("board");
    boardGrid.setHgap(3);
    boardGrid.setVgap(3);

    // Calque des traces de sonar : il bouge avec le plateau
    marksLayer = new Pane();
    marksLayer.setManaged(false);
    marksLayer.setMouseTransparent(true);

    StackPane frame = new StackPane(boardGrid, marksLayer);
    frame.getStyleClass().add("board-frame");
    frame.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

    effectsLayer = new Pane();
    effectsLayer.setMouseTransparent(true);

    boardHolder = new StackPane(frame, effectsLayer);
    return boardHolder;
  }

  // Construit le panneau du bas : jauge combo, pouvoirs et aide
  private VBox buildPowerPanel() {
    Label comboTag = new Label("COMBO");
    comboTag.getStyleClass().add("tag");
    comboValue = new Label("0");
    comboValue.setStyle("-fx-text-fill: #d8c8ff; -fx-font-weight: bold; -fx-font-size: 14px;");
    comboBar = new ProgressBar(0);
    comboBar.getStyleClass().add("combo-bar");
    comboBar.setPrefSize(220, 18);
    VBox comboBox = new VBox(4, new HBox(8, comboTag, comboValue), comboBar);

    sonarButton = new Button("SONAR  -" + SONAR_COST);
    sonarButton.getStyleClass().add("power-sonar");
    sonarButton.setOnAction(event -> activateSonar());

    shieldButton = new Button("BOUCLIER  -" + SHIELD_COST);
    shieldButton.getStyleClass().add("power-shield");
    shieldButton.setOnAction(event -> buyShield());

    Label shieldTag = new Label("BOUCLIERS");
    shieldTag.getStyleClass().add("tag");
    shieldLabel = new Label("0");
    shieldLabel.getStyleClass().add("counter");
    shieldLabel.setStyle("-fx-text-fill: #ffd76a;");
    HBox shieldPill = new HBox(8, shieldTag, shieldLabel);
    shieldPill.getStyleClass().add("pill");

    HBox powers = new HBox(14, comboBox, sonarButton, shieldButton, shieldPill);
    powers.setAlignment(Pos.CENTER);
    powers.getStyleClass().add("panel");

    Label hint = new Label("Clic gauche : decouvrir   |   Clic droit : drapeau   |   "
        + "Sonar : compte les mines d'une zone " + SONAR_SIDE + "x" + SONAR_SIDE
        + "   |   F2 : nouvelle partie");
    hint.getStyleClass().add("hint");

    VBox bottom = new VBox(8, powers, hint);
    bottom.setAlignment(Pos.CENTER);
    bottom.setStyle("-fx-padding: 14 0 0 0;");
    return bottom;
  }

  // ---------------------------------------------------------------- Partie

  // Remet tout a zero et cree un nouveau plateau
  private void startNewGame() {
    clock.stop();
    seconds = 0;
    started = false;
    combo = 0;
    shieldCharges = 0;
    flagCount = 0;
    gameOver = false;
    sonarMode = false;
    previewRow = -1;
    gameId++;
    lastActionNanos = System.nanoTime();
    setDraining(false);
    particles.clear();
    marksLayer.getChildren().clear();
    boardGrid.getStyleClass().remove("sonar-armed");
    effectsLayer.getChildren().clear();
    boardGrid.getChildren().clear();
    if (activeShake != null) {
      activeShake.stop();
    }
    boardHolder.setTranslateX(0);

    board = new Board(difficulty.rows, difficulty.columns, difficulty.mines);
    views = new CellView[difficulty.rows][difficulty.columns];
    flagRewarded = new boolean[difficulty.rows][difficulty.columns];

    for (int row = 0; row < board.getRows(); row++) {
      for (int column = 0; column < board.getColumns(); column++) {
        CellView view = new CellView(difficulty.cellSize);
        int r = row;
        int c = column;
        view.setOnMouseClicked(event -> onCellClicked(event, r, c));
        view.setOnMouseEntered(event -> showSonarPreview(r, c));
        view.setOnMouseExited(event -> clearSonarPreview());
        views[row][column] = view;
        boardGrid.add(view, column, row);
      }
    }

    updateTimer();
    updateCombo();
    updateShieldLabel();
    updateMineCounter();
    setStatus("Cliquez sur une case pour commencer", "");

    ensureWindowFits();
  }

  /**
   * Agrandit la fenetre seulement si le plateau ne rentre plus (ex. passage en
   * Expert). Ne la retrecit jamais et ne touche pas a une fenetre maximisee
   */
  private void ensureWindowFits() {
    if (stage == null || !stage.isShowing() || stage.isMaximized() || stage.isFullScreen()) {
      return;
    }
    Scene scene = stage.getScene();
    javafx.scene.Parent root = scene.getRoot();
    root.applyCss();
    double neededWidth = root.prefWidth(-1);
    double neededHeight = root.prefHeight(neededWidth);
    double decorationWidth = stage.getWidth() - scene.getWidth();
    double decorationHeight = stage.getHeight() - scene.getHeight();
    if (scene.getWidth() < neededWidth) {
      stage.setWidth(neededWidth + decorationWidth);
    }
    if (scene.getHeight() < neededHeight) {
      stage.setHeight(neededHeight + decorationHeight);
    }
  }

  // Gere le clic gauche ou droit sur une case
  private void onCellClicked(MouseEvent event, int row, int column) {
    if (gameOver) {
      return;
    }
    if (event.getButton() == MouseButton.SECONDARY) {
      if (sonarMode) {
        cancelSonar();
      } else {
        toggleFlag(row, column);
      }
    } else if (event.getButton() == MouseButton.PRIMARY) {
      if (sonarMode) {
        useSonar(row, column);
      } else {
        reveal(row, column);
      }
    }
  }

  // Decouvre une case et gere le resultat (combo, mine, victoire)
  private void reveal(int row, int column) {
    RevealResult result = board.reveal(row, column);
    if (result == RevealResult.IGNORED) {
      return;
    }
    if (!started) {
      started = true;
      clock.play();
    }
    markAction();

    if (result == RevealResult.MINE) {
      if (shieldCharges > 0) {
        absorbWithShield(row, column);
      } else {
        explode(row, column);
      }
      return;
    }

    boolean cascade = result == RevealResult.CASCADE;
    refreshBoard(row, column, cascade);
    addCombo(cascade ? 18 : 10);
    setStatus(cascade ? "Cascade !  +18 combo" : "Case decouverte  +10 combo", "good");

    if (board.isWon()) {
      win();
    }
  }

  // Utilise un bouclier pour annuler l'explosion d'une mine
  private void absorbWithShield(int row, int column) {
    shieldCharges--;
    updateShieldLabel();
    // La mine est desormais connue : on la marque d'un drapeau
    board.toggleFlag(row, column);
    flagCount++;
    flagRewarded[row][column] = true;
    views[row][column].showFlag(true);
    updateMineCounter();
    glow(views[row][column], "#ffd76a");
    shockwave(row, column, Color.web("#ffd76a"), 3.5);
    spawnSparks(row, column, 26, 1.0, "#ffd76a", "#fff2c2", "#ffb347");
    setStatus("Le bouclier a absorbe l'explosion ! La mine est marquee.", "warn");
  }

  // Pose ou retire un drapeau et met a jour le compteur
  private void toggleFlag(int row, int column) {
    if (!board.toggleFlag(row, column)) {
      return;
    }
    markAction();
    Cell cell = board.getCell(row, column);
    if (cell.isFlagged()) {
      flagCount++;
      views[row][column].showFlag(true);
      if (!flagRewarded[row][column]) {
        flagRewarded[row][column] = true;
        addCombo(3);
      }
    } else {
      flagCount--;
      views[row][column].showHidden();
    }
    updateMineCounter();
  }

  // Affiche les cases nouvellement decouvertes en partant du clic
  private void refreshBoard(int originRow, int originColumn, boolean cascade) {
    List<int[]> revealed = new ArrayList<>();
    for (int row = 0; row < board.getRows(); row++) {
      for (int column = 0; column < board.getColumns(); column++) {
        Cell cell = board.getCell(row, column);
        CellView view = views[row][column];
        if (cell.isRevealed() && !cell.isMine() && view.getState() != CellView.State.NUMBER) {
          double distance = Math.hypot(row - originRow, column - originColumn);
          view.showNumber(cell.getAdjacentMines(), Duration.millis(distance * 22));
          revealed.add(new int[] { row, column, (int) (distance * 22) });
        }
      }
    }

    // Etincelles qui jaillissent des cases decouvertes par la cascade
    if (cascade) {
      int perCell = revealed.size() > 80 ? 1 : revealed.size() > 30 ? 2 : 3;
      for (int[] position : revealed) {
        later(position[2], () -> spawnSparks(position[0], position[1], perCell, 0.55,
            "#9fd8ff", "#ffffff", "#b48cff", "#7ee2a8"));
      }
    } else {
      spawnSparks(originRow, originColumn, 5, 0.4, "#9fd8ff", "#ffffff");
    }
  }

  // Fait perdre la partie et lance l'explosion en chaine
  private void explode(int row, int column) {
    gameOver = true;
    clock.stop();
    sonarMode = false;
    clearSonarPreview();
    board.revealMines();

    views[row][column].showMine(true, Duration.ZERO);
    shockwave(row, column, Color.web("#ff7a45"), 4.5);
    impactWave(row, column, 4.5, 0.35, 0.5, 45, "255,110,60");
    spawnSparks(row, column, 45, 1.6, "#ffd166", "#ff7a45", "#ff4757", "#fff1c1");
    shake(10, 8);

    // Reaction en chaine : chaque mine explose a son tour, de la plus proche a la plus loin
    List<int[]> mines = new ArrayList<>();
    for (int r = 0; r < board.getRows(); r++) {
      for (int c = 0; c < board.getColumns(); c++) {
        if (r == row && c == column) {
          continue;
        }
        Cell cell = board.getCell(r, c);
        double distance = Math.hypot(r - row, c - column);
        if (cell.isMine() && !cell.isFlagged()) {
          mines.add(new int[] { r, c, (int) (250 + distance * 85 + random.nextInt(40)) });
        } else if (!cell.isMine() && cell.isFlagged()) {
          views[r][c].showWrongFlag(Duration.millis(300 + distance * 60));
        }
      }
    }
    mines.sort(Comparator.comparingInt(m -> m[2]));
    for (int[] mine : mines) {
      later(mine[2], () -> chainExplosion(mine[0], mine[1]));
    }

    updateCombo();
    setStatus("BOUM !  Partie perdue apres " + seconds + " s", "lose");
  }

  // Fait exploser une mine pendant la reaction en chaine
  private void chainExplosion(int row, int column) {
    views[row][column].showMine(false, Duration.ZERO);
    shockwave(row, column, Color.web("#ff7a45"), 2.4);
    impactWave(row, column, 1.8, 0.18, 0.3, 40, "255,120,60");
    spawnSparks(row, column, 10, 1.0, "#ffd166", "#ff7a45", "#ff4757");
    shake(4, 4);
  }

  // Termine la partie en victoire avec un feu d'artifice
  private void win() {
    gameOver = true;
    clock.stop();
    for (int row = 0; row < board.getRows(); row++) {
      for (int column = 0; column < board.getColumns(); column++) {
        Cell cell = board.getCell(row, column);
        if (cell.isMine() && !cell.isFlagged()) {
          board.toggleFlag(row, column);
          views[row][column].showFlag(true);
        }
        ScaleTransition pulse = new ScaleTransition(Duration.millis(160), views[row][column]);
        pulse.setToX(1.15);
        pulse.setToY(1.15);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);
        pulse.setDelay(Duration.millis(300 + (row + column) * 30));
        pulse.play();
      }
    }
    flagCount = board.getMineCount();
    updateMineCounter();
    updateCombo();
    // Feu d'artifice d'etincelles sur le plateau
    for (int i = 0; i < 14; i++) {
      int r = random.nextInt(board.getRows());
      int c = random.nextInt(board.getColumns());
      later(250 + i * 140, () -> spawnSparks(r, c, 22, 1.3,
          "#7ee2a8", "#ffd166", "#5ab0ff", "#ff7586", "#c77dff", "#ffffff"));
    }
    setStatus("VICTOIRE en " + seconds + " s !  Combo final : " + combo, "win");
  }

  // ---------------------------------------------------------------- Pouvoirs

  // Arme le sonar si la jauge est assez remplie
  private void activateSonar() {
    if (gameOver || sonarMode) {
      return;
    }
    if (!board.isInitialized()) {
      setStatus("Decouvrez d'abord une case avant d'utiliser le sonar", "warn");
      return;
    }
    if (combo < SONAR_COST) {
      setStatus("Jauge insuffisante pour le sonar", "warn");
      return;
    }
    combo -= SONAR_COST;
    sonarMode = true;
    markAction();
    updateCombo();
    boardGrid.getStyleClass().add("sonar-armed");
    setStatus("Sonar arme : cliquez sur la zone a scanner  (clic droit / Echap pour annuler)", "sonar");
  }

  // Annule le sonar et rend les points de combo
  private void cancelSonar() {
    sonarMode = false;
    combo = Math.min(100, combo + SONAR_COST);
    clearSonarPreview();
    boardGrid.getStyleClass().remove("sonar-armed");
    updateCombo();
    setStatus("Sonar annule", "");
  }

  /**
   * Le sonar ne devoile aucune case : il affiche seulement le nombre de mines
   * cachees dans la zone 5x5. A vous de deduire ou elles sont
   */
  private void useSonar(int centerRow, int centerColumn) {
    sonarMode = false;
    clearSonarPreview();
    boardGrid.getStyleClass().remove("sonar-armed");
    updateCombo();

    int mines = board.countMinesAround(centerRow, centerColumn, SONAR_RADIUS);
    List<CellView> zone = zone(centerRow, centerColumn);
    for (CellView view : zone) {
      view.getStyleClass().add("sonar-zone");
    }
    PauseTransition hold = new PauseTransition(Duration.seconds(3));
    hold.setOnFinished(event -> zone.forEach(v -> v.getStyleClass().remove("sonar-zone")));
    hold.play();

    markAction();
    impactWave(centerRow, centerColumn, SONAR_RADIUS + 2.5, 0.22, 0.45, 55, "55,200,255");
    spawnSparks(centerRow, centerColumn, 30, 1.4, "#37c8ff", "#9fe8ff", "#ffffff");
    shake(4, 4);
    int id = gameId;
    later(2700, () -> addSonarTrace(id, centerRow, centerColumn, mines));

    Color cyan = Color.web("#37c8ff");
    shockwave(centerRow, centerColumn, cyan, SONAR_SIDE * 1.3);
    PauseTransition second = new PauseTransition(Duration.millis(220));
    second.setOnFinished(event -> shockwave(centerRow, centerColumn, cyan, SONAR_SIDE * 1.3));
    second.play();
    showSonarBadge(centerRow, centerColumn, mines);

    String zoneText = " dans la zone " + SONAR_SIDE + "x" + SONAR_SIDE;
    setStatus(mines == 0
        ? "Sonar : aucune mine" + zoneText
        : "Sonar : " + mines + (mines > 1 ? " mines detectees" : " mine detectee") + zoneText,
        "sonar");
  }

  // Surligne la zone que le sonar va scanner sous la souris
  private void showSonarPreview(int row, int column) {
    if (!sonarMode) {
      return;
    }
    clearSonarPreview();
    previewRow = row;
    previewColumn = column;
    for (CellView view : zone(row, column)) {
      view.getStyleClass().add("sonar-preview");
    }
  }

  // Enleve le surlignage de la zone du sonar
  private void clearSonarPreview() {
    if (previewRow < 0) {
      return;
    }
    for (CellView view : zone(previewRow, previewColumn)) {
      view.getStyleClass().remove("sonar-preview");
    }
    previewRow = -1;
  }

  // Renvoie les cases de la zone 5x5 autour d'une case
  private List<CellView> zone(int centerRow, int centerColumn) {
    List<CellView> zone = new ArrayList<>();
    for (int r = Math.max(0, centerRow - SONAR_RADIUS);
        r <= Math.min(board.getRows() - 1, centerRow + SONAR_RADIUS); r++) {
      for (int c = Math.max(0, centerColumn - SONAR_RADIUS);
          c <= Math.min(board.getColumns() - 1, centerColumn + SONAR_RADIUS); c++) {
        zone.add(views[r][c]);
      }
    }
    return zone;
  }

  // Achete une charge de bouclier avec la jauge combo
  private void buyShield() {
    if (gameOver) {
      return;
    }
    if (combo < SHIELD_COST) {
      setStatus("Jauge insuffisante pour le bouclier", "warn");
      return;
    }
    combo -= SHIELD_COST;
    shieldCharges++;
    markAction();
    updateCombo();
    updateShieldLabel();
    setStatus("Bouclier charge : la prochaine mine sera absorbee", "warn");
    bounce(shieldButton);
  }

  // Ajoute des points a la jauge combo (maximum 100)
  private void addCombo(int amount) {
    combo = Math.min(100, combo + amount);
    updateCombo();
  }

  // ---------------------------------------------------------------- Affichage

  // Met a jour la jauge et active ou desactive les boutons de pouvoir
  private void updateCombo() {
    boolean sonarWasReady = !sonarButton.isDisabled();
    boolean shieldWasReady = !shieldButton.isDisabled();
    comboBar.setProgress(combo / 100.0);
    comboValue.setText(combo + " / 100");
    sonarButton.setDisable(gameOver || sonarMode || combo < SONAR_COST);
    shieldButton.setDisable(gameOver || combo < SHIELD_COST);
    // Petit rebond quand un pouvoir devient disponible
    if (!sonarWasReady && !sonarButton.isDisabled()) {
      bounce(sonarButton);
    }
    if (!shieldWasReady && !shieldButton.isDisabled()) {
      bounce(shieldButton);
    }

    boolean full = combo >= 100 && !gameOver;
    if (full && !comboIsFull) {
      comboIsFull = true;
      comboBar.getStyleClass().add("full");
      comboPulse.play();
    } else if (!full && comboIsFull) {
      comboIsFull = false;
      comboBar.getStyleClass().remove("full");
      comboPulse.stop();
      comboGlow.setRadius(0);
      comboBar.setScaleY(1);
    }
  }

  /** Note l'heure de la derniere action du joueur (pour la jauge qui se vide) */
  private void markAction() {
    lastActionNanos = System.nanoTime();
    setDraining(false);
  }

  // Vide la jauge petit a petit si le joueur ne fait rien
  private void drainCombo() {
    if (!started || gameOver || sonarMode || combo == 0) {
      setDraining(false);
      return;
    }
    double idleSeconds = (System.nanoTime() - lastActionNanos) / 1e9;
    if (idleSeconds < IDLE_BEFORE_DRAIN) {
      setDraining(false);
      return;
    }
    if (!draining) {
      setStatus("Vite ! La jauge combo se vide...", "warn");
    }
    setDraining(true);
    combo = Math.max(0, combo - 1);
    updateCombo();
  }

  // Active ou coupe l'affichage de la jauge qui se vide
  private void setDraining(boolean value) {
    if (value == draining) {
      return;
    }
    draining = value;
    if (value) {
      comboBar.getStyleClass().add("draining");
    } else {
      comboBar.getStyleClass().remove("draining");
    }
  }

  // Affiche le nombre de boucliers disponibles
  private void updateShieldLabel() {
    shieldLabel.setText(String.valueOf(shieldCharges));
    bounce(shieldLabel);
  }

  // Affiche le nombre de mines restantes
  private void updateMineCounter() {
    mineCounter.setText(String.format("%03d", board.getMineCount() - flagCount));
  }

  // Affiche le temps ecoule
  private void updateTimer() {
    timerLabel.setText(String.format("%03d", Math.min(999, seconds)));
  }

  // Affiche un message sous le titre avec la bonne couleur
  private void setStatus(String text, String kind) {
    statusLabel.getStyleClass().removeAll("good", "warn", "sonar", "lose", "win");
    if (!kind.isEmpty()) {
      statusLabel.getStyleClass().add(kind);
    }
    statusLabel.setText(text);
    FadeTransition fade = new FadeTransition(Duration.millis(160), statusLabel);
    fade.setFromValue(0.3);
    fade.setToValue(1);
    fade.play();
  }

  // ---------------------------------------------------------------- Effets

  // Renvoie le centre d'une case dans le calque des effets
  private Point2D centerOf(int row, int column) {
    CellView view = views[row][column];
    Bounds bounds = view.localToScene(view.getLayoutBounds());
    return effectsLayer.sceneToLocal(bounds.getCenterX(), bounds.getCenterY());
  }

  /** Une onde circulaire qui part du centre d'une case */
  private void shockwave(int row, int column, Color color, double scale) {
    Point2D center = centerOf(row, column);
    Circle ring = new Circle(center.getX(), center.getY(), difficulty.cellSize * 0.5);
    ring.setFill(color.deriveColor(0, 1, 1, 0.15));
    ring.setStroke(color);
    ring.setStrokeWidth(3);
    effectsLayer.getChildren().add(ring);

    ScaleTransition grow = new ScaleTransition(Duration.millis(750), ring);
    grow.setToX(scale);
    grow.setToY(scale);
    grow.setInterpolator(Interpolator.EASE_OUT);
    FadeTransition fade = new FadeTransition(Duration.millis(750), ring);
    fade.setFromValue(1);
    fade.setToValue(0);
    ParallelTransition wave = new ParallelTransition(grow, fade);
    wave.setOnFinished(event -> effectsLayer.getChildren().remove(ring));
    wave.play();
  }

  /** Pastille qui affiche le resultat du sonar au centre de la zone */
  private void showSonarBadge(int row, int column, int mines) {
    double radius = difficulty.cellSize * 0.55;
    Circle disc = new Circle(radius, Color.web("#0b1a26", 0.92));
    disc.setStroke(Color.web("#37c8ff"));
    disc.setStrokeWidth(3);
    Label count = new Label(String.valueOf(mines));
    count.setStyle("-fx-text-fill: #37c8ff; -fx-font-weight: bold; -fx-font-size: "
        + Math.round(radius * 1.1) + "px;");
    StackPane badge = new StackPane(disc, count);
    badge.setPrefSize(radius * 2, radius * 2);
    badge.setStyle("-fx-effect: dropshadow(gaussian, #37c8ff, 16, 0.3, 0, 0);");

    Point2D center = centerOf(row, column);
    badge.relocate(center.getX() - radius, center.getY() - radius);
    effectsLayer.getChildren().add(badge);

    ScaleTransition appear = new ScaleTransition(Duration.millis(220), badge);
    appear.setFromX(0);
    appear.setFromY(0);
    appear.setToX(1);
    appear.setToY(1);
    appear.setInterpolator(Interpolator.EASE_OUT);
    PauseTransition hold = new PauseTransition(Duration.millis(2400));
    FadeTransition vanish = new FadeTransition(Duration.millis(400), badge);
    vanish.setToValue(0);
    SequentialTransition sequence = new SequentialTransition(appear, hold, vanish);
    sequence.setOnFinished(event -> effectsLayer.getChildren().remove(badge));
    sequence.play();
  }

  /**
   * Onde d'impact ("BOUM") : chaque case est projetee vers l'exterieur puis revient
   * L'impact est maximal au centre et s'affaiblit avec la distance
   *
   * @param maxDistance portee de l'onde, en cases
   * @param pushFactor  distance de projection (fraction de la taille d'une case)
   * @param peakFactor  gonflement maximal de la case centrale
   * @param stagger     retard de propagation, en ms par case
   * @param rgb         couleur de la lueur, ex. "55,200,255"
   */
  private void impactWave(int centerRow, int centerColumn, double maxDistance,
      double pushFactor, double peakFactor, double stagger, String rgb) {
    double push = difficulty.cellSize * pushFactor;

    for (int r = 0; r < board.getRows(); r++) {
      for (int c = 0; c < board.getColumns(); c++) {
        double dx = c - centerColumn;
        double dy = r - centerRow;
        double distance = Math.hypot(dx, dy);
        if (distance > maxDistance) {
          continue;
        }
        // 1 au centre, proche de 0 au bord de l'onde
        double intensity = Math.pow(1 - distance / maxDistance, 1.6);
        double dirX = distance == 0 ? 0 : dx / distance;
        double dirY = distance == 0 ? 0 : dy / distance;
        double offsetX = dirX * push * intensity;
        double offsetY = dirY * push * intensity;
        double peak = 1 + peakFactor * intensity;
        double rebound = 1 - 0.1 * intensity;

        CellView view = views[r][c];
        Timeline boom = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(view.scaleXProperty(), 1),
                new KeyValue(view.scaleYProperty(), 1),
                new KeyValue(view.translateXProperty(), 0),
                new KeyValue(view.translateYProperty(), 0)),
            new KeyFrame(Duration.millis(90),
                new KeyValue(view.scaleXProperty(), peak, Interpolator.EASE_OUT),
                new KeyValue(view.scaleYProperty(), peak, Interpolator.EASE_OUT),
                new KeyValue(view.translateXProperty(), offsetX, Interpolator.EASE_OUT),
                new KeyValue(view.translateYProperty(), offsetY, Interpolator.EASE_OUT)),
            new KeyFrame(Duration.millis(210),
                new KeyValue(view.scaleXProperty(), rebound, Interpolator.EASE_BOTH),
                new KeyValue(view.scaleYProperty(), rebound, Interpolator.EASE_BOTH),
                new KeyValue(view.translateXProperty(), -offsetX * 0.3, Interpolator.EASE_BOTH),
                new KeyValue(view.translateYProperty(), -offsetY * 0.3, Interpolator.EASE_BOTH)),
            new KeyFrame(Duration.millis(380),
                new KeyValue(view.scaleXProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(view.scaleYProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(view.translateXProperty(), 0, Interpolator.EASE_OUT),
                new KeyValue(view.translateYProperty(), 0, Interpolator.EASE_OUT)));
        boom.setDelay(Duration.millis(distance * stagger));

        // Lueur intense au centre, faible en peripherie
        double alpha = 0.25 + 0.75 * intensity;
        double radius = 6 + 22 * intensity;
        boom.setOnFinished(event -> view.setStyle(""));
        PauseTransition flashStart = new PauseTransition(Duration.millis(distance * stagger));
        flashStart.setOnFinished(event -> {
          view.toFront();
          view.setStyle(String.format(java.util.Locale.ROOT,
              "-fx-effect: dropshadow(gaussian, rgba(%s,%.2f), %.1f, 0.45, 0, 0);",
              rgb, alpha, radius));
        });
        flashStart.play();
        boom.play();
      }
    }
  }

  // Fait trembler le plateau
  private void shake(double amplitude, int cycles) {
    if (activeShake != null) {
      activeShake.stop();
    }
    TranslateTransition shake = new TranslateTransition(Duration.millis(45), boardHolder);
    shake.setFromX(0);
    shake.setByX(amplitude);
    shake.setAutoReverse(true);
    shake.setCycleCount(cycles);
    shake.setOnFinished(event -> boardHolder.setTranslateX(0));
    activeShake = shake;
    shake.play();
  }

  /** Lance une action plus tard, sauf si une nouvelle partie a commence entre-temps */
  private void later(double millis, Runnable action) {
    int id = gameId;
    PauseTransition pause = new PauseTransition(Duration.millis(millis));
    pause.setOnFinished(event -> {
      if (id == gameId) {
        action.run();
      }
    });
    pause.play();
  }

  // ---------------------------------------------------------------- Particules

  /**
   * Fait jaillir des etincelles du centre d'une case
   *
   * @param power vitesse des etincelles (1 = normal)
   */
  private void spawnSparks(int row, int column, int count, double power, String... colors) {
    Point2D center = centerOf(row, column);
    for (int i = 0; i < count && particles.size() < MAX_PARTICLES; i++) {
      double angle = random.nextDouble() * Math.PI * 2;
      double speed = (80 + random.nextDouble() * 260) * power;
      double size = 1.2 + random.nextDouble() * 2.6 * Math.min(1.5, power);
      Color color = Color.web(colors[random.nextInt(colors.length)]);
      Circle dot = new Circle(center.getX(), center.getY(), size, color);
      dot.setEffect(new DropShadow(size * 3, color));
      dot.setMouseTransparent(true);
      effectsLayer.getChildren().add(dot);
      double life = 0.45 + random.nextDouble() * 0.6;
      particles.add(new Particle(dot, Math.cos(angle) * speed, Math.sin(angle) * speed - 60 * power, life));
    }
    if (!particles.isEmpty()) {
      lastParticleFrame = 0;
      particleTimer.start();
    }
  }

  // Deplace les particules et supprime celles qui ont fini
  private void updateParticles(long now) {
    double dt = lastParticleFrame == 0 ? 1 / 60.0 : Math.min(0.05, (now - lastParticleFrame) / 1e9);
    lastParticleFrame = now;
    Iterator<Particle> iterator = particles.iterator();
    while (iterator.hasNext()) {
      Particle p = iterator.next();
      p.age += dt;
      if (p.age >= p.life) {
        effectsLayer.getChildren().remove(p.node);
        iterator.remove();
        continue;
      }
      p.vy += 520 * dt; // gravite
      p.vx *= 1 - 1.8 * dt; // frottement de l'air
      p.vy *= 1 - 1.8 * dt;
      p.node.setCenterX(p.node.getCenterX() + p.vx * dt);
      p.node.setCenterY(p.node.getCenterY() + p.vy * dt);
      double progress = p.age / p.life;
      p.node.setOpacity(1 - progress * progress);
      p.node.setScaleX(1 - progress * 0.6);
      p.node.setScaleY(1 - progress * 0.6);
    }
    if (particles.isEmpty()) {
      particleTimer.stop();
    }
  }

  private static final class Particle {
    final Circle node;
    double vx;
    double vy;
    final double life;
    double age;

    // Cree une particule avec sa vitesse et sa duree de vie
    Particle(Circle node, double vx, double vy, double life) {
      this.node = node;
      this.vx = vx;
      this.vy = vy;
      this.life = life;
    }
  }

  // ---------------------------------------------------------------- Trace du sonar

  /**
   * Laisse une trace discrete de la zone scannee, avec le nombre de mines dans
   * un coin, pour pouvoir continuer la deduction
   */
  private void addSonarTrace(int id, int centerRow, int centerColumn, int mines) {
    if (id != gameId || gameOver) {
      return;
    }
    int top = Math.max(0, centerRow - SONAR_RADIUS);
    int left = Math.max(0, centerColumn - SONAR_RADIUS);
    int bottom = Math.min(board.getRows() - 1, centerRow + SONAR_RADIUS);
    int right = Math.min(board.getColumns() - 1, centerColumn + SONAR_RADIUS);

    CellView first = views[top][left];
    CellView last = views[bottom][right];
    double size = difficulty.cellSize;
    Point2D topLeft = marksLayer.sceneToLocal(
        boardGrid.localToScene(first.getLayoutX(), first.getLayoutY()));
    Point2D bottomRight = marksLayer.sceneToLocal(
        boardGrid.localToScene(last.getLayoutX() + size, last.getLayoutY() + size));

    double inset = 2;
    Rectangle area = new Rectangle(
        topLeft.getX() - inset, topLeft.getY() - inset,
        bottomRight.getX() - topLeft.getX() + inset * 2,
        bottomRight.getY() - topLeft.getY() + inset * 2);
    area.setArcWidth(14);
    area.setArcHeight(14);
    area.setFill(Color.web("#37c8ff", 0.05));
    area.setStroke(Color.web("#37c8ff", 0.45));
    area.setStrokeWidth(1.5);
    area.getStrokeDashArray().addAll(6.0, 5.0);

    double badgeRadius = Math.max(9, size * 0.28);
    Circle disc = new Circle(badgeRadius, Color.web("#0b1a26", 0.85));
    disc.setStroke(Color.web("#37c8ff", 0.8));
    disc.setStrokeWidth(1.5);
    Label count = new Label(String.valueOf(mines));
    count.setStyle("-fx-text-fill: #37c8ff; -fx-font-weight: bold; -fx-font-size: "
        + Math.round(badgeRadius * 1.15) + "px;");
    StackPane badge = new StackPane(disc, count);
    badge.setPrefSize(badgeRadius * 2, badgeRadius * 2);
    badge.relocate(area.getX() - badgeRadius * 0.6, area.getY() - badgeRadius * 0.6);

    javafx.scene.Group trace = new javafx.scene.Group(area, badge);
    trace.setOpacity(0);
    marksLayer.getChildren().add(trace);
    FadeTransition appear = new FadeTransition(Duration.millis(500), trace);
    appear.setToValue(0.8);
    appear.play();
  }

  // Fait briller un element pendant un court instant
  private void glow(Region node, String color) {
    node.setStyle("-fx-effect: dropshadow(gaussian, " + color + ", 20, 0.5, 0, 0);");
    PauseTransition pause = new PauseTransition(Duration.millis(900));
    pause.setOnFinished(event -> node.setStyle(""));
    pause.play();
  }

  // Petit rebond sur un element pour attirer l'oeil
  private void bounce(Region node) {
    ScaleTransition scale = new ScaleTransition(Duration.millis(140), node);
    scale.setFromX(0.85);
    scale.setFromY(0.85);
    scale.setToX(1);
    scale.setToY(1);
    scale.play();
  }

  // Point d'entree du programme
  public static void main(String[] args) {
    launch(args);
  }

  private enum Difficulty {
    EASY(9, 9, 10, 52),
    NORMAL(12, 12, 22, 44),
    EXPERT(16, 16, 45, 36);

    final int rows;
    final int columns;
    final int mines;
    final int cellSize;

    Difficulty(int rows, int columns, int mines, int cellSize) {
      this.rows = rows;
      this.columns = columns;
      this.mines = mines;
      this.cellSize = cellSize;
    }
  }
}
