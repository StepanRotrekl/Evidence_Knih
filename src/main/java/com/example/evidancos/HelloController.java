package com.example.evidancos;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
public class HelloController {


    private TextField tfNazev;
    private TextField tfAutor;
    private TextField tfRok;

    private TextArea taPoznamka;
    private Label lblPocet;

    private int pocetUlozenychKnih = 0;
    private static final String SOUBOR_KNIHY = "knihy.txt";


    public void start(Stage primaryStage) {
        // --- Horní menu ---
        MenuBar menuBar = vytvorMenu();

        // --- Formulář (GridPane) ---
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        tfNazev = new TextField();
        tfNazev.setPromptText("Např. R.U.R.");

        tfAutor = new TextField();
        tfAutor.setPromptText("Např. Karel Čapek");

        tfRok = new TextField();
        tfRok.setPromptText("Např. 1920");

        taPoznamka = new TextArea();
        taPoznamka.setPromptText("Volitelná poznámka ke knize...");
        taPoznamka.setPrefRowCount(4);
        taPoznamka.setWrapText(true);

        grid.add(new Label("Název knihy:*"), 0, 0);
        grid.add(tfNazev, 1, 0);

        grid.add(new Label("Autor:*"), 0, 1);
        grid.add(tfAutor, 1, 1);

        grid.add(new Label("Rok vydání:*"), 0, 2);
        grid.add(tfRok, 1, 2);

        grid.add(new Label("Poznámka:"), 0, 3);
        grid.add(taPoznamka, 1, 3);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setMinWidth(95);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col1, col2);

        // --- Tlačítka ---
        Button btnUlozit = new Button("Uložit");
        btnUlozit.setDefaultButton(true);
        btnUlozit.setOnAction(e -> ulozitKnihu());

        Button btnVymazat = new Button("Vymazat");
        btnVymazat.setOnAction(e -> vymazatPole());

        Button btnKonec = new Button("Konec");
        btnKonec.setOnAction(e -> Platform.exit());

        HBox buttonBox = new HBox(10, btnUlozit, btnVymazat, btnKonec);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(0, 15, 10, 15));

        // --- Stavový řádek s počítadlem ---
        lblPocet = new Label("Počet uložených knih od spuštění: 0");
        HBox statusBox = new HBox(lblPocet);
        statusBox.setPadding(new Insets(8, 15, 8, 15));
        statusBox.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; -fx-border-width: 1 0 0 0;");

        // --- Hlavní rozvržení ---
        VBox centerLayout = new VBox(5, grid, buttonBox);
        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(centerLayout);
        root.setBottom(statusBox);

        Scene scene = new Scene(root, 450, 360);
        primaryStage.setTitle("Evidence knih");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private MenuBar vytvorMenu() {
        Menu menuSoubor = new Menu("Soubor");

        MenuItem miUlozit = new MenuItem("Uložit");
        miUlozit.setOnAction(e -> ulozitKnihu());

        MenuItem miVymazat = new MenuItem("Vymazat");
        miVymazat.setOnAction(e -> vymazatPole());

        MenuItem miKonec = new MenuItem("Konec");
        miKonec.setOnAction(e -> Platform.exit());

        menuSoubor.getItems().addAll(miUlozit, miVymazat, new SeparatorMenuItem(), miKonec);

        Menu menuNapoveda = new Menu("Nápověda");
        MenuItem miOAplikaci = new MenuItem("O aplikaci");
        miOAplikaci.setOnAction(e -> zobrazOAplikaci());
        menuNapoveda.getItems().add(miOAplikaci);

        return new MenuBar(menuSoubor, menuNapoveda);
    }

    private void ulozitKnihu() {
        String nazev = tfNazev.getText().trim();
        String autor = tfAutor.getText().trim();
        String rokText = tfRok.getText().trim();
        String poznamka = taPoznamka.getText().trim();

        // 1. Kontrola povinných polí (Název a Autor)
        if (nazev.isEmpty() || autor.isEmpty()) {
            zobrazAlert(Alert.AlertType.ERROR, "Chyba vstupu",
                    "Název knihy a autor jsou povinné údaje!");
            return;
        }

        // 2. Kontrola roku vydání (musí být celé číslo)
        int rok;
        try {
            rok = Integer.parseInt(rokText);
        } catch (NumberFormatException ex) {
            zobrazAlert(Alert.AlertType.ERROR, "Chyba vstupu",
                    "Rok vydání musí být platné celé číslo!");
            tfRok.requestFocus();
            return;
        }

        // 3. Zápis na konec souboru knihy.txt
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(SOUBOR_KNIHY, StandardCharsets.UTF_8, true))) {

            writer.write("Název: " + nazev);
            writer.newLine();
            writer.write("Autor: " + autor);
            writer.newLine();
            writer.write("Rok vydání: " + rok);
            writer.newLine();
            writer.write("Poznámka: " + poznamka);
            writer.newLine();
            writer.write("----------------------------");
            writer.newLine();

            // 4. Aktualizace počítadla, potvrzení a vyčištění formuláře
            pocetUlozenychKnih++;
            lblPocet.setText("Počet uložených knih od spuštění: " + pocetUlozenychKnih);

            zobrazAlert(Alert.AlertType.INFORMATION, "Uloženo",
                    "Kniha \"" + nazev + "\" byla úspěšně uložena do souboru " + SOUBOR_KNIHY + ".");
            vymazatPole();

        } catch (IOException ex) {
            zobrazAlert(Alert.AlertType.ERROR, "Chyba při ukládání",
                    "Nepodařilo se zapsat data do souboru:\n" + ex.getMessage());
        }
    }

    private void vymazatPole() {
        tfNazev.clear();
        tfAutor.clear();
        tfRok.clear();
        taPoznamka.clear();
        tfNazev.requestFocus();
    }

    private void zobrazOAplikaci() {
        zobrazAlert(Alert.AlertType.INFORMATION, "O aplikaci",
                "Evidence knih\nVerze: 1.0\nTvůrce: Jan Novák");
    }

    private void zobrazAlert(Alert.AlertType typ, String titulek, String zprava) {
        Alert alert = new Alert(typ);
        alert.setTitle(titulek);
        alert.setHeaderText(null);
        alert.setContentText(zprava);
        alert.showAndWait();
    }
}
