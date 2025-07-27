module devtools.javafx {
  requires org.slf4j;
  requires devtools.apis;
  requires devtools.components;
  requires javafx.controls;
  requires javafx.fxml;

  uses de.hhn.it.devtools.apis.examples.coffeemakerservice.CoffeeMakerService;
  uses de.hhn.it.devtools.apis.examples.coffeemakerservice.AdminCoffeeMakerService;
  uses de.hhn.it.devtools.apis.petfeederservice.PetFeederService;
    uses de.hhn.it.devtools.apis.petfeederservice.AdminPetFeederService;

  opens de.hhn.it.devtools.javafx.controllers to javafx.fxml;
  opens de.hhn.it.devtools.javafx.petfeeder.custom to javafx.base;
  opens de.hhn.it.devtools.javafx.petfeeder.controllers to javafx.fxml;
  opens de.hhn.it.devtools.javafx.petfeeder.view to javafx.fxml;
  opens de.hhn.it.devtools.javafx.coffeemaker.view to javafx.fxml;
  opens de.hhn.it.devtools.javafx.controllers.template to javafx.fxml;
  opens de.hhn.it.devtools.javafx.plantcare to javafx.fxml;

  exports de.hhn.it.devtools.javafx;
  exports de.hhn.it.devtools.javafx.controllers;
  exports de.hhn.it.devtools.javafx.petfeeder;
  exports de.hhn.it.devtools.javafx.petfeeder.controllers to javafx.fxml;
  exports de.hhn.it.devtools.javafx.coffeemaker.view;
  exports de.hhn.it.devtools.javafx.plantcare;
}
