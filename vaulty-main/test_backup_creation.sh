#!/bin/bash

##############################################
# Test Persistent Backup Creation
##############################################
# Verifies that backup file is created and 
# checks logcat for detailed information
##############################################

echo "🧪 Testing Persistent Backup System"
echo "=========================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

PACKAGE="com.example.vautly"

# Function to check if app is installed
check_app_installed() {
    adb shell pm list packages | grep -q "$PACKAGE"
    return $?
}

echo -e "${BLUE}Step 1: Checking if app is installed...${NC}"
if check_app_installed; then
    echo -e "${GREEN}✅ App is installed${NC}"
else
    echo -e "${RED}❌ App not installed!${NC}"
    echo "Please install the app first:"
    echo "  ./gradlew installDebug"
    exit 1
fi
echo ""

echo -e "${BLUE}Step 2: Starting logcat monitoring...${NC}"
echo "Will show PersistentBackupManager logs"
echo ""

# Clear logcat
adb logcat -c

# Start logcat in background
adb logcat -s PersistentBackupManager:D UnifiedVaultRepository:D &
LOGCAT_PID=$!

echo -e "${YELLOW}Instructions:${NC}"
echo "1. Register a new user (if not already registered)"
echo "2. Add at least one vault entry (password, credit card, or ID)"
echo "3. Wait 2-3 seconds"
echo "4. Press CTRL+C when done"
echo ""
echo "Watch the logcat output above for backup creation messages..."
echo ""
echo -e "${YELLOW}Looking for these messages:${NC}"
echo "  - 'Creating persistent backup...'"
echo "  - 'Backup file location: ...'"
echo "  - 'Found X users to backup'"
echo "  - '✅ Backup file created successfully!'"
echo ""

# Wait for user to finish testing
trap "kill $LOGCAT_PID 2>/dev/null; exit" INT TERM

# Launch app
adb shell am start -n "$PACKAGE/.MainActivity" 2>/dev/null

# Keep script running
wait $LOGCAT_PID
