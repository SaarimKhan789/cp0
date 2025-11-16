#!/bin/bash

#############################################
# SAVE MAPPING.TXT TO REPOSITORY ROOT
#############################################
# Copies mapping.txt from build output to 
# the root of the repository for safekeeping
#############################################

echo "💾 Saving mapping.txt..."
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Source location
MAPPING_SOURCE="app/build/outputs/mapping/release/mapping.txt"

# Destination (root of repository)
MAPPING_DEST="mapping.txt"

# Check if source file exists
if [ ! -f "$MAPPING_SOURCE" ]; then
    echo -e "${RED}❌ Error: mapping.txt not found!${NC}"
    echo ""
    echo "Location checked: $MAPPING_SOURCE"
    echo ""
    echo "Did you build the release APK?"
    echo "Run: ./gradlew assembleRelease"
    echo ""
    exit 1
fi

# Copy the file
cp "$MAPPING_SOURCE" "$MAPPING_DEST"

# Check if copy was successful
if [ -f "$MAPPING_DEST" ]; then
    echo -e "${GREEN}✅ Success! mapping.txt saved to repository root${NC}"
    echo ""
    echo "📂 Location: $(pwd)/$MAPPING_DEST"
    echo "📊 Size: $(du -h "$MAPPING_DEST" | cut -f1)"
    echo "📝 Lines: $(wc -l < "$MAPPING_DEST")"
    echo ""
    echo "🚨 IMPORTANT:"
    echo "   - Keep this file safe"
    echo "   - Upload it to Play Console when releasing"
    echo "   - Add to .gitignore (don't commit to public repos)"
    echo ""
else
    echo -e "${RED}❌ Error: Failed to copy mapping.txt${NC}"
    exit 1
fi
