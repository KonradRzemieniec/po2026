package agh.po.symulatorgui;

import agh.po.symulator.Pozycja;
import agh.po.symulator.Samochod;
import agh.po.symulator.Silnik;
import agh.po.symulator.SkrzyniaBiegow;
import agh.po.symulator.Sprzeglo;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class SamochodController {

    private final Samochod samochod = new Samochod(
            new Silnik("BMW", "B58", 7000),
            new SkrzyniaBiegow(6, new Sprzeglo()),
            new Pozycja(5, 10)
    );

    @FXML private TextField rpmTextField;
    @FXML private TextField speedTextField;

    @FXML
    private void initialize() {
        System.out.println("Kontroler wystartował");
        rpmTextField.setText("TEST");
    }

    @FXML
    private void onStartButton() {
        System.out.println("Przed: " + samochod.getSilnik().getObroty());
        samochod.wlacz();
        System.out.println("Po: " + samochod.getSilnik().getObroty());
        refresh();
    }

    private void refresh() {
        rpmTextField.setText(String.valueOf(samochod.getSilnik().getObroty()));
        speedTextField.setText(String.valueOf(samochod.getAktPredkosc()));
    }
}