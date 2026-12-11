
package com.example.evidancos;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class HelloController {

    @FXML
    private TextField tfNazev;

    @FXML
    private TextField tfAutor;

    @FXML
    private TextField tfRok;

    @FXML
    private TextArea taPoznamka;

    @FXML
    private Label lblPocet;

    private int pocetUlozenychKnih = 0;

    private static final String SOUBOR_KNIHY = "knihy.txt";

    @FXML
    private void onUlozitClick() {
        ulozitKnihu();
    }

    @FXML
    private void onVymazatClick() {
        vymazatPole();
    }

    @FXML
    private void onKonecClick() {
        Platform.exit();
    }

    @FXML
    private void onOAplikaciClick() {
        zobrazOAplikaci();
    }

    private void ulozitKnihu() {

        String nazev = tfNazev.getText().trim();
        String autor = tfAutor.getText().trim();
        String rokText = tfRok.getText().trim();
        String poznamka = taPoznamka.getText().trim();

        // Kontrola povinných údajů
        if (nazev.isEmpty() || autor.isEmpty()) {

            zobrazAlert(
                    Alert.AlertType.ERROR,
                    "Chyba vstupu",
                    "Název knihy a autor jsou povinné údaje!"
            );

            return;
        }

        // Kontrola roku vydání
        int rok;

        try {
            rok = Integer.parseInt(rokText);

            if (rok <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {

            zobrazAlert(
                    Alert.AlertType.ERROR,
                    "Chyba vstupu",
                    "Rok vydání musí být platné kladné celé číslo!"
            );

            tfRok.requestFocus();
            return;
        }

        // Uložení knihy do souboru
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(
                        SOUBOR_KNIHY,
                        StandardCharsets.UTF_8,
                        true
                ))) {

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

            // Aktualizace počítadla
            pocetUlozenychKnih++;

            lblPocet.setText(
                    "Počet uložených knih od spuštění: "
                            + pocetUlozenychKnih
            );

            // Potvrzení uložení
            zobrazAlert(
                    Alert.AlertType.INFORMATION,
                    "Uloženo",
                    "Kniha \"" + nazev +
                            "\" byla úspěšně uložena do souboru "
                            + SOUBOR_KNIHY + "."
            );

            vymazatPole();

        } catch (IOException ex) {

            zobrazAlert(
                    Alert.AlertType.ERROR,
                    "Chyba při ukládání",
                    "Nepodařilo se zapsat data do souboru:\n"
                            + ex.getMessage()
            );
        }
    }

    // Vymazání formuláře
    private void vymazatPole() {

        tfNazev.clear();
        tfAutor.clear();
        tfRok.clear();
        taPoznamka.clear();

        tfNazev.requestFocus();
    }

    // Informace o aplikaci
    private void zobrazOAplikaci() {

        zobrazAlert(
                Alert.AlertType.INFORMATION,
                "O aplikaci",
                "Evidence knih\nVerze: 1.0\nTvůrce: Jan Novák"
        );
    }

    // Zobrazení upozornění
    private void zobrazAlert(
            Alert.AlertType typ,
            String titulek,
            String zprava
    ) {

        Alert alert = new Alert(typ);

        alert.setTitle(titulek);
        alert.setHeaderText(null);
        alert.setContentText(zprava);

        alert.showAndWait();
    }
}
