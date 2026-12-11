# 도서 대여 관리 프로그램 (library-manager)

- **과목명(분반)**: 문제해결및실습: JAVA (004분반)
- **학기**: 2026-2
- **성명**: 백호영
- **학번 / 학과**: 20010492 / 컴퓨터공학과

## 1. 문제 정의와 목표

### 문제

도서관 시스템을 원활히 운영하기 위해서는 소장 도서, 이용자, 대여 · 반납 기록을 함께 관리해야 한다.
이를 수기로 관리하면 검색 · 현황 확인 · 연체 파악을 매번 사람이 직접 해야 하고, 중복 대여나 기록 누락 같은 실수도 막기 어렵다.
이러한 반복 업무를 프로그램으로 자동화하면 관리자는 입력만 하고, 검색 · 규칙 검사 · 기록 저장은 프로그램이 정확하게 처리할 수 있다.

### 목표

1. 도서 · 이용자 · 대여 기록을 콘솔에서 등록 · 조회 · 검색 · 수정 · 삭제할 수 있게 한다.
2. 대여 규칙(1인 최대 5권, 대여 기간 최대 14일, 중복 대여 금지)을 프로그램이 자동으로 검사한다.
3. 데이터를 CSV 파일에 저장해서 프로그램을 다시 실행해도 그대로 남아 있게 한다.
4. 잘못된 입력이나 파일 오류가 있어도 프로그램이 멈추지 않고 안내 메시지를 보여 준다.

## 2. 주요 기능

사용자는 **도서를 일련번호(숫자 13자리)**, **이용자를 학번(숫자 8자리)** 으로 구분한다.
프로그램 내부에서는 별도의 id(정수)로 데이터를 연결하지만 화면에는 보여 주지 않는다.

### ① 도서 관리

| 기능 | 설명 |
|---|---|
| 도서 등록 | 일련번호 · 제목 · 저자 · 카테고리 입력<br>• 일련번호를 비우면 `9788900000001`부터 자동 부여<br>• 이미 등록된 일련번호는 등록 불가 |
| 전체 목록 조회 | 모든 도서와 대여 상태(대여 가능 / 대여 중) 출력 |
| 상세 조회 | 일련번호로 조회<br>• 현재 빌린 사람, 반납 예정일, 누적 대여 건수 표시 |
| 검색 | ① 키워드 검색: 일련번호 · 제목 · 저자 (부분 일치)<br>② 카테고리 검색: 9개 카테고리 목록에서 번호 또는 이름으로 선택 |
| 정보 수정 | 제목 · 저자 · 카테고리 수정<br>• Enter를 누르면 기존 값 유지 |
| 삭제 | ① 일련번호 입력 → ② **삭제 대상 확인** → ③ `y` 입력 시 삭제<br>• 대여 중인 도서는 삭제 불가 |

카테고리 9종: 소설/시, 에세이, 인문, 역사, 예술, 종교, 사회, 과학, 경제/경영

### ② 이용자 관리

| 기능 | 설명 |
|---|---|
| 이용자 등록 | 학번(숫자 8자리) · 이름 · 연락처 · 이메일(선택) 입력<br>• 이미 등록된 학번 · 연락처는 등록 불가 |
| 전체 목록 조회 | 이용자별 현재 대여 권수 함께 표시 |
| 상세 조회 | 학번으로 조회<br>• 연락처, 대여 현황, 대여 중인 도서 목록 표시 |
| 검색 | 학번 · 이름 · 연락처 · 이메일 부분 일치 검색 |
| 정보 수정 | 이름 · 연락처 · 이메일 수정<br>• Enter를 누르면 기존 값 유지<br>• 이메일에 `-`를 입력하면 이메일 삭제 |
| 삭제 | ① 학번 입력 → ② **삭제 대상 확인** → ③ `y` 입력 시 삭제<br>• 반납하지 않은 도서가 있으면 삭제 불가 |

### ③ 대여 · 반납 관리

| 기능 | 설명 |
|---|---|
| 도서 대여 | ① 학번 입력 → ② 일련번호 입력 → ③ 대여 기간 입력<br>• 대여 기간은 1~14일 (Enter를 누르면 14일) |
| 도서 반납 | ① 학번 입력 → ② **빌린 도서 목록 표시** → ③ 일련번호 입력<br>• 다른 사람이 빌린 도서는 반납 불가<br>• 늦게 반납하면 연체 일수 안내 |
| 현재 대여 중 목록 | 반납하지 않은 기록 전체 |
| 전체 대여 · 반납 이력 | 모든 기록 |
| 이용자별 / 도서별 이력 | 학번 또는 일련번호로 조회 |
| 연체 도서 목록 | 오늘 날짜 기준으로 반납 예정일이 지난 도서 |

대여 규칙: 1인 최대 **5권**, 대여 기간 **1~14일**, 이미 대여 중인 도서는 대여 불가

## 3. 프로그램 구조

```
library-manager/
├── data/                       # 샘플 데이터 (CSV, UTF-8)
│   ├── books.csv               # 도서 50권
│   ├── users.csv               # 이용자 10명
│   └── loans.csv               # 대여 기록 48건
├── src/library/
│   ├── Main.java               # 시작 지점: CSV를 불러오고 객체들을 연결
│   ├── model/                  # 데이터를 나타내는 클래스
│   │   ├── Book.java           # 도서
│   │   ├── User.java           # 이용자
│   │   ├── Loan.java           # 대여 기록 (연체 일수 계산 포함)
│   │   └── BookCategory.java   # 카테고리 9종 (enum)
│   ├── repository/             # 목록(ArrayList)을 들고 있고, 바뀔 때마다 CSV에 저장
│   │   ├── BookRepository.java
│   │   ├── UserRepository.java
│   │   └── LoanRepository.java
│   ├── storage/
│   │   ├── CsvFileStore.java   # CSV 파일 읽기/쓰기 (제네릭 클래스 하나로 3개 파일 처리)
│   │   └── mapper/
│   │       ├── CsvMapper.java      # 객체 <-> CSV 한 줄 변환 규칙 (인터페이스)
│   │       ├── BookCsvMapper.java
│   │       ├── UserCsvMapper.java
│   │       └── LoanCsvMapper.java
│   ├── service/                # 기능과 규칙 (중복 검사, 대여 규칙 등)
│   │   ├── BookService.java
│   │   ├── UserService.java
│   │   └── LoanService.java
│   ├── controller/             # 메뉴 흐름 (입력 받기 -> 서비스 호출 -> 결과 출력)
│   │   ├── BaseController.java # 공통 기능 (예외 처리, 학번/일련번호 입력 안내)
│   │   ├── MainController.java
│   │   ├── BookController.java
│   │   ├── UserController.java
│   │   └── LoanController.java
│   ├── view/
│   │   ├── InputView.java      # 콘솔 입력
│   │   └── OutputView.java     # 콘솔 출력
│   ├── util/
│   │   └── Validator.java      # 일련번호 · 학번 · 연락처 · 이메일 형식 검사 (공통)
│   └── exception/
│       ├── LibraryException.java  # 잘못된 입력, 규칙 위반
│       └── StorageException.java  # 파일 읽기/쓰기 오류
├── test/library/               # JUnit 5 테스트 (42개)
├── README.md
└── TEST_RECORD.md              # 테스트 기록
```

### 실행 흐름

```
사용자 입력 → Controller → Service → Repository → CsvFileStore → data/*.csv
                  ↓
              OutputView (결과 출력)
```

## 4. 개발 환경

| 항목            | 내용                                                                        |
|-----------------|-----------------------------------------------------------------------------|
| JDK             | **JDK 17 이상** (개발: OpenJDK 26, JDK 17 문법 기준으로 작성 · 컴파일 확인) |
| IDE             | IntelliJ IDEA                                                               |
| 실행 환경       | IntelliJ IDEA, macOS / Linux 터미널                                         |
| 테스트          | JUnit 5 (Jupiter 5.11.4)                                                    |
| 외부 라이브러리 | 없음 (프로그램 실행에는 JDK만 필요, JUnit은 테스트할 때만 필요)             |
| 데이터 파일     | `data/books.csv`, `data/users.csv`, `data/loans.csv` (UTF-8)                |

## 5. 실행 방법

> 프로그램은 **프로젝트 폴더(library-manager)를 작업 폴더로 해서** 실행해야 `data/` 폴더를 찾을 수 있다.
> `data/` 폴더가 없으면 빈 상태로 시작하고, 처음 저장할 때 폴더와 파일이 새로 만들어진다.

### 방법 1. IntelliJ IDEA (권장)

1. IntelliJ에서 `File > Open` → `library-manager` 폴더 선택
2. JDK가 지정되지 않았다면 `File > Project Structure > Project > SDK`에서 JDK 17 이상 선택
3. `src/library/Main.java` 열기 → `main` 메소드 옆 ▶ 버튼 → `Run 'Main.main()'`
4. 아래쪽 Run 창에 메뉴가 나오면 번호를 입력해서 사용

### 방법 2. 터미널 (macOS / Linux)

```bash
cd library-manager

# 컴파일 (out 폴더에 .class 파일 생성)
javac -encoding UTF-8 -d out $(find src -name "*.java")

# 실행
java -cp out library.Main
```

## 6. 사용 예시

샘플 데이터 기준 (학번 `20250033` 임재원은 대여 기록이 없는 이용자)

### 도서 대여

```
메뉴 선택 > 3          (대여·반납 관리)
메뉴 선택 > 1          (도서 대여)
[도서 대여]
[안내] 이용자의 학번(숫자 8자리)을 입력해 주세요.
학번: 20250033
[안내] 도서의 일련번호(숫자 13자리)를 입력해 주세요.
대여할 도서의 일련번호: 9788994638225
대여 기간 (1~14일, Enter: 14일):
[완료] 도서가 대여되었습니다: 임재원(20250033) → 채식주의자(9788994638225) (반납 예정일: 2026-12-25)
```

### 도서 반납

```
메뉴 선택 > 2          (도서 반납)
학번: 20240001

김민수(20240001)님이 대여 중인 도서 (2건):
  이용자: 김민수(20240001) | 도서: 이기적 유전자(9788945426444) | 대여일: 2026-12-05 | 반납 예정일: 2026-12-19 | 반납일: - | 상태: 대여 중
  이용자: 김민수(20240001) | 도서: 하늘과 바람과 별과 시(9788935038435) | 대여일: 2026-12-10 | 반납 예정일: 2026-12-24 | 반납일: - | 상태: 대여 중
총 2건
반납할 도서의 일련번호: 9788945426444
[완료] 도서가 반납되었습니다: 이기적 유전자(9788945426444) (반납일: 2026-12-11)
```

### 잘못된 입력

```
학번: 2024001
[안내] 학번 형식이 올바르지 않습니다. 숫자 8자리로 입력해 주세요. (예: 20240001)

대여 기간 (1~14일, Enter: 14일): 15
[안내] 대여 기간은 1~14일 사이로 입력해 주세요.
```

> [!NOTE]
> 사용 예시의 날짜는 2026-12-11에 실행한 결과이다. 반납 예정일과 연체 여부는 **프로그램을 실행한 날짜** 기준으로 계산하므로, 실행 날짜에 따라 결과가 달라질 수 있다.

## 7. 데이터 파일 형식

첫 줄은 헤더이고, 항목은 쉼표(,)로 구분한다. 그래서 제목 · 이름 등에는 쉼표를 입력할 수 없게 막았다.

| 파일        | 헤더                                              | 예시                                                            |
|-------------|---------------------------------------------------|-----------------------------------------------------------------|
| `books.csv` | `id,serialNumber,title,author,category,available` | `1,9788994638225,채식주의자,한강,NOVEL_POETRY,true`             |
| `users.csv` | `id,studentId,name,phone,email`                   | `1,20240001,김민수,010-1234-5678,minsu@example.com`             |
| `loans.csv` | `id,userId,bookId,loanedAt,dueDate,returnedAt`    | `35,7,16,2026-11-19,2026-12-03,` (반납일이 비어 있으면 대여 중) |

- 등록 · 수정 · 삭제 · 대여 · 반납을 할 때마다 해당 CSV 파일에 바로 저장된다.
- CSV 파일의 형식이 잘못되면 시작할 때 **몇 번째 줄이 잘못되었는지** 알려 주고 종료한다.
- 샘플 데이터의 일련번호는 실제 ISBN이 아니라 형식(13자리 숫자)만 맞춘 번호이다.

## 8. 테스트

### JUnit 테스트 실행 (IntelliJ)

1. 프로젝트를 열면 `library-manager.iml`에 JUnit 5 라이브러리(`JUnit5.11.4`, 테스트 전용)가 설정되어 있어
   IntelliJ가 자동으로 내려받는다. 테스트 코드에 빨간 줄이 보이면
   `File > Project Structure > Modules > Dependencies`에서 `JUnit5.11.4`를 확인하거나,
   `@Test` 위에 커서를 두고 `Alt+Enter` → `Add 'JUnit5' to classpath`를 선택한다.
2. `test` 폴더 오른쪽 클릭 → `Run 'All Tests'`

### JUnit 테스트 실행 (터미널, macOS / Linux)

```bash
# JUnit 실행용 jar 내려받기 (처음 한 번)
mkdir -p lib
curl -L -o lib/junit-platform-console-standalone-1.11.4.jar \
  https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar

# 컴파일
javac -encoding UTF-8 -d out $(find src -name "*.java")
javac -encoding UTF-8 -cp out:lib/junit-platform-console-standalone-1.11.4.jar -d test-out $(find test -name "*.java")

# 실행
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute -cp out:test-out --scan-classpath
```

테스트는 매번 **임시 폴더(`@TempDir`)** 에 CSV를 만들어서 실행하므로 `data/` 폴더의 샘플 데이터는 바뀌지 않는다.

| 테스트 클래스      | 확인 내용                                             | 개수   |
|--------------------|-------------------------------------------------------|--------|
| `ValidatorTest`    | 일련번호 · 학번 · 이메일 형식, 빈 값 · 쉼표 입력 차단 | 5      |
| `BookCategoryTest` | 번호/이름으로 카테고리 찾기, 잘못된 입력              | 3      |
| `BookTest`         | 대여/반납 상태 변경, 잘못된 상태 변경 차단            | 5      |
| `LoanTest`         | 연체 일수 계산, 중복 반납 차단                        | 5      |
| `CsvFileStoreTest` | CSV 저장 후 다시 불러오기, 손상된 파일 처리           | 4      |
| `BookServiceTest`  | 자동 일련번호, 중복 등록, 검색, 수정, 삭제 규칙       | 7      |
| `UserServiceTest`  | 학번 · 연락처 중복, 수정, 삭제 규칙                   | 5      |
| `LoanServiceTest`  | 대여 기간 · 최대 권수, 반납 규칙                      | 8      |
| **합계**           |                                                       | **42** |

정상 동작 · 오류 처리 확인 내용과 수정 · 개선 기록은 **[TEST_RECORD.md](TEST_RECORD.md)** 에 따로 정리했다.
