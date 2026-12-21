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
    @FXML private TextField engineNameTextField;
    @FXML private TextField enginePriceTextField;
    @FXML private TextField engineWeightTextField;
    @FXML private TextField gearboxNameTextField;
    @FXML private TextField gearboxPriceTextField;
    @FXML private TextField gearboxWeightTextField;
    @FXML private TextField clutchNameTextField;
    @FXML private TextField clutchPriceTextField;
    @FXML private TextField clutchWeightTextField;

    @FXML private Button startButton;
    @FXML private Button stopButton;
    @FXML private Button accelerateButton;
    @FXML private Button decelerateButton;
    @FXML private Button gearUpButton;
    @FXML private Button gearDownButton;
    @FXML private Button pressClutchButton;
    @FXML private Button releaseClutchButton;
    @FXML private Button removeButton;
    @FXML private Button driveButton;
    @FXML private Button addButton;
    @FXML private ScrollPane detailsScrollPane;

    @FXML private ComboBox<Samochod> carComboBox;
    @FXML private ImageView carImageView;
    @FXML private Pane mapPane;

    @FXML
    private void initialize() {

        samochody.add(new Samochod(
                "Hyundai Trajet", "KR 12345", 1740,
                new Silnik("Hyundai", "2.0", 7000, 4800, 155),
                new SkrzyniaBiegow(5, new Sprzeglo("Valeo", 650, 6), "Manualna 5B", 2100, 45),
                new Pozycja(5, 10)
        ));

        samochody.add(new Samochod(
                "Audi A4", "KR 67890", 1450,
                new Silnik("Audi", "1.8 TFSI", 6500, 7200, 140),
                new SkrzyniaBiegow(6, new Sprzeglo("Sachs", 850, 7), "Manualna 6B", 3200, 52),
                new Pozycja(200, 150)
        ));

        carComboBox.setItems(samochody);
        carComboBox.getSelectionModel().selectFirst();
        samochod = carComboBox.getValue();

        carComboBox.valueProperty().addListener((observable, poprzedni, wybrany) -> {
            samochod = wybrany;
            refresh();
        });

        refresh();
    }

    private void refresh() {

        boolean brakAuta = samochod == null;
        detailsScrollPane.setDisable(brakAuta);
        removeButton.setDisable(brakAuta);
        driveButton.setDisable(brakAuta);
        carImageView.setVisible(!brakAuta);
        if (brakAuta) {
            for (TextField pole : new TextField[] {
                    modelTextField, registrationTextField, weightTextField, speedTextField,
                    rpmTextField, gearTextField, clutchTextField,
                    engineNameTextField, enginePriceTextField, engineWeightTextField,
                    gearboxNameTextField, gearboxPriceTextField, gearboxWeightTextField,
                    clutchNameTextField, clutchPriceTextField, clutchWeightTextField}) {
                pole.clear();
            }
            return;
        }

        modelTextField.setText(samochod.getModel());
        registrationTextField.setText(samochod.getNumerRejestracyjny());
        weightTextField.setText(String.valueOf(samochod.getWaga()));

        pokazKomponent(samochod.getSilnik(), engineNameTextField, enginePriceTextField, engineWeightTextField);
        pokazKomponent(samochod.getSkrzynia(), gearboxNameTextField, gearboxPriceTextField, gearboxWeightTextField);
        pokazKomponent(samochod.getSkrzynia().getSprzeglo(), clutchNameTextField, clutchPriceTextField, clutchWeightTextField);

        speedTextField.setText(String.valueOf(
                samochod.getAktPredkosc()));

        rpmTextField.setText(String.valueOf(
                samochod.getSilnik().getObroty()));

        gearTextField.setText(String.valueOf(
                samochod.getSkrzynia().getAktualnyBieg()));

        if (samochod.getSkrzynia().getSprzeglo().isStanSprzegla()) {
            clutchTextField.setText("Wcisniete");
        } else {
            clutchTextField.setText("Zwolnione");
        }

        carImageView.setTranslateX(samochod.getPozycja().getX());
        carImageView.setTranslateY(samochod.getPozycja().getY());
    }

    private void pokazKomponent(Komponent komponent, TextField nazwa, TextField cena, TextField waga) {
        nazwa.setText(komponent.getNazwa());
        cena.setText(String.valueOf(komponent.getCena()));
        waga.setText(String.valueOf(komponent.getWaga()));
    }

    @FXML
    private void onRemoveButton() {
        samochody.remove(samochod);
        carComboBox.getSelectionModel().selectFirst();
        samochod = carComboBox.getValue();
        refresh();
    }

    @FXML
    private void onDriveButton() {
        if (samochod.getAktPredkosc() == 0) {
            pokazBlad("Wlacz silnik i wrzuc bieg, aby ruszyc.");
            return;
        }
        Pozycja cel = new Pozycja(
                Math.max(0, (mapPane.getWidth() - carImageView.getLayoutBounds().getWidth()) / 2),
                Math.max(0, (mapPane.getHeight() - carImageView.getLayoutBounds().getHeight()) / 2));
        for (int i = 0; i < 100; i++) {
            samochod.jedzDo(cel);
        }
        refresh();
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
        alert.setTitle("Blad");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }
}
