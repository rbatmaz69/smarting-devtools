module devtools.components {
  exports de.hhn.it.devtools.components.example.coffeemakerservice.provider;
<<<<<<< HEAD
=======
    exports de.hhn.it.devtools.components.petfeeder;
>>>>>>> 59ccdbecfb0ff45a84f87ba96b6ebf4f4ac70ca7
    exports de.hhn.it.devtools.components.petfeederservice;
    requires org.slf4j;
  requires devtools.apis;
  provides  de.hhn.it.devtools.apis.examples.coffeemakerservice.CoffeeMakerService
          with de.hhn.it.devtools.components.example.coffeemakerservice.provider.WnckCoffeeMakerService;
  provides  de.hhn.it.devtools.apis.examples.coffeemakerservice.AdminCoffeeMakerService
          with de.hhn.it.devtools.components.example.coffeemakerservice.provider.WnckCoffeeMakerService;
        }
