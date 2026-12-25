package agh.po.symulatorgui;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Window;
import org.junit.Test;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class SamochodControllerTest {
    private final FXMLLoader loader = new FXMLLoader(SamochodApp.class.getResource("samochod-view.fxml"));

    private void kliknij(String id) {
        ((Button) loader.getNamespace().get(id)).fire();
    }

    private String tekst(String id) {
        return ((TextField) loader.getNamespace().get(id)).getText();
    }

    private void sprawdzBladSprzegla(String id) throws Exception {
        FutureTask<String> komunikat = new FutureTask<>(() -> {
            Window okno = Window.getWindows().stream()
                    .filter(w -> w.getScene().getRoot() instanceof DialogPane)
                    .findFirst().orElseThrow();
            DialogPane dialog = (DialogPane) okno.getScene().getRoot();
            okno.hide();
            return dialog.getContentText();
        });
        Platform.runLater(komunikat);
        kliknij(id);
        assertTrue(komunikat.isDone());
        assertEquals("Sprzeglo nie jest wcisniete", komunikat.get());
        assertEquals("1", tekst("gearTextField"));
    }

    @Test
    public void obslugujeJazdeWyborIUsuwanieAut() throws Exception {
        FutureTask<Void> test = new FutureTask<>(() -> {
            Platform.setImplicitExit(false);
            Parent root = loader.load();
            new Scene(root, 1100, 850);
            root.applyCss();
            root.layout();
            ComboBox<?> lista = (ComboBox<?>) loader.getNamespace().get("carComboBox");
            ImageView ikona = (ImageView) loader.getNamespace().get("carImageView");
            assertFalse(ikona.getImage().isError());
            assertEquals("Hyundai Trajet", tekst("modelTextField"));
            for (Object pole : loader.getNamespace().values()) {
                if (pole instanceof TextField tekstowe) {
                    assertFalse(tekstowe.isEditable());
                    assertFalse(tekstowe.getId(), tekstowe.getText().isBlank());
                }
            }

            kliknij("startButton");
            kliknij("accelerateButton");
            assertEquals("1300", tekst("rpmTextField"));
            kliknij("decelerateButton");
            kliknij("pressClutchButton");
            kliknij("gearUpButton");
            kliknij("releaseClutchButton");
            assertEquals("1", tekst("gearTextField"));
            sprawdzBladSprzegla("gearUpButton");
            sprawdzBladSprzegla("gearDownButton");
            double x = ikona.getTranslateX();
            kliknij("driveButton");
            assertTrue(ikona.getTranslateX() > x);

            lista.getSelectionModel().select(1);
            assertEquals("KR 67890", tekst("registrationTextField"));
            assertEquals("Sachs", tekst("clutchNameTextField"));
            assertEquals("0", tekst("rpmTextField"));
            kliknij("removeButton");
            assertEquals("800", tekst("rpmTextField"));
            kliknij("pressClutchButton");
            kliknij("gearDownButton");
            assertEquals("0", tekst("gearTextField"));
            kliknij("stopButton");
            assertEquals("0", tekst("rpmTextField"));
            kliknij("removeButton");
            assertNull(lista.getValue());
            assertTrue(tekst("modelTextField").isEmpty());
            assertFalse(ikona.isVisible());
            assertTrue(((Button) loader.getNamespace().get("startButton")).isDisabled());
            return null;
        });
        Platform.startup(() -> Platform.runLater(test));
        try {
            test.get(15, TimeUnit.SECONDS);
        } finally {
            Platform.exit();
        }
    }
}
