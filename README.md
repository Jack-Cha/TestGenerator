# Java 분기 커버리지 테스트 자동 생성 도구

Java 소스 코드의 if문을 분석하여 모든 분기 조합을 테스트하는 JUnit 테스트 코드를 자동으로 생성하는 도구입니다.

## 기능

- **3가지 실행 방법**: GUI File Chooser, CLI, 웹 UI ⭐ NEW
- **Spring Boot 웹 서버**: 브라우저에서 편리하게 사용 ⭐ NEW
- **웹에서 테스트 실행**: 생성된 테스트를 브라우저에서 바로 실행 및 결과 확인 ⭐ NEW
- Java 소스 코드 파싱 및 if문 추출
- **디렉토리 또는 개별 파일 단위 처리**
- **getter/setter 메서드를 사용한 조건문 지원**
- **if-else-if 체인 감지 및 상호 배타적 조건 처리**
- 조건문에 사용된 변수 및 값 식별
- **대표값 기반 최적화된 테스트 케이스 생성**
- **생성자 자동 인식 및 객체 생성**
- **바로 실행 가능한 JUnit 5 테스트 코드 생성**
- **테스트 실행 결과 자동 출력 (입력/출력 데이터)**
- **Eclipse/IntelliJ 통합 지원**

## 요구사항

- Java 11 이상 (Java 17 권장)
- Maven 3.x (선택사항 - Maven 없이도 실행 가능)
- 웹 모드 사용 시: Spring Boot 2.7.x (자동 포함)

## 설치 및 빌드

### Maven 사용 시

```bash
# 의존성 설치 및 빌드
mvn clean install

# 컴파일만 수행
mvn compile
```

### Maven 미설치 시 (Eclipse 등 IDE 사용)

프로젝트를 Eclipse/IntelliJ에서 열면 자동으로 빌드됩니다.

## 사용 방법

이 도구는 **3가지 방식**으로 실행할 수 있습니다:

### 실행 방법 1: GUI 모드 (File Chooser) ⭐ NEW

**가장 쉬운 방법** - 파일 선택 다이얼로그 사용

1. **Main.java** 열기 (`src/main/java/com/testgen/Main.java`)
2. **우클릭** → **Run As** → **Java Application** (인수 없이 실행)
3. File Chooser 다이얼로그에서:
   - **소스 파일/디렉토리 선택**: Java 파일 또는 디렉토리 선택
   - **테스트 디렉토리 선택**: 테스트가 생성될 디렉토리 선택
4. 자동으로 테스트 코드 생성!

### 실행 방법 2: CLI 모드 (커맨드라인)

**Eclipse에서 인수로 실행:**

1. **Main.java** 열기
2. **우클릭** → **Run As** → **Run Configurations...**
3. **Arguments** 탭에서 입력:
   ```
   # 디렉토리 전체 처리
   src/main/java/com/example src/test/java

   # 또는 특정 파일만 처리
   src/main/java/com/example/Calculator.java src/test/java
   ```
4. **Run** 클릭

**Maven으로 실행:**

```bash
# 디렉토리 전체 처리
mvn exec:java -Dexec.mainClass="com.testgen.Main" \
  -Dexec.args="src/main/java/com/example src/test/java"

# 특정 파일만 처리
mvn exec:java -Dexec.mainClass="com.testgen.Main" \
  -Dexec.args="src/main/java/com/example/Calculator.java src/test/java"
```

### 실행 방법 3: 웹 서버 모드 ⭐ NEW

**브라우저에서 사용** - Spring Boot 내장 웹 서버

**실행:**

1. **Main.java** 우클릭 → **Run As** → **Spring Boot App**

   또는

   **Run Configurations...** → **Arguments** 탭 → `--web` 입력 → **Run**

2. Console에서 서버 시작 확인:
   ```
   Started Main in x.xxx seconds (JVM running for x.xxx)
   ```

3. **브라우저 열기** → `http://localhost:8080` 접속

4. **웹 UI에서 사용:**
   - **소스 파일 또는 디렉토리 경로** 입력
     - 예: `D:\GitHub\TestGenerator\src\main\java\com\example\Calculator.java`
   - **테스트 디렉토리 경로** 입력
     - 예: `D:\GitHub\TestGenerator\src\test\java`
   - **테스트 생성** 버튼 클릭
   - 결과 확인 (성공/실패 개수, 생성된 파일 목록)
   - **▶ 테스트 실행** 버튼 클릭 (테스트 생성 후 나타남) ⭐ NEW
   - 실행 결과 확인 (전체/통과/실패 개수, 각 테스트 클래스별 결과)

**서버 중지:**
- Console 창의 빨간 사각형(Stop) 버튼 클릭

**장점:**
- ✅ GUI로 쉽게 사용
- ✅ 여러 파일 연속 처리 가능
- ✅ 결과 즉시 확인
- ✅ 원격 서버에서도 실행 가능
- ✅ 생성된 테스트를 바로 실행 가능 ⭐ NEW
- ✅ 테스트 결과를 브라우저에서 확인 ⭐ NEW

---

**주의**: 모든 모드에서 **디렉토리 또는 파일 단위**로 실행됩니다.
- 소스 경로: 디렉토리 또는 Java 파일
  - 디렉토리: 하위 디렉토리 포함 모든 Java 파일 처리
  - 파일: 해당 파일만 처리
- 테스트 경로: 테스트 생성 디렉토리

### Java 코드에서 사용 (레거시)

```java
import com.testgen.Main;

public class TestGenerator {
    public static void main(String[] args) throws IOException {
        Main.generateTestForFile(
            "src/main/java/com/example/Calculator.java",
            "src/test/java/com/example/CalculatorTest.java"
        );
    }
}
```

## 지원하는 조건문 패턴

### 1. 비교 연산자
```java
if (age > 18) { }
if (count == 0) { }
if (price >= 100) { }
```

### 2. Getter/Setter 메서드 ⭐ NEW
```java
if (getAge() > 18) { }
if (person.getName().equals("Admin")) { }
if (product.getPrice() >= 100.0) { }
if (isActive()) { }
```

### 3. 논리 연산자
```java
if (age > 18 && isValid) { }
if (getAge() > 18 && isActive()) { }
if (count < 10 || status.equals("premium")) { }
```

### 4. Boolean 변수
```java
if (isActive) { }
if (!isDeleted) { }
if (hasPermission()) { }
```

### 5. 복합 조건
```java
if ((age > 18 && country.equals("USA")) || isPremium) { }
if (getAge() >= 65 && getSalary() > 50000.0) { }
```

## 예제

### 예제 1: 기본 변수 사용 (Calculator.java)

```java
package com.example;

public class Calculator {
    public String evaluateNumber(int number, boolean isPositive) {
        if (number > 0 && isPositive) {
            return "Positive and valid";
        }

        if (number < 0) {
            return "Negative";
        }

        if (number == 0) {
            return "Zero";
        }

        return "Unknown";
    }
}
```

### 생성된 테스트 코드 ⭐ NEW (실행 가능)

```java
package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.*;

public class CalculatorTest {
    private Calculator target = new Calculator();

    @Test
    @DisplayName("number=0, isPositive=true")
    public void testEvaluateNumber_Case1() {
        // Given
        int number = 0;
        boolean isPositive = true;

        // When
        String result = target.evaluateNumber(number, isPositive);
        System.out.println("[Test] evaluateNumber - Case 1: " + "number=" + number + ", " + "isPositive=" + isPositive + " → result=" + result);

        // Then
        assertNotNull(result);
        // TODO: 예상 결과 확인 (필요시 수정)
    }

    @Test
    @DisplayName("number=1, isPositive=true")
    public void testEvaluateNumber_Case2() {
        // Given
        int number = 1;
        boolean isPositive = true;

        // When
        String result = target.evaluateNumber(number, isPositive);
        System.out.println("[Test] evaluateNumber - Case 2: " + "number=" + number + ", " + "isPositive=" + isPositive + " → result=" + result);

        // Then
        assertNotNull(result);
        // TODO: 예상 결과 확인 (필요시 수정)
    }

    // ... 추가 테스트 케이스들

    @AfterAll
    static void printTestSummary() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("Total test cases executed: 6");
        System.out.println("========================================");
    }
}
```

**특징:**
- ✅ 바로 실행 가능한 코드 생성
- ✅ 입력/출력 데이터 한 줄 출력
- ✅ 전체 테스트 케이스 수 자동 출력

### 예제 2: Getter/Setter 사용 (Person.java) ⭐ NEW

```java
package com.example;

public class Person {
    private int age;
    private String name;
    private double salary;
    private boolean active;

    public Person(int age, String name, double salary, boolean active) {
        this.age = age;
        this.name = name;
        this.salary = salary;
        this.active = active;
    }

    public int getAge() { return age; }
    public String getName() { return name; }
    public double getSalary() { return salary; }
    public boolean isActive() { return active; }

    public String checkStatus() {
        if (getAge() > 18) {
            return "Adult";
        }
        if (getAge() < 13) {
            return "Child";
        }
        if (isActive()) {
            return "Active User";
        }
        if (getAge() >= 65 && getSalary() > 50000.0) {
            return "Senior with good salary";
        }
        return "Unknown";
    }
}
```

### 생성된 테스트 코드

```java
public class PersonTest {
    private Person target;

    @Test
    @DisplayName("getAge()=19")
    public void testCheckStatus_Case1() {
        // Given
        target = new Person(19, "test", 0.0, false);  // ✅ 생성자로 객체 생성

        // When
        String result = target.checkStatus();
        System.out.println("[Test] checkStatus - Case 1: → result=" + result);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("getAge()=12")
    public void testCheckStatus_Case2() {
        // Given
        target = new Person(12, "test", 0.0, false);  // ✅ 다른 age 값

        // When
        String result = target.checkStatus();
        System.out.println("[Test] checkStatus - Case 2: → result=" + result);

        // Then
        assertNotNull(result);
    }
}
```

**특징:**
- ✅ **Getter 메서드 자동 인식** (`getAge()`, `isActive()`, `getSalary()`)
- ✅ **생성자 자동 감지 및 객체 생성**
- ✅ **각 테스트마다 다른 값으로 객체 생성**

## 실행 결과 예제

### 1. 테스트 생성 시

**디렉토리 전체 처리:**
```
=== TestGenerator 시작 ===
테스트 디렉토리: D:\GitHub\TestGenerator\TestGenerator\src\test\java

디렉토리 모드
소스 디렉토리: D:\GitHub\TestGenerator\TestGenerator\src\main\java\com\example
발견된 Java 파일: 1개

처리 중: Calculator.java
  생성 완료: src\test\java\com\example\CalculatorTest.java

=== 완료 ===
성공: 1개
실패: 0개
```

**특정 파일만 처리:**
```
=== TestGenerator 시작 ===
테스트 디렉토리: D:\GitHub\TestGenerator\TestGenerator\src\test\java

단일 파일 모드
소스 파일: D:\GitHub\TestGenerator\TestGenerator\src\main\java\com\example\Calculator.java
발견된 Java 파일: 1개

처리 중: Calculator.java
  생성 완료: src\test\java\com\example\CalculatorTest.java

=== 완료 ===
성공: 1개
실패: 0개
```

### 2. 테스트 실행 시 ⭐ NEW

```
[Test] checkPermission - Case 1: age=18, role=admin → result=true
[Test] checkPermission - Case 2: age=13, role=user → result=true
[Test] evaluateNumber - Case 1: number=1, isPositive=true → result=Positive and valid
[Test] evaluateNumber - Case 2: number=0, isPositive=false → result=Zero
[Test] evaluateNumber - Case 3: number=-1, isPositive=false → result=Negative
[Test] calculateDiscount - Case 1: quantity=101, price=1001.0, isMember=true → result=0.28
[Test] calculateDiscount - Case 2: quantity=101, price=1001.0, isMember=false → result=0.23
... (중략) ...

========================================
Total test cases executed: 20
========================================
```

**각 테스트의 입력 데이터와 결과를 한눈에 확인할 수 있습니다!**

## 프로젝트 구조

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       ├── testgen/
│   │       │   ├── Main.java                       # 메인 실행 클래스 (Spring Boot)
│   │       │   ├── Version.java                    # 버전 관리 annotation
│   │       │   ├── controller/
│   │       │   │   └── TestGeneratorController.java # 웹 컨트롤러
│   │       │   ├── analyzer/
│   │       │   │   └── JavaSourceAnalyzer.java     # Java 소스 분석기
│   │       │   ├── generator/
│   │       │   │   └── JUnitTestGenerator.java     # 테스트 코드 생성기
│   │       │   └── model/
│   │       │       ├── ConditionInfo.java          # 조건 정보 모델
│   │       │       └── TestCase.java               # 테스트 케이스 모델
│   │       └── example/
│   │           └── Calculator.java                 # 예제 클래스
│   └── resources/
│       ├── templates/
│       │   └── index.html                          # 웹 UI (Thymeleaf)
│       ├── application.properties                  # Spring Boot 설정
│       └── version.properties                      # 버전 정보
└── test/
    └── java/
        └── com/
            └── example/
                └── CalculatorTest.java             # 생성된 테스트 (예제)
```

## 작동 과정

### 전체 흐름

```
┌─────────────────┐
│  Java 소스 파일  │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  JavaParser     │ ◄─── 1. 소스 코드 파싱
│  (구문 분석)     │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  AST 순회        │ ◄─── 2. if문 노드 탐색
│  (IfStmt 추출)   │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  조건식 분석      │ ◄─── 3. 변수, 연산자, 값 추출
│  (Expression)    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  경계값 생성      │ ◄─── 4. BVA 적용
│  (Boundary)      │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  조합 생성        │ ◄─── 5. 카르테시안 곱
│  (Cartesian)     │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  JUnit 코드 생성 │ ◄─── 6. 테스트 메서드 생성
└─────────────────┘
```

### 단계별 설명

#### 1단계: 입력 처리 (Main.java)

```bash
java Main src/main/java/Calculator.java src/test/java
```

- 커맨드라인 인자 처리 (소스 경로, 테스트 출력 경로)
- 디렉토리 또는 단일 파일 모드 선택
- 각 Java 파일에 대해 분석 시작

#### 2단계: 소스 분석 (JavaSourceAnalyzer.java)

**파일 파싱:**
- JavaParser로 소스 코드를 AST(Abstract Syntax Tree)로 변환
- 패키지명, 클래스명 추출
- 생성자 정보 수집 (파라미터가 가장 많은 생성자 선택)

**메서드별 if문 탐색:**
- 각 메서드 내의 모든 if문 찾기
- if-else-if 체인 감지 및 그룹화

**조건식 분석:**
```java
// 입력 코드
if (age >= 18 && isPremium)

// 추출 결과
- 변수: age, 연산자: >=, 값: 18, 타입: int
- 변수: isPremium, 연산자: ==, 값: true, 타입: boolean
```

#### 3단계: 테스트 케이스 생성 (JUnitTestGenerator.java)

**경계값 분석 (BVA):**
```
조건: age >= 18
생성되는 값: 17, 18, 19, 0

조건: isPremium (boolean)
생성되는 값: true, false
```

**if-else-if 체인 최적화:**
```java
// 이런 코드가 있으면
if (quantity > 100) { }
else if (quantity > 50) { }
else if (quantity > 10) { }

// 체인으로 그룹화하여
// 각 브랜치당 대표값 1개씩만 생성
// → 테스트 수 대폭 감소 (84개 → 20개)
```

**카르테시안 곱:**
```
변수 조합:
age = [17, 18, 19]
isPremium = [true, false]

결과: 3 × 2 = 6개 테스트 케이스
1. age=17, isPremium=true
2. age=17, isPremium=false
3. age=18, isPremium=true
4. age=18, isPremium=false
5. age=19, isPremium=true
6. age=19, isPremium=false
```

#### 4단계: 테스트 코드 생성

JUnit 5 테스트 파일 생성:

```java
@Test
@DisplayName("age=18, isPremium=true")
public void testCheckAccess_Case1() {
    // Given
    int age = 18;
    boolean isPremium = true;

    // When
    boolean result = target.checkAccess(age, isPremium);
    System.out.println("[Test] checkAccess - Case 1: age=18, isPremium=true → result=true");

    // Then
    assertNotNull(result);
}
```

**특별한 기능:**
- **생성자 자동 인식**: 파라미터가 있는 생성자를 감지하여 객체 생성 코드 생성
- **Getter/Setter 처리**: `getAge()` → `age` 필드로 매핑하여 생성자에 전달
- **입력/출력 로깅**: 각 테스트 실행 시 입력 데이터와 결과 출력

#### 5단계: 출력

생성된 테스트 파일:
```
src/test/java/com/example/CalculatorTest.java
```

### 실행 예제

```java
// 입력: Calculator.java
public class Calculator {
    public String evaluateNumber(int number, boolean isPositive) {
        if (number > 0 && isPositive) {
            return "Positive and valid";
        }
        if (number < 0) {
            return "Negative";
        }
        return "Unknown";
    }
}
```

**처리 과정:**
1. if문 2개 감지
2. 조건 추출: `number > 0`, `isPositive`, `number < 0`
3. 값 생성: number=[-1,0,1], isPositive=[true,false]
4. 조합: 3 × 2 = 6개 테스트 생성
5. JUnit 코드 작성

### 핵심 아키텍처

```
                   ┌─────────────────────────────┐
                   │     실행 방법 선택           │
                   └──────────┬──────────────────┘
                              │
            ┌─────────────────┼─────────────────┐
            │                 │                 │
            ▼                 ▼                 ▼
    ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
    │  GUI 모드    │  │  CLI 모드    │  │  웹 모드     │
    │ (File Choose)│  │ (Arguments)  │  │ (Browser)    │
    └──────┬───────┘  └──────┬───────┘  └──────┬───────┘
           │                 │                 │
           └─────────────────┼─────────────────┘
                             ▼
                   ┌───────────────────┐
                   │   Main.java       │
                   │ (Spring Boot App) │
                   └─────────┬─────────┘
                             │
            ┌────────────────┼────────────────┐
            ▼                                 ▼
    ┌──────────────────┐            ┌─────────────────────┐
    │TestGenerator     │            │  Web Controller     │
    │Controller        │            │  (REST Endpoint)    │
    │(웹 요청 처리)    │            └─────────────────────┘
    └──────┬───────────┘
           │
           ▼
    ┌────────────────────┐      ┌────────────────────┐
    │JavaSourceAnalyzer  │ ───> │JUnitTestGenerator  │
    └────────────────────┘      └────────────────────┘
       조건 추출                     테스트 생성
            │
            ▼
    ┌──────────────┐
    │ ConditionInfo│ ← 데이터 모델
    │  TestCase    │
    └──────────────┘
```

## 주요 클래스 설명

### JavaSourceAnalyzer
- JavaParser 라이브러리를 사용하여 Java 소스 코드 파싱
- if문 추출 및 조건식 분석
- 변수, 연산자, 값 식별

### JUnitTestGenerator
- 모든 변수 값 조합 생성 (카르테시안 곱)
- 경계값 추가 (boundary value analysis)
- JUnit 5 테스트 코드 생성

### ConditionInfo
- if문의 조건 정보 저장
- 변수별 조건 및 타입 정보 관리

### TestCase
- 각 테스트 케이스의 변수 값 조합 저장
- 테스트 설명 생성

## 테스트 생성 전략 ⭐ NEW

### 현재 전략: 대표값 기반 테스트 (v2.0)

**목표:** 최소한의 테스트로 모든 분기 커버

**규칙:**
1. **if-else-if 체인**: 각 브랜치당 대표값 1개
2. **독립적인 if문**: 조건을 만족하는 대표값 1개
3. **boolean 변수**: true/false 둘 다 테스트
4. **경계값 분석**: 제거 (과도한 테스트 방지)

**예시:**
```java
if (quantity > 100)      // 대표값: 101
else if (quantity > 50)  // 대표값: 51
else if (quantity > 10)  // 대표값: 11

if (isMember)            // true, false
if (price > 1000)        // 대표값: 1001
```
→ 테스트 수: 3 (체인) × 2 (boolean) × 1 (price) = **6개**

**장점:**
- ✅ 모든 분기 커버
- ✅ 관리 가능한 테스트 수 (84개 → 20개)
- ✅ 중복 제거

## 제한사항

- 메서드 체이닝 분석 제한적 (`getName().substring(0,1)` 등)
- 복잡한 메서드 호출 결과 분석 제한적 (`role.equals("admin")` 일부 지원)
- 객체 필드 직접 접근 시 타입 추론 제한적

## 최근 개선 사항 ⭐

### v2.4 - 웹에서 테스트 실행 기능 추가 ⭐ NEW
- ✅ **웹 UI에서 테스트 실행**: 생성된 테스트를 브라우저에서 바로 실행
- ✅ **JUnit Platform Launcher 통합**: 프로그래매틱 테스트 실행
- ✅ **Custom ClassLoader**: target/test-classes 동적 로딩
- ✅ **실시간 결과 표시**: 전체/통과/실패 테스트 수 및 상세 결과
- ✅ **테스트 클래스 자동 발견**: 생성된 모든 테스트 파일 자동 탐지 및 실행

### v2.3 - 웹 UI 및 GUI 모드 추가
- ✅ **Spring Boot 웹 서버 모드**: 브라우저에서 사용 가능
- ✅ **GUI File Chooser 모드**: 파일 선택 다이얼로그로 쉽게 실행
- ✅ **3가지 실행 방법**: GUI, CLI, Web 모두 지원
- ✅ **웹 UI**: 깔끔한 인터페이스, 실시간 결과 확인
- ✅ **융통성 있는 실행**: 이클립스 직접 실행 + 웹 환경 실행
- ✅ **JUnit 설정 최적화**: junit-jupiter 전체 패키지 포함

### v2.2 - Getter/Setter 지원 및 생성자 자동 처리
- ✅ **Getter/Setter 메서드를 조건문에 사용 가능** (`getAge() > 18`)
- ✅ **생성자 자동 인식 및 파라미터로 객체 생성**
- ✅ **메서드 이름에서 타입 추론** (`getAge()` → int, `getName()` → String)
- ✅ **객체 타입 파라미터 자동 생성** (`Person other` → `new Person(...)`)
- ✅ **메서드 체이닝 필터링** (`getName().length()` 무시, `getName()` 사용)

### v2.1 - 파일 단위 처리 지원
- ✅ 디렉토리 또는 개별 파일 모두 처리 가능
- ✅ 특정 파일만 테스트 코드 생성 기능 추가

### v2.0 - 실행 가능한 테스트 코드 생성
- ✅ TODO 주석 제거, 바로 실행 가능한 코드 생성
- ✅ 입력/출력 데이터 한 줄 출력
- ✅ 전체 테스트 케이스 수 자동 출력
- ✅ Eclipse 실행 방법 추가
- ✅ Maven 없이 실행 가능 (`run-direct.bat`)
- ✅ 테스트 생성 전략 최적화 (84개 → 20개)

### v1.1 - if-else-if 체인 지원
이전 버전에서는 모든 if문을 독립적으로 처리하여 불필요한 테스트 케이스가 생성되었습니다.

**개선:**
- `ConditionInfo`: 체인 인덱스, 상호 배타성 플래그 추가
- `JavaSourceAnalyzer`: if-else-if 체인 자동 감지
- `JUnitTestGenerator`: 브랜치별 조합 생성 로직

## 향후 개선 사항

- [x] ~~if-else-if 체인 지원~~ ✅ **완료 (v1.1)**
- [x] ~~실행 가능한 테스트 코드 생성~~ ✅ **완료 (v2.0)**
- [x] ~~테스트 개수 최적화~~ ✅ **완료 (v2.0)**
- [x] ~~Getter/Setter 메서드 지원~~ ✅ **완료 (v2.2)**
- [x] ~~생성자 자동 인식~~ ✅ **완료 (v2.2)**
- [ ] 메서드 체이닝 완전 지원 (`getName().substring(0,1)` 등)
- [ ] 복잡한 메서드 호출 분석 개선 (`role.equals("admin")` 등)
- [ ] 예상 결과 자동 생성
- [ ] Switch문 지원
- [ ] 삼항 연산자 지원
- [ ] Mockito 통합
- [ ] 테스트 커버리지 리포트 생성

## 라이선스

MIT License
