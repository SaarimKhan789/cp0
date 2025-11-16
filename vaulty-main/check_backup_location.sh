#!/bin/bash

##############################################
# Check Backup File Location
##############################################
# Finds and displays the backup file location
##############################################

echo "🔍 Checking for Persistent Backup File"
echo "=========================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

PACKAGE="com.example.vautly"

echo -e "${BLUE}Searching for backup file...${NC}"
echo ""

# Method 1: Check app-specific external storage
echo "📂 Checking app-specific external storage:"
APP_EXTERNAL=$(adb shell "run-as $PACKAGE ls -la /storage/emulated/0/Android/data/$PACKAGE/files/Backups/ 2>/dev/null" 2>/dev/null)

if [ ! -z "$APP_EXTERNAL" ]; then
    echo -e "${GREEN}✅ Found backup directory!${NC}"
    echo ""
    echo "$APP_EXTERNAL"
    echo ""
    
    # Get full path
    BACKUP_PATH="/storage/emulated/0/Android/data/$PACKAGE/files/Backups/vautly_backup.enc"
    
    # Check if file exists
    adb shell "run-as $PACKAGE test -f $BACKUP_PATH && echo 'exists' || echo 'not found'" 2>/dev/null | grep -q "exists"
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ Backup file found!${NC}"
        echo ""
        echo "📍 Location:"
        echo "   $BACKUP_PATH"
        echo ""
        
        # Get file info
        FILE_INFO=$(adb shell "run-as $PACKAGE stat $BACKUP_PATH" 2>/dev/null)
        if [ ! -z "$FILE_INFO" ]; then
            echo "📊 File Details:"
            echo "$FILE_INFO"
        fi
        echo ""
        
        # Try to get size
        SIZE=$(adb shell "run-as $PACKAGE du -h $BACKUP_PATH 2>/dev/null | cut -f1")
        if [ ! -z "$SIZE" ]; then
            echo "💾 Size: $SIZE"
        fi
        echo ""
        
        echo -e "${GREEN}🎉 Success! Backup system is working!${NC}"
        echo ""
        echo "To pull the file to your computer:"
        echo "  adb shell \"run-as $PACKAGE cat $BACKUP_PATH\" > backup_copy.enc"
        
    else
        echo -e "${YELLOW}⚠️  Directory exists but no backup file yet${NC}"
        echo ""
        echo "Possible reasons:"
        echo "  - No vault entries created yet"
        echo "  - Backup hasn't been triggered"
        echo ""
        echo "Try:"
        echo "  1. Add a vault entry (password, credit card, or ID)"
        echo "  2. Run this script again"
    fi
else
    echo -e "${RED}❌ Backup directory not found${NC}"
    echo ""
    echo "Possible reasons:"
    echo "  - App hasn't run yet"
    echo "  - No vault entries created"
    echo "  - External storage not available"
    echo ""
    echo "Try:"
    echo "  1. Launch the app"
    echo "  2. Register a user"
    echo "  3. Add a vault entry"
    echo "  4. Run this script again"
fi

echo ""
echo "=========================================="
echo ""
echo "💡 To see backup creation logs:"
echo "   adb logcat -s PersistentBackupManager:D"
echo ""
