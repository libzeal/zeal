<p align="center">
  <img alt="Zeal Logo" src="/assets/zeal-logo.svg" />
</p>

# Zeal
Zeal is a Java assertion library built on a rich expression language. Simple, extensible, no fuss.

## Adding It
The Maven dependency is:

```xml
<dependency>
    <groupId>io.github.libzeal</groupId>
    <artifactId>zeal</artifactId>
    <version>0.5.0</version>
</dependency>
```

The Gradle dependency is:

```groovy
implementation 'io.github.libzeal:zeal:0.5.0'
```

## Using It
A simple Zeal precondition can be written on a single line:

```java
require(value("foo").isNotNull().isNotBlank());
```

The `value` method creates a [unary expression](https://github.com/libzeal/zeal/blob/main/zeal-logic/src/main/java/io/github/libzeal/zeal/logic/unary/UnaryExpression.java) called a value from the string `foo`, and the `require` method evaluates the expression. The `isNotNull()` and `isNotBlank()` calls add two conditions to the expression that are checked when it is evaluated.

While many other assertion libraries for Java exist, Zeal is designed on the principle that expressions are separated from their evaluation. Thus, the same expression can be evaluated differently -- such as a precondition or a postcondition -- and custom expressions can be supplied to any evaluator. For example, the same expression above can be evaluated as a postcondition using the `ensure` method:

```java
ensure(value("foo").isNotNull().isNotBlank());
```

Likewise, we can evaluate any expression as a precondition:

```java
UnaryExpression<String> expression = // ...
require(expression);
```

## Goals
1. **Simple**: Expressions and evaluators clearly document the developer's intent.
2. **Portable**: Written in JDK 21
3. **Independent**: No external dependencies (other than [jSpecify](https://jspecify.dev/))
4. **Extensible**: Provides expressions for common types, but makes creating new expressions easy

## The Basics
Zeal is based on a few main concepts:
1. Evaluators
2. Expressions

### Evaluators
An evaluator is a method, such as an assertion, that evaluates an expression. Zeal has three basic types of assertions:

```java
confirm(expression)     // Confirmation (simple assertion)
require(expression)     // Precondition
ensure(expression)      // Postcondition
```

All of these are static methods of the following class:

```java
io.github.libzeal.zeal.assertion.Assertions
```

#### Confirmations
A confirmation is the equivalent of a basic `assert` and is created using the `confirm` method, which:
* Throws an `AssertionFailedError` if the expression evaluates to false
* Returns based on the type of expression:
  * `UnaryExpression`: the subject of the expression if the expression evaluates to true
  * Any other `Expression`: nothing (`void`)

`AssertionFailedError` is a subclass of [`AssertionError`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/AssertionError.html). An example of a simple assertion is:

```java
public String processName(String name) {
    
    String firstName = extractFirstName(name);
    
    confirm(value(name).startsWith(firstName));
    
    return "Hello, " + firstName;
}
```

A custom message can be added to the `AssertionFailedError` thrown when the assertion fails:

```java
confirm(value(name).startsWith(firstName), "First name must be first");
```

If the message takes time to create, it can be supplied using a function, which is only called if the assertion fails:

```java
confirm(value(name).startsWith(firstName), () -> "First name must be first in " + name);
```

#### Preconditions
A precondition is created using the `require` method, which:
* Throws a `NullPointerException` (NPE) if the expression fails and the subject is `null`
* Throws a `PreconditionFailedException` if the expression fails for any other reason
* Returns based on the type of expression:
  * `UnaryExpression`: the subject of the expression if the expression evaluates to true
  * Any other `Expression`: nothing (`void`)

An example of a precondition is:

```java
class Credentials {

    private final String username;
    private final String password;

    public Credentials(String username, String password) {
        this.username = require(value(username).isNotNull().isNotBlank());
        this.password = require(value(password).isNotNull().isLongerThan(8), 
            "Password must have sufficient length");
    }

    // ...other methods...
}
```

The [convention](https://stackoverflow.com/q/3881/2403253) is to throw an NPE if an argument is 
`null` when it is expected to be not `null`. Therefore, `require` will throw an NPE if the subject of the expression is `null`. In all other cases, a `PreconditionFailedException` (which is a subclass of 
`IllegalArgumentException`) will be thrown when an expression evaluates to false.

> [!NOTE]
> The JDK throws an NPE for `Objects.requireNonNull()` and this has become the convention. There 
> is controversy about whether an NPE or `IllegalArgumentException` should be thrown. Zeal 
> follows the convention of throwing an NPE.

#### Postconditions
A postcondition is created using the `ensure` method, which:
* Throws a `PostconditionFailedException` if the expression fails for any reason
* Returns based on the type of expression:
  * `UnaryExpression`: the subject of the expression if the expression evaluates to true
  * Any other `Expression`: nothing (`void`)

An example of a postcondition is:

```java
public String createGreeting(String name) {

    String greeting = "Hello, " + name.strip();

    return ensure(value(greeting).isLongerThan(7), "Greeting must include a name");
}
```

#### Custom exceptions
An assertion can throw custom exception using:
* `requireOrThrow`
* `confirmOrThrow`
* `ensureOrThrow`

For example:
```java
requireOrThrow(value(name).isNotBlank(), IllegalNameException::new);
```

The exception is created from the report of the failed assertion, and a constructor with a single `String` argument can be used as a lambda. A full lambda can be used if more configuration is needed, and a message can be added in the same way as with the other assertions:

```java
String bearer = ensureOrThrow(
        value(findBearer(ringId)).isNotNull(),
        "The Ring needs a bearer",
        report -> new RingLostException(report, ringId)
);
```

> [!NOTE]
> The custom exception is thrown if the expression fails for any reason, including if the subject is `null`.

### Expressions
Expressions are the heart of Zeal. An `Expression` is any object that can be evaluated to true or false. Unary expressions are particularly critical for creating Zeal assertions.

#### Unary Expressions
Unary expressions evaluate a single subject. This focus on a single subject allows Zeal assertions to return the 
subject of an evaluation. For example:

```java
String verifiedName = require(value(name).isLongerThan(8));
```

The `value` method wraps a single object into a unary expression. The unary expression it creates has a set of predicates (such as `isLongerThan`) that can be chained and used when evaluating the expression. For example:

```java
require(value("foo").isNotBlank().isLongerThan(8));
```

Two predicates are added to the expression:
1. `isNotBlank()`
2. `isLongerThan(8)`

These predicates are evaluated in order, and all must evaluate to true for the expression to be true (predicates are conjunctive). If any predicate in the chain fails, then all subsequent predicate evaluations are skipped.

#### Nullity
One exception to the rule that predicates are evaluated in order is `isNotNull()`. This predicate is unique because all other predicates depend on it being true. 

For example, if we try to evaluate whether a `Double` is greater than some value, it will fail if the subject is `null` (greater than doesn't make sense for the absence of a value). The evaluation did not fail because the subject was not greater than the supplied value, but because the subject was `null`. 

Therefore, Zeal has a special rule:

> If an expression has a `isNotNull()` predicate, this predicate is evaluated before any other predicate.

This ensures that if an assertion checks whether a subject is `null`, the evaluation fails because the subject is `null`, not for an extraneous reason (such as `isGreaterThan`). If the expression does not contain an `isNotNull` predicate, the first predicate that fails will be considered the source of the failure (since the subject was not explicitly checked for nullity).

## Secrets
Secret data, such as passwords, can be hidden from the output by wrapping a value using the `Secrets.secret` method:

```java
secret(value(password)).isNotNull().isLongerThan(8)
```

The subject, along with any identifying information about the subject, is hidden from the formatted evaluation:

```
isLongerThan[(secret)] failed: expected size > (secret), actual (secret)

Root Cause:
  Expression  : isLongerThan[(secret)]
  Expected    : size > (secret)
  Actual      : (secret)
  Cause trace : String value: (secret) -> isLongerThan[(secret)]

Evaluation:
[F] String value: (secret)
    [T] isNotNull
    [F] isLongerThan[(secret)]  <-- Root cause
```

The following information is masked to keep the secret hidden:
* The value, shown as `(secret)`, or `(null)` if it's null
* Condition parameters, such as the `8` in `isLongerThan(8)`
* Hints and string diffs, which could reveal parts of the secret or its length
* Durations, for the secret and any group that contains it (to avoid leaking quick matches)
* Exception messages thrown by conditions, since exceptions may contain the subject

Note that the following is *not* hidden:
* Manually written text, such as assertion messages or names, like `satisfies("has digit", ...)`
* What a result implies: if `isEqualTo(username)` passes, the `password` is known to match the `username`

> [!WARNING]
> To avoid leaking information, a `secret` must be declared before adding a condition to a `value`. Running the following will throw a `PossibleSecretLeakException`, since adding a condition before declaring a `secret` could already leak subject, such as in the message of an exception when creating the condition:
>
> ```java
> secret(value(password).isNotNull())
> ```
>
> Secrets can also be leaked if they are passed to a condition, rather than declared as a secret value:
>
> ```java
> value(username).isNotEqualTo(password)
> ```
>
> Mark the value being checked instead:
>
> ```java
> secret(value(username)).isNotEqualTo(password)
> ```

## Supported Types
The following types have equivalent values supported in the [values](/zeal-values) module.

### Core
* `Object`
* `String`
* `Enum`
* `Long`
* `Integer`
* `Short`
* `Double`
* `Float`
* `Number`
* `Boolean`
* `Byte`
* `Character`

### Collections
* `Iterable`
* `Iterator`
* `Collection`
* `List`
* `Set`
* `Map`

### Arrays
* `Object[]`
* `boolean[]`
* `char[]`
* `byte[]`
* `short[]`
* `int[]`
* `long[]`
* `float[]`
* `double[]`
