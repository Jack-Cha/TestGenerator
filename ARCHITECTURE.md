# 아키텍처 및 작동 원리

## 시스템 개요

이 도구는 **정적 코드 분석**을 통해 Java 소스 코드의 if문을 추출하고, **조합 테스트 기법**을 적용하여 모든 분기를 커버하는 테스트 코드를 자동 생성합니다.

## 처리 흐름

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

## 핵심 컴포넌트

### 1. JavaSourceAnalyzer

**역할:** Java 소스 코드를 파싱하고 if문의 조건을 추출

**주요 기능:**
- `analyzeFile()`: Java 파일 파싱
- `analyzeMethod()`: 메서드 내 if문 탐색
- `extractConditions()`: 조건식에서 변수/값 추출

**사용 라이브러리:**
- JavaParser: Java 소스를 AST(Abstract Syntax Tree)로 변환

**처리 과정:**

```java
// 입력
if (age >= 18 && isPremium)

// 추출 결과
ConditionInfo {
    expression: "age >= 18 && isPremium"
    variableConditions: [
        { name: "age", operator: ">=", value: "18", type: "int" },
        { name: "isPremium", operator: "==", value: "true", type: "boolean" }
    ]
}
```

**지원하는 표현식:**

1. **이항 연산자 (BinaryExpr)**
   ```java
   age > 18          // 비교
   age >= 18 && valid // 논리 AND
   price < 100 || vip // 논리 OR
   ```

2. **단항 연산자 (UnaryExpr)**
   ```java
   !isDeleted        // 논리 NOT
   ```

3. **변수 (NameExpr, FieldAccessExpr)**
   ```java
   isActive          // boolean 변수
   user.isAdmin      // 필드 접근
   ```

4. **메서드 호출 (MethodCallExpr)**
   ```java
   user.hasPermission() // 메서드 결과
   ```

### 2. JUnitTestGenerator

**역할:** 추출된 조건 정보로부터 테스트 케이스 생성

**주요 기능:**
- `generateTestCases()`: 모든 조합의 테스트 케이스 생성
- `collectVariableValues()`: 각 변수의 가능한 값 수집
- `addBoundaryValues()`: 경계값 추가
- `generateCombinations()`: 카르테시안 곱 계산
- `generateTestCode()`: JUnit 코드 작성

**알고리즘:**

#### 1) 경계값 분석 (BVA - Boundary Value Analysis)

```java
// 조건: age >= 18
// 자동 생성되는 값:
[17, 18, 19, 0]
```

각 타입별 경계값:
- **int/long**: value-1, value, value+1, 0
- **double**: value-1.0, value, value+1.0
- **boolean**: true, false
- **String**: 원본값, "", null

#### 2) 카르테시안 곱 (Cartesian Product)

모든 변수 값의 조합을 생성:

```
변수들:
  age = [17, 18, 19]
  isPremium = [true, false]

조합 (3 × 2 = 6가지):
  1. age=17, isPremium=true
  2. age=17, isPremium=false
  3. age=18, isPremium=true
  4. age=18, isPremium=false
  5. age=19, isPremium=true
  6. age=19, isPremium=false
```

**구현 코드:**

```java
private void generateCombinationsRecursive(
        List<String> variables,
        List<List<String>> valueLists,
        int index,
        Map<String, Object> current,
        List<Map<String, Object>> result) {

    if (index == variables.size()) {
        result.add(new HashMap<>(current));
        return;
    }

    String variable = variables.get(index);
    List<String> values = valueLists.get(index);

    for (String value : values) {
        current.put(variable, parseValue(value));
        generateCombinationsRecursive(variables, valueLists, index + 1, current, result);
    }
}
```

### 3. 데이터 모델

#### ConditionInfo
```java
class ConditionInfo {
    String expression;              // 원본 조건식
    List<VariableCondition> variableConditions; // 추출된 변수 조건들
    int lineNumber;                 // 소스 코드 라인 번호
    int chainIndex;                 // if-else-if 체인 내 위치 (v1.1+)
    boolean isMutuallyExclusive;    // 상호 배타적 여부 (v1.1+)
    String chainId;                 // 체인 그룹 ID (v1.1+)
}
```

#### VariableCondition
```java
class VariableCondition {
    String variableName;  // 변수 이름
    String operator;      // 연산자 (==, !=, >, <, >=, <=)
    String value;         // 비교값
    String type;          // 타입 (int, boolean, String, etc.)
}
```

#### TestCase
```java
class TestCase {
    int caseNumber;                      // 케이스 번호
    Map<String, Object> variableValues;  // 변수별 테스트 값
    String description;                  // 테스트 설명
}
```

## 예제로 보는 전체 흐름

### 입력 코드

```java
public boolean checkAccess(int age, boolean isPremium) {
    if (age >= 18 && isPremium) {
        return true;
    }
    return false;
}
```

### 단계별 처리

#### 1단계: AST 파싱
```
MethodDeclaration
└── IfStmt
    └── BinaryExpr (AND)
        ├── BinaryExpr (GE)
        │   ├── NameExpr: age
        │   └── IntegerLiteral: 18
        └── NameExpr: isPremium
```

#### 2단계: 조건 추출
```
변수 조건:
- age >= 18 (type: int)
- isPremium == true (type: boolean)
```

#### 3단계: 값 생성
```
age 가능한 값: [17, 18, 19, 0]
isPremium 가능한 값: [true, false]
```

#### 4단계: 조합 생성 (4 × 2 = 8개)
```
1. age=17, isPremium=true
2. age=17, isPremium=false
3. age=18, isPremium=true
4. age=18, isPremium=false
5. age=19, isPremium=true
6. age=19, isPremium=false
7. age=0, isPremium=true
8. age=0, isPremium=false
```

#### 5단계: 테스트 코드 생성
```java
@Test
@DisplayName("age=17, isPremium=true")
public void testCheckAccess_Case1() {
    // Given, When, Then...
}

@Test
@DisplayName("age=18, isPremium=true")
public void testCheckAccess_Case2() {
    // Given, When, Then...
}
// ... 총 8개 테스트 메서드
```

## if-else-if 체인 처리 (v1.1+) ⭐

### 문제점

기존 버전에서는 모든 if문을 독립적으로 처리하여, if-else-if 구조의 상호 배타성을 고려하지 못했습니다.

```java
if (quantity > 100) {
    discount = 0.2;
} else if (quantity > 50) {
    discount = 0.1;
} else if (quantity > 10) {
    discount = 0.05;
}
```

**기존 방식:** 3개의 독립적인 if문으로 처리
- quantity > 100
- quantity > 50
- quantity > 10

**결과:** 불필요한 조합 생성
- quantity=101 (첫 번째 조건만 만족해야 하는데 모든 조합 생성)
- quantity=51 (두 번째 조건만 실행되어야 함)

### 해결 방법

#### 1) if-else-if 체인 감지

`JavaSourceAnalyzer`가 if문 순회 시 else 브랜치를 따라가며 체인 전체를 인식:

```java
private List<ConditionInfo> analyzeIfElseChain(IfStmt ifStmt, Set<IfStmt> processed) {
    List<ConditionInfo> chain = new ArrayList<>();
    IfStmt current = ifStmt;
    int chainIndex = 0;
    String chainId = "chain_" + lineNumber;

    while (current != null) {
        // 현재 if/else if 조건 처리
        ConditionInfo info = new ConditionInfo(
            condition, lineNumber, chainIndex,
            true,  // 상호 배타적
            chainId
        );
        chain.add(info);
        chainIndex++;

        // 다음 else 또는 else if 확인
        if (current.getElseStmt().isPresent()) {
            var elseStmt = current.getElseStmt().get();
            if (elseStmt instanceof IfStmt) {
                current = (IfStmt) elseStmt;  // else if로 계속
            } else {
                break;  // else 블록 도달
            }
        } else {
            break;  // 체인 끝
        }
    }

    return chain;
}
```

#### 2) 체인별 그룹화

`JUnitTestGenerator`가 같은 chainId를 가진 조건들을 그룹화:

```java
Map<String, List<ConditionInfo>> groupByChain(List<ConditionInfo> conditions) {
    Map<String, List<ConditionInfo>> chains = new HashMap<>();

    for (ConditionInfo condition : conditions) {
        if (condition.isMutuallyExclusive()) {
            chains.putIfAbsent(condition.getChainId(), new ArrayList<>());
            chains.get(condition.getChainId()).add(condition);
        }
    }

    return chains;
}
```

#### 3) 브랜치별 조합 생성

각 체인에서 한 브랜치씩 선택하여 테스트 생성:

```
체인 1: [if, else if, else if]
체인 2: [if, else if]

생성되는 조합:
- [체인1.if, 체인2.if]
- [체인1.if, 체인2.else_if]
- [체인1.else_if1, 체인2.if]
- [체인1.else_if1, 체인2.else_if]
- [체인1.else_if2, 체인2.if]
- [체인1.else_if2, 체인2.else_if]
```

### 개선 효과

**Before:**
```
if (quantity > 100) { }      → quantity: [99, 100, 101, 0]
else if (quantity > 50) { }  → quantity: [49, 50, 51, 0]
else if (quantity > 10) { }  → quantity: [9, 10, 11, 0]

카르테시안 곱: 4 × 4 × 4 = 64개 케이스 (대부분 중복/무의미)
```

**After:**
```
체인 1개 인식: [quantity > 100, quantity > 50, quantity > 10]

브랜치별 테스트:
- Branch 0 (quantity > 100): quantity=101
- Branch 1 (50 < quantity ≤ 100): quantity=51
- Branch 2 (10 < quantity ≤ 50): quantity=11
- else 경우: quantity=5

결과: 4개의 의미 있는 케이스
```

## 최적화 및 성능

### 복잡도 분석

- **시간 복잡도**: O(n × m^k)
  - n: if문 개수
  - m: 각 변수당 평균 값 개수
  - k: 변수 개수

- **공간 복잡도**: O(m^k)
  - 생성되는 테스트 케이스 수에 비례

### 예제 복잡도

```java
// 3개 변수, 각각 3개 값
if (a > 0 && b > 0 && c > 0)
// 테스트 케이스: 3^3 = 27개

// 4개 변수, 각각 4개 값
if (a > 0 && b > 0 && c > 0 && d > 0)
// 테스트 케이스: 4^4 = 256개
```

### 조합 폭발 방지

너무 많은 테스트가 생성되는 경우:

1. **페어와이즈 테스팅 (Pairwise Testing)** 적용 고려
2. 중요한 경계값만 선택
3. 조건문을 더 작은 단위로 분리

## 확장 가능성

### 현재 지원

- ✅ 기본 비교 연산자
- ✅ 논리 연산자 (&&, ||, !)
- ✅ boolean 변수
- ✅ 기본 타입 (int, double, boolean, String)

### 향후 추가 가능 기능

- 🔲 Switch문 지원
- 🔲 삼항 연산자 (?:)
- 🔲 instanceof 체크
- 🔲 null 체크 패턴
- 🔲 컬렉션 검사 (isEmpty(), contains())
- 🔲 정규표현식 매칭
- 🔲 페어와이즈 테스팅
- 🔲 예상 결과 자동 추론
- 🔲 Mockito 목 객체 생성

## 기술 스택

- **Java**: 11+
- **JavaParser**: 3.25.5 (AST 파싱)
- **JUnit**: 5.10.0 (테스트 프레임워크)
- **Maven**: 빌드 도구

## 참고 자료

- [JavaParser Documentation](https://javaparser.org/)
- [Boundary Value Analysis](https://en.wikipedia.org/wiki/Boundary-value_analysis)
- [Combinatorial Testing](https://csrc.nist.gov/projects/automated-combinatorial-testing-for-software)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
