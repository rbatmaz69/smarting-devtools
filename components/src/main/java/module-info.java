module devtools.components {
  exports de.hhn.it.devtools.components.example.coffeemakerservice.provider;
  exports de.hhn.it.devtools.components.plantcare;
  exports de.hhn.it.devtools.components.petfeederservice;
  requires org.slf4j;
  requires devtools.apis;

  provides de.hhn.it.devtools.apis.examples.coffeemakerservice.CoffeeMakerService
      with de.hhn.it.devtools.components.example.coffeemakerservice.provider.WnckCoffeeMakerService;
  provides de.hhn.it.devtools.apis.examples.coffeemakerservice.AdminCoffeeMakerService
      with de.hhn.it.devtools.components.example.coffeemakerservice.provider.WnckCoffeeMakerService;

  provides de.hhn.it.devtools.apis.plantcare.PlantCareService
      with de.hhn.it.devtools.components.plantcare.PlantCareServiceImpl;

  provides de.hhn.it.devtools.apis.plantcare.DemoControlFacade
      with de.hhn.it.devtools.components.plantcare.DemoPlantCareUsageImpl;
}
