# AI 활용 내역

본 프로젝트는 **Claude (Anthropic)** 를 코딩 어시스턴트로 활용하여 개발했습니다.

---

## 사용한 AI 도구

- **Claude Code** (claude.ai/code) — Anthropic의 CLI 기반 코딩 어시스턴트

---

## 어떻게 활용했는가

### 1. 초기 프로젝트 구조 생성

프로젝트의 전체 파일 구조(MVVM, Repository, Network, Model, ViewModel, Screen)를 설명하고, 각 파일의 초기 코드 생성을 요청했습니다.

**요청 방식:**
- Kakao 이미지/동영상 검색 API 명세 제공
- MVVM 패턴, Retrofit, Coil, Navigation Compose 사용 지정
- 이미지와 동영상 검색을 병렬 호출하여 datetime 내림차순으로 병합하는 로직 구현 요청

**AI가 생성한 것:**
- `SearchItem` sealed class (ImageItem, VideoItem)
- `KakaoApiService` (Retrofit interface)
- `RetrofitClient` (OkHttp + Logging Interceptor 포함)
- `SearchRepository` (coroutineScope + async 병렬 호출)
- `SearchViewModel` (StateFlow 3개: results, isLoading, error)
- `NavGraph` (search ↔ detail 네비게이션)
- 기본 `SearchScreen`, `DetailScreen`

---

### 2. UI 전면 개편 요청

기본 생성된 UI를 "Tribes." 스타일의 고급스러운 커뮤니티 앱 디자인으로 재작성을 요청했습니다.

**요청 방식:**
- 디자인 컨셉(미니멀, iOS 느낌, 화이트 배경), 각 컴포넌트의 구성 요소를 상세히 설명
- Header, SearchBar, Featured Section, Current Membership Card 각각의 스펙 명시

**AI가 생성한 것:**
- `TribesHeader` — FontFamily.Serif 42sp + 원형 "+" 버튼
- `TribesSearchBar` — 둥근 회색 TextField, trailing 검색 아이콘
- `CurrentMembershipCard` — linearGradient 다크 카드, 원형 프로필 이미지 겹침 효과
- `OverlappingProfileImages` — `absoluteOffset` + `zIndex`로 구현한 레이어드 프로필
- `TribeListItem` — 썸네일 + 제목/서브타이틀 + 배지
- `DetailScreen` — 이미지/동영상 타입별 분기 렌더링, 원형 백버튼

---

### 3. API 키 적용

Kakao REST API 키를 제공하고 `SearchRepository.kt`에 적용 요청.

---

