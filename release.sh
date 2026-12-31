#!/bin/bash
# src.html(화면)과 motion/*.webp(운동 그림)를 합쳐 index.html을 만들고 version.txt 갱신. 먼저 src.html의 VER를 1 올릴 것
set -e; cd "$(dirname "$0")"
python3 - <<'P'
import base64,glob,json,os
s=open('src.html',encoding='utf8').read();m={os.path.basename(f)[:-5]:base64.b64encode(open(f,'rb').read()).decode() for f in sorted(glob.glob('motion/*.webp'))}
assert s.count('/*MOTION*/{}')==1;s=s.replace('/*MOTION*/{}',json.dumps(m,separators=(',',':')));open('index.html','w',encoding='utf8').write(s);n=len(s.encode());print(len(m),'motions',n//1024,'KB');assert n<4900000,'앱이 받을 수 있는 크기(5MB)를 넘음'
P
V=$(grep -oE 'const VER=[0-9]+' src.html | grep -oE '[0-9]+'); APP=${1:-$(awk '{print $2}' version.txt 2>/dev/null)}
echo "$V ${APP:-3} $(sha256sum index.html | cut -d' ' -f1)" > version.txt; cat version.txt
