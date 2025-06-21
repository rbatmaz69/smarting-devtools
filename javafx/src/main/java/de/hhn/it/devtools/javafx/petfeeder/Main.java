package de.hhn.it.devtools.javafx.petfeeder;

import de.hhn.it.devtools.components.petfeederservice.PetFeederControllerService;
import de.hhn.it.devtools.javafx.petfeeder.controllers.PetFeederServiceController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private static final org.slf4j.Logger logger =
            org.slf4j.LoggerFactory.getLogger(de.hhn.it.devtools.javafx.Main.class);
    private final int WIDTH = 1280;
    private final int HEIGHT = 720;

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/petfeeder/PetFeederService.fxml"));
        Parent root = loader.load();

        // Get the controller and inject your service
        PetFeederServiceController controller = loader.getController();
        PetFeederControllerService service = new PetFeederControllerService();

        primaryStage.setTitle("Pet Feeder");
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        primaryStage.setMinWidth(WIDTH);
        primaryStage.setMinHeight(HEIGHT);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}