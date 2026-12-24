# 희망의 숲 (FOREST OF HOPE) — 웹 버전

이 폴더(`/web`)는 현재 Android 앱과 동일한 디자인, 일러스트, 한국어 폰트(`Gowun Batang`, `Gowun Dodum`, `Gaegu`), 2D 숲 탐험 게임, 나무 우체국, 밀랍 봉인 손편지 열람·작성, 마무리 야경 화면을 브라우저에서 바로 실행할 수 있도록 구성한 정적 웹사이트입니다.

## 바로 실행하기
- `web/index.html` 파일을 Chrome / Safari / Edge 브라우저로 열거나, 정적 서버(`npx serve web`, VS Code Live Server 등)로 띄우면 즉시 동작합니다.
- **Google 로그인 없이** 초대 링크(`?code=HOPE7K3M#data=...`)만으로 친구가 바로 숲에 입장해 편지를 열어볼 수 있습니다.

## 무료 웹 배포
`web/` 폴더를 아래 서비스에 그대로 올리면 즉시 공개 URL을 만들 수 있습니다.
- **Netlify Drop**: `web` 폴더 드래그 앤 드롭
- **GitHub Pages**: 저장소 설정에서 `/web` 폴더 지정
- **Vercel**: Output directory를 `web`으로 설정

## 실시간 클라우드 동기화(선택)
현재 웹 버전은 **로그인 없는 즉시 입장**을 위해 편지를 브라우저 `localStorage`와 **초대 링크 URL 해시(`#data=...`)**로 주고받습니다. 여러 기기에서 실시간 DB 동기화가 필요하면 Firebase 콘솔에서 **Anonymous Auth(익명 인증)**를 활성화한 뒤 Firebase Web SDK를 연결할 수 있습니다.
