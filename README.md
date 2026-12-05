# Gen5W Browser (아이오닉 5 / S5W_M NEMESIS용 웹 브라우저)

Android 4.4.2 (API 19) 기반 현대·기아 Gen5W(`S5W_M`) 헤드유닛의 NEMESIS 환경에서 최신 HTTPS(TLS 1.3) 웹사이트를 열 수 있도록 **Mozilla GeckoView 118 (`armeabi-v7a`)**을 내장한 경량 브라우저 및 NEMESIS 패키징 도구입니다.

---

## 방법 A: PC에 Android Studio 없이 GitHub Actions로 자동 빌드 (추천)
1. GitHub에 새 저장소(Public 또는 Private)를 만들고 이 압축 파일의 전체 내용을 업로드합니다. (`.github` 폴더 포함 필수)
2. GitHub 저장소의 **Actions** 탭으로 이동합니다.
3. 원하는 워크플로를 선택해 **Run workflow**를 누릅니다:
   - **`Build Gen5W Browser (Custom App)`**: 12.3인치 와이드 화면 최적화 UI가 적용된 커스텀 브라우저를 소스에서 직접 빌드해 `gen5w-browser-usb-ready`를 생성합니다.
   - **`Package Prebuilt Gecko-Browser APK for NEMESIS`**: 검증된 오픈소스 `Basket5125/Gecko-Browser`의 최신 `armeabi-v7a` 릴리스 APK를 자동으로 내려받아 패키지명 추출 후 `gecko-browser-usb-ready`를 생성합니다.
4. 작업이 완료되면 하단 **Artifacts**에서 결과물(`.zip`)을 다운로드해 압축을 풉니다.

---

## 방법 B: 내 PC에서 직접 빌드 또는 외부 APK 패키징

### B-1. 커스텀 앱 직접 빌드 (JDK 17 + Android SDK 필요)
```bash
cd android-app
gradle assembleDebug   # 또는 ./gradlew assembleDebug (Android Studio 사용 시)
cd ..
python3 nemesis-package/build_nemesis_usb.py android-app/app/build/outputs/apk/debug/app-debug.apk
```

### B-2. 이미 받은 외부 APK(`Gecko-Browser` 등)를 NEMESIS 패키지로 변환
```bash
python3 nemesis-package/build_nemesis_usb.py 경로/GeckoBrowser-armeabi-v7a.apk \
  --id gecko.browser \
  --name "Gecko Browser" \
  --package <APK의_패키지명> \
  --component <패키지명/런처액티비티>
```

---

## 아이오닉 5 차량 설치 방법
1. 생성된 `usb-ready/` 폴더 내부의 `NEMESIS.data`와 `packages/` 폴더를 **FAT32 또는 exFAT 포맷 USB 최상위(루트)**에 복사합니다.
2. 시동 후 헤드유닛 부팅이 끝나면 콘솔 하단 **데이터 USB 포트**에 꽂습니다. *(인터넷 동글이 꽂혀 있다면 잠시 분리 후 설치)*
3. NEMESIS 설치 확인 팝업이 뜨면 **Yes**를 누릅니다.
4. 설치 완료 후 **NEMESIS Manager → My Packages → Launch**로 실행하거나, `Settings → Show in launcher`를 켜서 순정 앱 메뉴에서 실행합니다.

> **주의:** 주행 중 웹 브라우저 조작은 안전상 매우 위험하므로 반드시 **정차(P단) 상태**에서만 사용하세요.
