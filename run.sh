#!/bin/bash
# ============================================================
# run.sh — Lance le backend Spring Boot puis le client JavaFX
# ============================================================
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$SCRIPT_DIR/backend"
CLIENT_DIR="$SCRIPT_DIR/client-javafx"
BACKEND_URL="http://localhost:8080/api/employes"
BACKEND_PID=""

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

cleanup() {
    if [ -n "$BACKEND_PID" ] && kill -0 "$BACKEND_PID" 2>/dev/null; then
        echo -e "${YELLOW}Arret du backend (PID $BACKEND_PID)...${NC}"
        kill "$BACKEND_PID" 2>/dev/null
        wait "$BACKEND_PID" 2>/dev/null
    fi
}
trap cleanup EXIT INT TERM

echo -e "${GREEN}[1/3] Demarrage du backend Spring Boot...${NC}"
cd "$BACKEND_DIR"
mvn -q spring-boot:run > "$SCRIPT_DIR/backend.log" 2>&1 &
BACKEND_PID=$!
cd "$SCRIPT_DIR"

echo -e "${GREEN}[2/3] Attente que l'API soit disponible sur $BACKEND_URL ...${NC}"
MAX_TRIES=60
i=0
until curl -s -o /dev/null "$BACKEND_URL"; do
    if ! kill -0 "$BACKEND_PID" 2>/dev/null; then
        echo -e "${RED}Le backend s'est arrete de facon inattendue. Voir backend.log :${NC}"
        tail -n 40 "$SCRIPT_DIR/backend.log"
        exit 1
    fi
    i=$((i+1))
    if [ "$i" -ge "$MAX_TRIES" ]; then
        echo -e "${RED}Timeout : le backend n'a pas repondu apres $((MAX_TRIES*2))s. Voir backend.log :${NC}"
        tail -n 40 "$SCRIPT_DIR/backend.log"
        exit 1
    fi
    sleep 2
done
echo -e "${GREEN}Backend pret (PID $BACKEND_PID).${NC}"

echo -e "${GREEN}[3/3] Lancement du client JavaFX (mvn javafx:run)...${NC}"
cd "$CLIENT_DIR"
mvn -q javafx:run

echo -e "${YELLOW}Client ferme. Extinction du backend...${NC}"
