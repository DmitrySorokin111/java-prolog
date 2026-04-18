# Инструкция по запуску на Intellij IDEA

1. Установить java 17 и Intellij IDEA
2. Скачать swi-prolog с [официального сайта](https://www.swi-prolog.org/Download.html)
3. Начать установку и добавить prolog в системную переменную PATH (предложит установщик)
4. Запустить IDEA, в ней: Edit Configurations... -> ваша конфигурация -> добавить в VM options строку:

`-Djava.library.path="C:/Program Files/swipl/bin"` (если путь до swi-prolog другой, то поменять)

5. Попробовать запустить проект.
   Если вылезает ошибка:
```
Exception in thread "main" java.lang.UnsatisfiedLinkError: C:\Program Files\swipl\bin\jpl.dll: Не найдена указанная процедура
	at java.base/jdk.internal.loader.NativeLibraries.load(Native Method)
	at java.base/jdk.internal.loader.NativeLibraries$NativeLibraryImpl.open(NativeLibraries.java:388)
	at java.base/jdk.internal.loader.NativeLibraries.loadLibrary(NativeLibraries.java:232)
	at java.base/jdk.internal.loader.NativeLibraries.loadLibrary(NativeLibraries.java:174)
	at java.base/jdk.internal.loader.NativeLibraries.findFromPaths(NativeLibraries.java:315)
	at java.base/jdk.internal.loader.NativeLibraries.loadLibrary(NativeLibraries.java:287)
	at java.base/java.lang.ClassLoader.loadLibrary(ClassLoader.java:2427)
	at java.base/java.lang.Runtime.loadLibrary0(Runtime.java:818)
	at java.base/java.lang.System.loadLibrary(System.java:1993)
	at org.jpl7.JPL.loadNativeLibrary(JPL.java:114)
	at org.jpl7.fli.Prolog.<clinit>(Prolog.java:71)
	at org.jpl7.Query.open(Query.java:369)
	at org.jpl7.Term.textToTerm(Term.java:219)
	at org.jpl7.Query.buildQueryTerm(Query.java:208)
	at org.jpl7.Query.<init>(Query.java:186)
	at com.example.PrologJavaIntegration.consultRules(PrologJavaIntegration.java:67)
	at com.example.PrologJavaIntegration.main(PrologJavaIntegration.java:23)
```
То скорее всего есть конфликтующие dll в PATH. Решить можно следующим образом: Edit Configurations... -> ваша конфигурация -> добавить в Environment variables строку:

`PATH=C:\Program Files\swipl\bin\;C:\Windows\system32\;C:\Windows` (если путь до swi-prolog другой, то поменять)

6. При успешном запуске в консоль должен быть выведен текст:
```
База данных успешно создана.
Сдали экзамен:
'Anna'
'Katya'
'Maria'

Отличники:
'Anna'
'Maria'
```