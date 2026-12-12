#!/bin/bash
# Gradle wrapper script

set -e

GRADLE_VERSION="8.5"
GRADLE_DIST="gradle-${GRADLE_VERSION}-bin.zip"
GRADLE_URL="https://services.gradle.org/distributions/${GRADLE_DIST}"

GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
WRAPPER_DIR="${GRADLE_USER_HOME}/wrapper/dists/gradle-${GRADLE_VERSION}-bin"
GRADLE_HOME="${WRAPPER_DIR}/gradle-${GRADLE_VERSION}"

if [ ! -f "${GRADLE_HOME}/bin/gradle" ]; then
    echo "Downloading Gradle ${GRADLE_VERSION}..."
    mkdir -p "${WRAPPER_DIR}"
    cd "${WRAPPER_DIR}"
    if command -v curl >/dev/null; then
        curl -L -o "${GRADLE_DIST}" "${GRADLE_URL}"
    elif command -v wget >/dev/null; then
        wget -O "${GRADLE_DIST}" "${GRADLE_URL}"
    else
        echo "Error: curl or wget required"
        exit 1
    fi
    unzip -q "${GRADLE_DIST}"
    rm "${GRADLE_DIST}"
fi

exec "${GRADLE_HOME}/bin/gradle" "$@"