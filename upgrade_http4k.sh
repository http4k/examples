#!/bin/bash
set -e

NEW_VERSION=$1

# An EE release (6.68.0.0-ee) sets http4kEeVersion; any other release sets http4kVersion.
if [[ "$NEW_VERSION" == *-ee ]]; then
    PROPERTY=http4kEeVersion
else
    PROPERTY=http4kVersion
fi

function upgrade() {
    TARGET=$1
    PROPERTY=$2
    VERSION=$3
    cat "$TARGET" | grep -v "^$PROPERTY=" > out.txt
    echo "$PROPERTY=$VERSION" >> out.txt
    mv out.txt "$TARGET"
}

export -f upgrade

find . -name gradle.properties -exec bash -c "upgrade {} $PROPERTY $NEW_VERSION" bash {} \;
