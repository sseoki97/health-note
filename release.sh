#!/bin/bash
# index.html을 고치고 그 안의 VER를 1 올린 뒤 실행 → version.txt 갱신
set -e; cd "$(dirname "$0")"
V=$(grep -oE 'const VER=[0-9]+' index.html | grep -oE '[0-9]+'); APP=${1:-$(awk '{print $2}' version.txt 2>/dev/null)}
echo "$V ${APP:-3} $(sha256sum index.html | cut -d' ' -f1)" > version.txt; cat version.txt
