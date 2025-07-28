package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import java.io.File;
import java.net.URL;
import java.util.Set;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

/**
 * The PlantOverviewScreen displays all plants in a tiled card layout.
 * It retrieves the current set of plants from a {@link PlantCareService}
 * and integrates with the {@link MainView} for navigation (adding new plants
 * or viewing plant details).
 */
public class PlantOverviewScreen {

  private final VBox root;
  private final PlantCareService plantCareService;
  private final MainView mainView;

  TilePane plantGrid;

  /**
   * Creates a new PlantOverviewScreen.
   *
   * <p>Initializes the UI with a header (title + "Add New Plant" button),
   * a scrollable {@link TilePane} containing plant cards, and immediately
   * loads the existing plants from the provided service.
   * </p>
   *
   * @param plantCareService the service used to fetch and manage plant data
   * @param mainView the main application view used for navigation and detail display
   */
  public PlantOverviewScreen(PlantCareService plantCareService, MainView mainView) {
    this.plantCareService = plantCareService;
    this.mainView = mainView;

    root = new VBox(15);
    root.setPadding(new Insets(20));

    Label title = new Label("MY PLANTS");
    title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    Button addButton = new Button("Add New Plant");
    addButton.setOnAction(e -> mainView.showAddPlantForm());
    addButton.setStyle("-fx-font-size: 14px; -fx-padding: 8 12;");

    HBox header = new HBox(10, title, addButton);
    header.setAlignment(Pos.CENTER_LEFT);
    root.getChildren().add(header);

    plantGrid = new TilePane();
    plantGrid.setHgap(16);
    plantGrid.setVgap(16);
    plantGrid.setPadding(new Insets(8));
    plantGrid.setPrefColumns(3);

    ScrollPane scroll = new ScrollPane(plantGrid);
    scroll.setFitToWidth(true);
    scroll.setPannable(true);
    VBox.setVgrow(scroll, Priority.ALWAYS);
    root.getChildren().add(scroll);

    refreshPlantGrid(plantGrid);
  }

  private void refreshPlantGrid(TilePane plantGrid) {
    plantGrid.getChildren().clear();
    Set<Plant> plants = plantCareService.getPlants();

    for (Plant p : plants) {
      plantGrid.getChildren().add(createCard(p));
    }
  }

  private VBox createCard(Plant p) {
    VBox card = new VBox(8);
    card.setPadding(new Insets(10));
    card.setAlignment(Pos.TOP_CENTER);
    card.setPrefWidth(200);
    card.setStyle("""
            -fx-background-color: white;
            -fx-border-color: lightgray;
            -fx-border-radius: 6;
            -fx-background-radius: 6;
            """);

    // Placeholder for images
    //    Region placeholder = new Region();
    //    placeholder.setPrefSize(200, 200);
    //    placeholder.setStyle("""
    //            -fx-background-color: #eee;
    //            -fx-border-color: #ccc;
    //            -fx-border-radius: 4;
    //            -fx-background-radius: 4;
    //            """);
    //    card.getChildren().add(placeholder);

    String uri = p.getImagePath();
    ImageView iv = null;

    if (uri != null && !uri.isBlank()) {
      Image img = null;
      try {
        img = new Image(uri, 140, 140, false, true);
        if (img.isError()) {
          img = null;
        }
      } catch (Exception ignored) {
        img = null;
      }

      if (img == null) {
        String resource = uri.startsWith("/") ? uri : "/" + uri;
        URL url = getClass().getResource(resource);
        if (url != null) {
          try {
            Image cpImg = new Image(url.toExternalForm(), 140, 140, false, true);
            if (!cpImg.isError()) {
              img = cpImg;
            }
          } catch (Exception ignored) {
            // ignored
          }
        }
      }

      if (img != null) {
        iv = new ImageView(img);
        iv.setFitWidth(140);
        iv.setFitHeight(140);
        iv.setPreserveRatio(false);
        iv.setSmooth(true);
      }
    }


    if (iv != null) {
      card.getChildren().add(iv);
    } else {
      Region placeholder = new Region();
      placeholder.setPrefSize(140, 140);
      placeholder.setStyle("""
      -fx-background-color: #eee;
      -fx-border-color: #ccc;
      -fx-border-radius: 4;
      -fx-background-radius: 4;
          """);
      card.getChildren().add(placeholder);
    }

    Label nameLabel    = new Label(p.getName());
    nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
    Label speciesLabel = new Label(p.getSpecies().getName());
    speciesLabel.setStyle("-fx-text-fill: #666;");
    Label locLabel     = new Label(p.getLocation());
    locLabel.setStyle("-fx-text-fill: #666;");
    card.getChildren().addAll(nameLabel, speciesLabel, locLabel);

    double moisture = p.getMoistureLevel();
    ProgressBar bar = new ProgressBar(moisture / 100.0);
    bar.setPrefWidth(200);
    Label barLabel = new Label("Feuchtigkeit: " + String.format("%.0f%%", moisture));
    barLabel.setStyle("-fx-font-size: 10px;");
    card.getChildren().addAll(bar, barLabel);

    card.setOnMouseClicked(evt -> mainView.showPlantDetail(p.getName()));

    return card;
  }

  public VBox getView() {
    return root;
  }
}