package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantCondition;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import java.net.URL;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Shows the detailed view for a single plant, including status and controls.
 */
public class PlantDetailScreen {

    private final VBox root;
    private final PlantCareService service;
    private final MainView mainView;

    /**
     * Constructs the detail screen for a given plant name.
     *
     * @param service   the plant care service
     * @param plantName the name of the plant
     * @param mainView  the main application view
     */
    public PlantDetailScreen(
            final PlantCareService service,
            final String plantName,
            final MainView mainView) {
        this.service = service;
        this.mainView = mainView;

        root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);

        Optional<Plant> opt = service.getAllPlants().stream()
                .filter(p -> p.getName().equalsIgnoreCase(plantName))
                .findFirst();
        if (!opt.isPresent()) {
            root.getChildren().add(new Label("Plant not found."));
            return;
        }

        Plant plant = opt.get();
        PlantSpecies sp = plant.getSpecies();
        PlantCondition cur = service.getCurrentCondition(plant);

        root.getChildren().addAll(
                createHeader(plant),
                createStatusSection(plant, sp, cur),
                createAdviceSection(plant),
                createIdealSection(sp),
                createCustomInstructionsSection(plant, sp),
                createButtonBar(plant)
        );
    }

    /**
     * Creates the header section containing the plant name and location.
     *
     * @param plant the plant to display
     * @return a VBox containing the header
     */
    private VBox createHeader(final Plant plant) {
        Label nameLabel = new Label(plant.getName().toUpperCase());
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 24));

        Label locationLabel = new Label("Location: " + plant.getLocation());

        VBox header = new VBox(5, nameLabel, locationLabel);
        header.setAlignment(Pos.CENTER);
        return header;
    }

    /**
     * Creates a section showing the plant's current temperature and moisture status.
     *
     * @param plant    the plant to display
     * @param species  the species of the plant
     * @param condition the current condition of the plant
     * @return an HBox with image and condition metrics
     */
    private HBox createStatusSection(
            final Plant plant,
            final PlantSpecies species,
            final PlantCondition condition) {
        Node imageNode = createImageNode(plant);
        VBox tempBox = createLabeledIndicator(
                String.format("Temperature:%n%.1f°C", condition.temperature()),
                createTemperatureIndicator(
                        condition.temperature(),
                        species.getMinIdealTemperature(),
                        species.getMaxIdealTemperature()));
        VBox moistureBox = createLabeledIndicator(
                String.format("Moisture:%n%.1f%%", condition.moisture()),
                createIndicatorWithIdeal(
                        condition.moisture(),
                        species.getIdealMoisture()));

        HBox metrics = new HBox(20, tempBox, moistureBox);
        metrics.setAlignment(Pos.CENTER);

        HBox status = new HBox(40, imageNode, metrics);
        status.setAlignment(Pos.CENTER);
        return status;
    }

    /**
     * Loads and returns an image node for the given plant.
     * If no image is found, a placeholder is returned.
     *
     * @param plant the plant to display
     * @return a Node containing the image or placeholder
     */
    private Node createImageNode(final Plant plant) {
        ImageView view = new ImageView();
        String path = plant.getImagePath();
        if (path != null && !path.isBlank()) {
            String resource = path.startsWith("/") ? path : "/" + path;
            URL url = getClass().getResource(resource);
            if (url != null) {
                Image img = new Image(url.toExternalForm());
                if (!img.isError()) {
                    view.setImage(img);
                }
            }
        }
        view.setFitWidth(200);
        view.setFitHeight(150);
        view.setPreserveRatio(true);

        if (view.getImage() != null) {
            Rectangle clip = new Rectangle(200, 150);
            clip.setArcWidth(10);
            clip.setArcHeight(10);
            view.setClip(clip);
            return view;
        }
        return createPlaceholder();
    }

    /**
     * Creates a UI section displaying care tips for the given plant.
     *
     * @param plant the plant for which to show care advice
     * @return a VBox containing the formatted care tips
     */
    private VBox createAdviceSection(final Plant plant) {
        List<String> tips = service.getCareTips(plant);
        String text = tips.stream().collect(Collectors.joining("\n\n"));

        Label adviceLabel = new Label(text);
        adviceLabel.setWrapText(true);
        adviceLabel.setStyle(
                "-fx-background-color: lightgray; -fx-padding: 10;");
        adviceLabel.setMaxWidth(600);

        return new VBox(adviceLabel);
    }

    /**
     * Creates a section showing the plant species' ideal care parameters.
     *
     * @param species the plant species
     * @return an HBox displaying ideal temperature, moisture, and watering interval
     */
    private HBox createIdealSection(final PlantSpecies species) {
        String tempRange = species.getMinIdealTemperature()
                + " - "
                + species.getMaxIdealTemperature()
                + " °C";
        String moisture = species.getIdealMoisture() + "%";
        String interval = species.getCareInstruction()
                .getWateringIntervalDays() + " days";

        VBox tempCard = createInfoCard("Ideal Temperature:", tempRange);
        VBox moistureCard = createInfoCard("Ideal Moisture:", moisture);
        VBox intervalCard = createInfoCard(
                "Watering Interval:", interval);

        HBox ideal = new HBox(20, tempCard, moistureCard, intervalCard);
        ideal.setAlignment(Pos.CENTER);
        ideal.setPadding(new Insets(10));
        ideal.setStyle("-fx-background-color: lightgray;");
        return ideal;
    }

    /**
     * Creates a section for displaying custom care instructions for a plant.
     *
     * @param plant   the plant for which to show instructions
     * @param species the species of the plant
     * @return a VBox containing custom instructions
     */
    private VBox createCustomInstructionsSection(
            final Plant plant,
            final PlantSpecies species) {
        Label title = new Label(
                "Care instructions for "
                        + species.getName()
                        + " in "
                        + plant.getLocation());
        title.setFont(Font.font("System", FontWeight.BOLD, 14));

        TextArea textArea = new TextArea(
                String.join(
                        "\n\n",
                        service.getCustomCareInstructions(plant)));
        textArea.setWrapText(true);
        textArea.setEditable(false);
        textArea.setPrefRowCount(6);

        VBox box = new VBox(10, title, textArea);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color: lightgray;");
        return box;
    }

    /**
     * Creates a button bar with options to edit instructions, remove the plant, or go back.
     *
     * @param plant the plant currently being displayed
     * @return an HBox with control buttons
     */
    private HBox createButtonBar(final Plant plant) {
        Button edit = new Button("Edit Instructions");
        edit.setOnAction(e -> openEditDialog(plant));

        Button remove = new Button("Remove Plant");
        remove.setStyle("-fx-background-color: red;");
        remove.setOnAction(e -> {
            service.removePlant(plant);
            mainView.showPlantOverview();
        });

        Button back = new Button("Back");
        back.setOnAction(e -> mainView.showPlantOverview());

        HBox bar = new HBox(20, edit, remove, back);
        bar.setAlignment(Pos.CENTER);
        return bar;
    }

    /**
     * Opens a dialog allowing the user to edit custom care instructions for the plant.
     *
     * @param plant the plant to edit
     */
    private void openEditDialog(final Plant plant) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Edit Care Instructions");
        dialog.setHeaderText("Care instructions for " + plant.getName());

        ButtonType ok = new ButtonType(
                "OK",
                ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

        TextArea editor = new TextArea(
                String.join(
                        "\n\n",
                        service.getCustomCareInstructions(plant)));
        editor.setWrapText(true);
        editor.setPrefRowCount(10);
        dialog.getDialogPane().setContent(editor);

        dialog.setResultConverter(
                btn -> btn == ok ? editor.getText() : null);

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(text -> {
            service.updateCareInstructions(plant, text);
            mainView.showPlantDetail(plant.getName());
        });
    }

    /**
     * Creates a labeled indicator with a circle and text below it.
     *
     * @param labelText the label to show
     * @param indicator the circle indicator
     * @return a VBox containing the indicator and its label
     */
    private VBox createLabeledIndicator(
            final String labelText,
            final Circle indicator) {
        Label label = new Label(labelText);
        label.setFont(Font.font("System", FontWeight.NORMAL, 12));
        VBox box = new VBox(5, indicator, label);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /**
     * Creates a temperature indicator using color to show how close it is to the ideal range.
     *
     * @param value     the current temperature
     * @param idealLow  the minimum ideal temperature
     * @param idealHigh the maximum ideal temperature
     * @return a Circle with appropriate color coding
     */
    private Circle createTemperatureIndicator(
            final double value,
            final double idealLow,
            final double idealHigh) {

        Color color;
        if (value >= idealLow && value <= idealHigh) {
            color = Color.GREEN;
        } else {
            double span = idealHigh - idealLow;
            double offset = (value < idealLow) ? idealLow - value : value - idealHigh;
            double ratio = offset / span;

            color = (ratio <= 0.15) ? Color.YELLOW : Color.RED;
        }
        Circle c = new Circle(12, color);
        c.setStroke(Color.BLACK);
        return c;
    }

    /**
     * Creates a circle indicator showing how close a value is to an ideal target.
     *
     * @param value the current value
     * @param ideal the ideal target value
     * @return a Circle with appropriate color coding
     */
    private Circle createIndicatorWithIdeal(
            final double value,
            final double ideal) {

        double diffRatio = Math.abs(value - ideal) / ideal;
        Color color;

        if      (diffRatio <= 0.20)  color = Color.GREEN;
        else if (diffRatio <= 0.30)  color = Color.YELLOW;
        else                         color = Color.RED;

        Circle c = new Circle(12, color);
        c.setStroke(Color.BLACK);
        return c;
    }

    /**
     * Creates an info card with a title and a value label.
     *
     * @param title the title text
     * @param value the value text
     * @return a VBox styled as an info card
     */
    private VBox createInfoCard(
            final String title,
            final String value) {
        Label titleLabel = new Label(title);
        Label valueLabel = new Label(value);

        VBox card = new VBox(5, titleLabel, valueLabel);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: gray; -fx-padding: 10;");
        return card;
    }

    /**
     * Creates a placeholder graphic for plants without an image.
     *
     * @return a Rectangle used as a placeholder
     */
    private Rectangle createPlaceholder() {
        Rectangle placeholder = new Rectangle(200, 150, Color.LIGHTGRAY);
        placeholder.setArcWidth(10);
        placeholder.setArcHeight(10);
        return placeholder;
    }

    /**
     * Returns the root node of the detail screen.
     *
     * @return the root VBox containing all UI elements
     */
    public VBox getView() {
        return root;
    }
}