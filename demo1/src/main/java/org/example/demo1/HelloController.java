package org.example.demo1;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

import java.util.Random;

public class HelloController {

    @FXML private ComboBox<String> difficultyBox;
    @FXML private Button startButton;
    @FXML private Label tipsLabel;
    @FXML private Label feedbackLabel;
    @FXML private Label statusLabel;
    @FXML private GridPane grid;

    static int konnyu = 8;
    static int kozepes = 20;
    static int nehez = 50;

    static int konnyu_tips = 12;
    static int kozepes_tips = 20;
    static int nehez_tips = 35;

    static int secretCord_x;
    static int secretCord_y;

    static int selectedHarness = 1;

    private int maxSize;
    private int maxTips;
    private int usedTips;
    private boolean gameRunning = false;
    private Button[][] cells;

    @FXML
    public void initialize() {
        difficultyBox.getItems().addAll("Könnyű", "Közepes", "Nehéz");
        difficultyBox.getSelectionModel().select(0);
    }

    @FXML
    protected void onStartClick() {
        selectHardness();

        if (selectedHarness == 1) {
            generateMap(konnyu);
            maxTips = konnyu_tips;
        } else if (selectedHarness == 2) {
            generateMap(kozepes);
            maxTips = kozepes_tips;
        } else if (selectedHarness == 3) {
            generateMap(nehez);
            maxTips = nehez_tips;
        } else {
            statusLabel.setText("Használd a fejed bro");
            return;
        }

        usedTips = 0;
        gameRunning = true;
        buildGrid();
        updateInfo();
        feedbackLabel.setText("Visszajelzés: -");
        startButton.setDisable(true);
        difficultyBox.setDisable(true);
        statusLabel.setText("Kattints egy cellára a tipphez (" + maxSize + "x" + maxSize + ")");
    }

    @FXML
    protected void onNewGameClick() {
        gameRunning = false;
        grid.getChildren().clear();
        tipsLabel.setText("Tippek: 0 / 0");
        feedbackLabel.setText("Visszajelzés: -");
        startButton.setDisable(false);
        difficultyBox.setDisable(false);
        statusLabel.setText("Válassz nehézséget, majd nyomj az Indításra");
    }

    public void selectHardness() {
        selectedHarness = difficultyBox.getSelectionModel().getSelectedIndex() + 1;
    }

    public void generateMap(int hardness) {
        Random random = new Random();
        maxSize = hardness;
        secretCord_x = random.nextInt(hardness) + 1;
        secretCord_y = random.nextInt(hardness) + 1;
    }

    public void calcTavolsag(int tipp_x, int tipp_y, int tips, int maxTips) {
        Button cell = cells[tipp_y - 1][tipp_x - 1];
        int tavolsag = Math.max(Math.abs(tipp_x - secretCord_x), Math.abs(tipp_y - secretCord_y));

        if (tipp_x == secretCord_x && tipp_y == secretCord_y) {
            cell.setText("X");
            feedbackLabel.setText("Nyertél!!! Felhasznált tippjeid: " + tips + "/" + maxTips);
            statusLabel.setText("Vége - kattints az Új Játékra");
            gameRunning = false;
            return;
        }

        cell.setText(String.valueOf(tavolsag));

        String szoveg;
        if (tipp_x == secretCord_x || tipp_y == secretCord_y) {
            szoveg = "Nagyon meleg!";
        } else if (tavolsag <= 1) {
            szoveg = "Meleg!";
        } else if (tavolsag == 2) {
            szoveg = "Langyos!";
        } else if (tavolsag == 3) {
            szoveg = "Hideg!";
        } else {
            szoveg = "Jéghideg!";
        }
        feedbackLabel.setText("Visszajelzés: " + szoveg + " Próbálj újra.");
    }

    private void onCellClick(int x, int y) {
        Button cell = cells[y - 1][x - 1];
        if (!gameRunning || !cell.getText().isEmpty()) {
            return;
        }

        usedTips++;
        calcTavolsag(x, y, usedTips, maxTips);
        updateInfo();

        if (gameRunning && usedTips >= maxTips) {
            cells[secretCord_y - 1][secretCord_x - 1].setText("X");
            feedbackLabel.setText("Vesztettél!!! A kincs: X=" + secretCord_x + ", Y=" + secretCord_y);
            statusLabel.setText("Az összes tipped felhasználtad (" + maxTips + "/" + maxTips + ")");
            gameRunning = false;
        }
    }

    private void buildGrid() {
        grid.getChildren().clear();
        cells = new Button[maxSize][maxSize];

        double size = (maxSize <= 8) ? 50 : (maxSize <= 20 ? 34 : 30);

        for (int i = 1; i <= maxSize; i++) {
            grid.add(new Label(String.valueOf(i)), i, 0);
            grid.add(new Label(String.valueOf(i)), 0, i);
        }

        for (int y = 1; y <= maxSize; y++) {
            for (int x = 1; x <= maxSize; x++) {
                Button cell = new Button();
                cell.setMinSize(size, size);
                cell.setPrefSize(size, size);
                cell.setMaxSize(size, size);
                final int fx = x;
                final int fy = y;
                cell.setOnAction(e -> onCellClick(fx, fy));
                cells[y - 1][x - 1] = cell;
                grid.add(cell, x, y);
            }
        }
    }

    private void updateInfo() {
        tipsLabel.setText("Tippek: " + usedTips + " / " + maxTips + "   Hátralévő: " + (maxTips - usedTips));
    }
}