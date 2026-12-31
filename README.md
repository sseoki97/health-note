# health-note

헬스 노트 안드로이드 앱. 앱은 열릴 때 `version.txt`를 확인해 새 `index.html`을 받아 적용한다.

- 화면·기능 고치기: `src.html` 수정(운동 그림은 `motion/`에 추가) → 그 안의 `VER` 1 올리기 → `./release.sh` → `main`에 올리기. 재설치 필요 없음.
- 휴대폰 기능(알람, 권한) 고치기: `android/` 수정, `versionCode`와 `Main.APP` 올리기 → `android/build.sh`로 APK를 만들어 다시 설치.
- 공개 저장소이므로 운동 기록, 백업 파일, `key.jks`는 올리지 않는다.
