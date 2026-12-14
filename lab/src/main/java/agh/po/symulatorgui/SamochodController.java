package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class SamochodController {

    private Samochod samochod;

    private final ObservableList<Samochod> samochody =
            FXCollections.observableArrayList();

    @FXML private TextField modelTextField;
    @FXML private TextField registrationTextField;
    @FXML private TextField weightTextField;
    @FXML private TextField speedTextField;
    @FXML private TextField rpmTextField;
    @FXML private TextField gearTextField;
    @FXML private TextField clutchTextField;

    @FXML private Button startButton;
    @FXML private Button stopButton;
    @FXML private Button accelerateButton;
    @FXML private Button decelerateButton;
    @FXML private Button gearUpButton;
    @FXML private Button gearDownButton;
    @FXML private Button pressClutchButton;
    @FXML private Button releaseClutchButton;

    @FXML private ComboBox<Samochod> carComboBox;
    @FXML private ImageView carImageView;
    @FXML private Pane mapPane;

    @FXML
    private void initialize() {

        samochody.add(new Samochod(
                new Silnik("Hyundai", "Trajet", 7000),
                new SkrzyniaBiegow(6, new Sprzeglo()),
                new Pozycja(5, 10)
        ));

        samochody.add(new Samochod(
                new Silnik("Autko", "2", 6500),
                new SkrzyniaBiegow(6, new Sprzeglo()),
                new Pozycja(200, 150)
        ));

        carComboBox.setItems(samochody);
        carComboBox.getSelectionModel().selectFirst();
        samochod = carComboBox.getValue();

        carComboBox.setOnAction(event -> {
            samochod = carComboBox.getValue();
            refresh();
        });

        refresh();
    }

    private void refresh() {

        if (samochod == null) {
            return;
        }

        modelTextField.setText(
                samochod.getSilnik().getProducent());

        speedTextField.setText(String.valueOf(
                samochod.getAktPredkosc()));

        rpmTextField.setText(String.valueOf(
                samochod.getSilnik().getObroty()));

        gearTextField.setText(String.valueOf(
                samochod.getSkrzynia().getAktualnyBieg()));

        if (samochod.getSkrzynia().getSprzeglo().isStanSprzegla()) {
            clutchTextField.setText("Wciśnięte");
        } else {
            clutchTextField.setText("Zwolnione");
        }

        carImageView.setTranslateX(samochod.getPozycja().getX());
        carImageView.setTranslateY(samochod.getPozycja().getY());
    }

    @FXML
    private void onStartButton() {
        samochod.wlacz();
        refresh();
    }

    @FXML
    private void onStopButton() {
        try {
            samochod.wylacz();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
        refresh();
    }

    @FXML
    private void onAccelerateButton() {
        samochod.getSilnik().zwiekszObroty(500);
        refresh();
    }

    @FXML
    private void onDecelerateButton() {
        samochod.getSilnik().zmniejszObroty(500);
        refresh();
    }

    @FXML
    private void onGearUpButton() {
        try {
            samochod.getSkrzynia().zwiekszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
        refresh();
    }

    @FXML
    private void onGearDownButton() {
        try {
            samochod.getSkrzynia().zmniejszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
        refresh();
    }

    @FXML
    private void onPressClutchButton() {
        samochod.getSkrzynia().getSprzeglo().wcisnij();
        refresh();
    }

    @FXML
    private void onReleaseClutchButton() {
        samochod.getSkrzynia().getSprzeglo().zwolnij();
        refresh();
    }

    private void pokazBlad(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }
}