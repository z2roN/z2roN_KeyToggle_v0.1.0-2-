# z2roN_KeyToggle v0.1.0 - 안드로이드 화상키보드 온/오프 플로팅 버튼

웹사이트·앱에서 자동으로 올라오는 터치 키보드를 반투명 플로팅 버튼 한 번으로 차단/허용합니다.
- 방식: 접근성 서비스의 소프트 키보드 제어(SHOW_MODE_HIDDEN / AUTO) + 접근성 오버레이 버튼. 화면 내용은 읽지 않고, 인터넷 권한도 없습니다.
- 파란 버튼 = 허용, 빨간 버튼(사선) = 차단. 탭 = 전환, 드래그 = 이동(좌우 가장자리에 붙음).
- 빠른 설정 타일 '키보드 차단' 제공. 설정 화면에서 투명도·크기·표시 여부·위치 초기화.
- 요구: Android 7.0(API 24) 이상.

## 빌드 (APK)
1. 이 폴더를 GitHub 저장소에 올리면 Actions(.github/workflows/build.yml)가 APK를 만듭니다. (Actions → Build APK → Artifacts → z2roN_KeyToggle_apk)
2. 또는 Android Studio 에서 폴더를 열어 Build → Build APK.
3. APK 를 폰에 설치(출처를 알 수 없는 앱 허용) → 앱 실행 → ① 접근성 설정에서 'z2roN 키보드 스위치' 켜기.

## 버전 기록
- v0.1.0 최초 버전 (C#이 아닌 Java/Android 프로젝트, 실제 빌드·실행은 하지 못함)
