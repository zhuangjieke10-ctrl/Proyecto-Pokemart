set -e

echo "=== 1. GET lista de Pokemon ==="
http GET "$POKEMON_API" Accept:application/json

echo -e "\n=== 2. GET Pokemon por ID ==="
http GET "$POKEMON_API/1" Accept:application/json

echo -e "\n=== 3. POST crear Pokemon ==="
http POST "$POKEMON_API" \
  name="Pikachu" \
  type="Electric" \
  level:=25

echo -e "\n=== 4. PUT editar Pokemon ==="
http PUT "$POKEMON_API/1" \
  name="Raichu" \
  type="Electric" \
  level:=30

echo -e "\n=== 5. DELETE eliminar Pokemon ==="
http DELETE "$POKEMON_API/1"
