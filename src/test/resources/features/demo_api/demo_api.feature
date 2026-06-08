# language: es
@demo @api @smoke
Característica: DEMO API — consulta de un post vía REST (Screenplay + RestAssured)

  Escenario que prueba el wiring de API testing con Screenplay contra una API
  pública real (jsonplaceholder). Reemplazá este feature por los de tu proyecto.

  Escenario: Obtener un post existente devuelve 200 y el id correcto
    Dado que Bruno puede consultar la API de posts
    Cuando obtiene el post con id 1
    Entonces el status de la respuesta es 200
    Y el campo "id" de la respuesta es 1
    Y el campo "title" de la respuesta no está vacío
