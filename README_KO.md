# The Last Elevator Auto — Android 초기 프로토타입

## 현재 구현된 것
- Android 앱 프로젝트 기본 구조
- 접근성 서비스 선언
- 다른 앱 위 표시 권한 설정 화면으로 이동
- 테스트용 터치 함수(코드 내부)

## 아직 구현되지 않은 것
- 게임 화면 캡처 및 실시간 영상 분석
- 사람/괴물 분류 모델
- 손·발·목·얼굴 이상 감지
- 입장 직전 변신 감지
- 자동으로 '닫힘' 버튼을 누르는 판단 로직
- 실제 APK 빌드 및 기기 테스트

따라서 이 프로젝트는 아직 완전 자동 플레이 앱이 아니며, 현재 게임에서 자동으로 작동한다고 주장하지 않습니다.

## 빌드
Android Studio에서 이 폴더를 열고 Gradle Sync 후 `app`의 debug APK를 빌드합니다.
보안 경고가 나오면 보호 기능을 끄거나 우회하지 말고 설치를 중단해 원인을 확인하세요.

## GitHub Actions에서 APK 빌드하기
1. 저장소의 Actions 탭을 엽니다.
2. `Build Android APK` 작업을 선택하고 `Run workflow`를 누릅니다.
3. 작업이 성공하면 Artifacts에서 `TheLastElevatorAuto-debug`를 내려받습니다.
4. ZIP을 풀면 `app-debug.apk`가 있습니다.

주의: 생성되는 것은 초기 테스트 APK입니다. 게임 인식 AI와 완전 자동 플레이는 아직 포함되지 않았습니다.
