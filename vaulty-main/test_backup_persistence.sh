#!/bin/bash

##############################################
# Test Triple-Redundant Backup Persistence
##############################################
# Complete test: create backup → uninstall → verify persistence → reinstall → restore
##############################################

echo "=========================================="
echo "TRIPLE-REDUNDANT BACKUP PERSISTENCE TEST"
echo "=========================================="
echo ""

PACKAGE="com.example.vautly"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}This script will:${NC}"
echo "1. Check current backup status"
echo "2. Uninstall the app (preserving public backups)"
echo "3. Verify which backups survived"
echo "4. Reinstall the app"
echo "5. Test auto-restore functionality"
echo ""
echo -e "${YELLOW}⚠️  This will UNINSTALL the app!${NC}"
echo -e "${YELLOW}   Make sure you're ready for this test.${NC}"
echo ""
read -p "Continue? (y/n) " -n 1 -r
echo ""

if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "Test cancelled."
    exit 1
fi

# Step 1: Check current backup status
echo ""
echo "=========================================="
echo "STEP 1: Current Backup Status"
echo "=========================================="
./check_triple_backup.sh

# Give user time to review
echo ""
read -p "Press ENTER to proceed with uninstall..."

# Step 2: Uninstall the app
echo ""
echo "=========================================="
echo "STEP 2: Uninstalling App"
echo "=========================================="
echo ""
echo -e "${YELLOW}Uninstalling $PACKAGE...${NC}"
adb uninstall $PACKAGE

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ App uninstalled successfully${NC}"
else
    echo -e "${RED}❌ Failed to uninstall app${NC}"
    exit 1
fi

# Wait a moment
sleep 2

# Step 3: Check backup persistence
echo ""
echo "=========================================="
echo "STEP 3: Checking Backup Persistence"
echo "=========================================="
echo ""
echo -e "${BLUE}Checking which backups survived uninstall...${NC}"
echo ""

PRIMARY_LOCATION="/sdcard/Android/data/com.example.vautly/files/Backups/vautly_backup.enc"
FALLBACK1_LOCATION="/sdcard/Download/Vautly/vautly_backup.enc"
FALLBACK2_LOCATION="/sdcard/Documents/Vautly/vautly_backup.enc"

PRIMARY_SURVIVED=0
FALLBACK1_SURVIVED=0
FALLBACK2_SURVIVED=0

echo "PRIMARY (app-specific):"
if adb shell "[ -f $PRIMARY_LOCATION ] && echo exists" | grep -q exists; then
    echo -e "${GREEN}✅ SURVIVED (unexpected!)${NC}"
    PRIMARY_SURVIVED=1
else
    echo -e "${YELLOW}❌ DELETED (expected)${NC}"
fi

echo ""
echo "FALLBACK 1 (Downloads):"
if adb shell "[ -f $FALLBACK1_LOCATION ] && echo exists" | grep -q exists; then
    echo -e "${GREEN}✅ SURVIVED (good!)${NC}"
    FALLBACK1_SURVIVED=1
    SIZE=$(adb shell "stat -c%s $FALLBACK1_LOCATION" 2>/dev/null | tr -d '\r')
    echo "   Size: $SIZE bytes"
else
    echo -e "${RED}❌ DELETED (problem!)${NC}"
fi

echo ""
echo "FALLBACK 2 (Documents):"
if adb shell "[ -f $FALLBACK2_LOCATION ] && echo exists" | grep -q exists; then
    echo -e "${GREEN}✅ SURVIVED (good!)${NC}"
    FALLBACK2_SURVIVED=1
    SIZE=$(adb shell "stat -c%s $FALLBACK2_LOCATION" 2>/dev/null | tr -d '\r')
    echo "   Size: $SIZE bytes"
else
    echo -e "${RED}❌ DELETED (problem!)${NC}"
fi

echo ""
echo "=========================================="
echo "Persistence Summary:"
echo "=========================================="

PERSISTENT_COUNT=$((FALLBACK1_SURVIVED + FALLBACK2_SURVIVED))

if [ $PERSISTENT_COUNT -eq 2 ]; then
    echo -e "${GREEN}✅ EXCELLENT: Both fallback backups survived!${NC}"
    echo "   Data will be restored when app is reinstalled"
elif [ $PERSISTENT_COUNT -eq 1 ]; then
    echo -e "${YELLOW}⚠️  GOOD: One fallback backup survived${NC}"
    echo "   Data will be restored when app is reinstalled"
else
    echo -e "${RED}❌ FAILED: No persistent backups survived${NC}"
    echo "   Data cannot be restored"
    echo ""
    echo "This indicates a problem with the backup locations."
    exit 1
fi

# Give user time to review
echo ""
read -p "Press ENTER to reinstall app and test restore..."

# Step 4: Reinstall the app
echo ""
echo "=========================================="
echo "STEP 4: Reinstalling App"
echo "=========================================="
echo ""

APK_PATH=$(find ~/AndroidStudioProjects/vautly/app/build/outputs/apk/debug -name "*.apk" | head -n 1)

if [ -z "$APK_PATH" ]; then
    echo -e "${RED}❌ APK not found. Please build the app first.${NC}"
    echo "   Run: ./gradlew assembleDebug"
    exit 1
fi

echo "Installing from: $APK_PATH"
adb install "$APK_PATH"

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ App installed successfully${NC}"
else
    echo -e "${RED}❌ Failed to install app${NC}"
    exit 1
fi

# Step 5: Monitor auto-restore
echo ""
echo "=========================================="
echo "STEP 5: Testing Auto-Restore"
echo "=========================================="
echo ""
echo -e "${BLUE}Launch the app now and monitor restore process...${NC}"
echo ""
echo "Monitoring logcat for restore activity:"
echo "(Press Ctrl+C to stop monitoring)"
echo ""

adb logcat -c
adb logcat | grep -E "(PersistentBackup|auto_restore|VaultlyApp)"

