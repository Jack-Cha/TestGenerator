# 빠른 시작 가이드

## 1분 만에 시작하기

### 1단계: 프로젝트 빌드

```bash
mvn clean compile
```

### 2단계: 예제 실행

Windows:
```bash
run-example.bat
```

또는 직접 실행:
```bash
mvn exec:java -Dexec.mainClass="com.testgen.Main" ^
  -Dexec.args="src/main/java/com/example/Calculator.java com.example Calculator src/test/java/com/example/CalculatorTest.java"
```

### 3단계: 생성된 테스트 코드 확인

생성된 파일 위치: `src/test/java/com/example/CalculatorTest.java`

## 자신의 Java 파일에 적용하기

### 방법 1: 커맨드라인

```bash
mvn exec:java -Dexec.mainClass="com.testgen.Main" ^
  -Dexec.args="<Java파일경로> <패키지명> <클래스명> <출력파일경로>"
```

**실제 예제:**

```bash
mvn exec:java -Dexec.mainClass="com.testgen.Main" ^
  -Dexec.args="src/main/java/com/myapp/UserService.java com.myapp UserService src/test/java/com/myapp/UserServiceTest.java"
```

### 방법 2: Java 코드에서 호출

```java
import com.testgen.Main;

public class MyTestGenerator {
    public static void main(String[] args) {
        try {
            Main.generateTestForFile(
                "src/main/java/com/myapp/UserService.java",
                "com.myapp",
                "UserService",
                "src/test/java/com/myapp/UserServiceTest.java"
            );
            System.out.println("테스트 생성 완료!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

## 생성된 테스트 코드 활용하기

생성된 테스트 코드는 **템플릿**입니다. 다음 단계를 수행하세요:

### 1. TODO 주석 확인

```java
@Test
@DisplayName("number=0, isPositive=true")
public void testEvaluateNumber_Case1() {
    // Given
    // number = 0
    // isPositive = true

    // When
    // TODO: evaluateNumber 메서드 호출 및 결과 확인
    // 예: String result = target.evaluateNumber(0, true);

    // Then
    // TODO: 예상 결과 확인
    // 예: assertEquals("Zero", result);
}
```

### 2. 실제 테스트 코드로 완성

```java
@Test
@DisplayName("number=0, isPositive=true")
public void testEvaluateNumber_Case1() {
    // Given
    int number = 0;
    boolean isPositive = true;

    // When
    String result = target.evaluateNumber(number, isPositive);

    // Then
    assertEquals("Zero", result);
}
```

## 분석 결과 이해하기

프로그램 실행 시 출력되는 정보:

```
=== 분석 결과 ===

Method: evaluateNumber
  Line 8: number > 0 && isPositive
    - Variable: number > 0 (type: int)
    - Variable: isPositive == true (type: boolean)
```

이것은:
- `evaluateNumber` 메서드의
- 8번째 줄에 있는
- `number > 0 && isPositive` 조건에서
- `number` (int 타입)과 `isPositive` (boolean 타입) 변수를 발견했다는 의미입니다.

## 테스트 케이스 생성 방식

### 경계값 분석 (Boundary Value Analysis)

도구는 자동으로 경계값을 생성합니다:

```java
if (age >= 18)
```

생성되는 테스트 값:
- `17` (경계값 - 1)
- `18` (경계값)
- `19` (경계값 + 1)
- `0` (기본값)

### 모든 조합 생성 (Cartesian Product)

```java
if (age >= 18 && isPremium)
```

생성되는 조합:
1. age=17, isPremium=true
2. age=17, isPremium=false
3. age=18, isPremium=true
4. age=18, isPremium=false
5. age=19, isPremium=true
6. age=19, isPremium=false

## 문제 해결

### "파일을 찾을 수 없습니다" 오류

- 경로가 올바른지 확인하세요
- 상대 경로를 사용하는 경우 프로젝트 루트에서 실행하고 있는지 확인하세요

### 테스트가 너무 많이 생성됨

- 복잡한 조건문의 경우 많은 조합이 생성될 수 있습니다
- 필요한 케이스만 선택하여 사용하세요
- 또는 조건을 단순화하는 것을 고려하세요

### 컴파일 오류

```bash
mvn clean compile
```

명령으로 프로젝트를 다시 빌드하세요.

## 다음 단계

1. ✅ 예제 실행으로 동작 확인
2. ✅ 자신의 Java 파일에 적용
3. ✅ 생성된 테스트 코드 커스터마이징
4. ✅ 실제 테스트 실행: `mvn test`

더 자세한 정보는 [README.md](README.md)를 참고하세요.
