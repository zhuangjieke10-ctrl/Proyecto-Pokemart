set -e  # Salir si hay error

echo "=== 1. GET lista de Pokemon ==="
curl -s -X GET "$POKEMON_API" \
  -H "Accept: application/json"  -w "HTTP Status: %{http_code}\n"\

echo -e "\n=== 2. GET Pokemon por ID (asumiendo ID=1) ==="
curl -s -X GET "$POKEMON_API/1" \
  -H "Accept: application/json"  -w "HTTP Status: %{http_code}\n"\

echo -e "\n=== 3. POST crear Pokemon ==="
curl -s -X POST "$POKEMON_API" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json"  -w "HTTP Status: %{http_code}\n"\
  -d '{
    "nombre": "Pikachu",
    "tipo": "Electric",
    "precio": 25
  }'

echo -e "\n=== 4. PUT editar Pokemon (ID=1) ==="
curl -s -X PUT "$POKEMON_API/1" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json"  -w "HTTP Status: %{http_code}\n"\
  -d '{
    "nombre": "Raichu",
    "tipo": "Electric",
    "precio": 30
  }' 

echo -e "\n=== 5. DELETE eliminar Pokemon (ID=1) ==="
curl -s -X DELETE "$POKEMON_API/1" \
  -H "Accept: application/json" -w "HTTP Status: %{http_code}\n"
