package ru.otus;

import ru.otus.framework.TestRunner;

public class Main {
    public static void main(String[] args) throws ClassNotFoundException {
        // запуск по ссылке на класс
        TestRunner.run(MyTest.class);
        // запуск по полному имени класса (через Class.forName)
        TestRunner.run("ru.otus.MyTest");
    }
}