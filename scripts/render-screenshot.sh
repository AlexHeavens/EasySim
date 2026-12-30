#!/bin/sh
# Redraws docs/img/visualisation.png from the tree leader election example.
# Needs what the build needs (JDK 27, Docker). The window is drawn on a virtual display in a
# throwaway container, so nothing opens on your desktop.
# Usage: scripts/render-screenshot.sh [timestep]
set -eu
cd "$(dirname "$0")/.."

./gradlew jar --console=plain
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
java -cp build/libs/EasySim.jar scripts/Screenshot.java simulate "$work/results.json"

docker run --rm --volume "$PWD:/repo:ro" --volume "$work:/work" --workdir /repo eclipse-temurin:27-jdk sh -c "
	apt-get update -qq && apt-get install -qq -y xvfb xauth libxtst6 libxi6 libxrender1 fontconfig fonts-dejavu-core >/dev/null
	xvfb-run --auto-servernum --server-args='-screen 0 1280x900x24' \
		java -cp build/libs/EasySim.jar scripts/Screenshot.java draw /work/results.json /work/visualisation.png ${1:-3}
	chown $(id -u):$(id -g) /work/visualisation.png"
mkdir -p docs/img
cp "$work/visualisation.png" docs/img/visualisation.png
