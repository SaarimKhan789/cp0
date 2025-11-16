#!/bin/bash

##############################################
# Check Triple-Redundant Backup System
##############################################
# Checks all 3 backup locations
##############################################

echo "=========================================="
echo "VAUTLY TRIPLE-REDUNDANT BACKUP CHECK"
echo "=========================================="
echo ""

# Define all 3 backup locations
PRIMARY_LOCATION="/sdcard/Android/data/com.example.vautly/files/Backups/vautly_backup.enc"
FALLBACK1_LOCATION="/sdcard/Download/Vautly/vautly_backup.enc"
FALLBACK2_LOCATION="/sdcard/Documents/Vautly/vautly_backup.enc"

check_backup() {
    local NAME=$1
    local PATH=$2
    
    echo "Checking $NAME:"
    echo "Path: $PATH"
    
    if adb shell "[ -f $PATH ] && echo exists" | grep -q exists; then
        SIZE=$(adb shell "stat -c%s $PATH" 2>/dev/null | tr -d '\r')
        MODIFIED=$(adb shell "stat -c%y $PATH" 2>/dev/null | tr -d '\r')
        echo "✅ Backup EXISTS"
        echo "   Size: $SIZE bytes"
        echo "   Modified: $MODIFIED"
        return 0
    else
        echo "❌ Backup NOT FOUND"
        return 1
    fi
}

# Check all 3 locations
echo "1. PRIMARY LOCATION (app-specific storage):"
echo "   - Fast access"
echo "   - May not survive uninstall"
echo ""
check_backup "PRIMARY" "$PRIMARY_LOCATION"
PRIMARY_EXISTS=$?

echo ""
echo "==========================================

"
echo "2. FALLBACK 1 LOCATION (Downloads folder):"
echo "   - User-accessible"
echo "   - SURVIVES uninstall"
echo ""
check_backup "FALLBACK 1" "$FALLBACK1_LOCATION"
FALLBACK1_EXISTS=$?

echo ""
echo "=========================================="
echo "3. FALLBACK 2 LOCATION (Documents folder):"
echo "   - Alternative public location"
echo "   - SURVIVES uninstall"
echo ""
check_backup "FALLBACK 2" "$FALLBACK2_LOCATION"
FALLBACK2_EXISTS=$?

echo ""
echo "=========================================="
echo "SUMMARY:"
echo "=========================================="

TOTAL_BACKUPS=$((($PRIMARY_EXISTS == 0) + ($FALLBACK1_EXISTS == 0) + ($FALLBACK2_EXISTS == 0)))

if [ $TOTAL_BACKUPS -eq 3 ]; then
    echo "✅ ALL 3 backups present - EXCELLENT!"
elif [ $TOTAL_BACKUPS -eq 2 ]; then
    echo "⚠️  2 of 3 backups present - GOOD"
elif [ $TOTAL_BACKUPS -eq 1 ]; then
    echo "⚠️  Only 1 backup present - RISKY"
else
    echo "❌ NO backups found - PROBLEM!"
fi

echo ""
echo "Persistence status:"
if [ $FALLBACK1_EXISTS -eq 0 ] || [ $FALLBACK2_EXISTS -eq 0 ]; then
    echo "✅ At least one persistent backup (survives uninstall)"
else
    echo "❌ No persistent backups (won't survive uninstall)"
fi

echo ""
