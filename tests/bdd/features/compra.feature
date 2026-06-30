Feature: Compra de libros
  Como usuario de Relatos de Papel
  Quiero buscar un libro y anadirlo al carrito
  Para poder cerrar una compra correctamente

  Background:
    Given el sistema tiene libros disponibles
    And el usuario ha iniciado sesion con una cuenta cliente de pruebas
    And el usuario se encuentra en la pagina principal del catalogo

  Scenario: Buscar un libro, anadirlo al carrito y cerrar la compra exitosamente
    When el usuario busca el libro de prueba
    And selecciona un libro de los resultados
    And anade el libro al carrito
    And accede al carrito de compras
    And confirma la compra
    Then el sistema muestra el mensaje de compra realizada correctamente
