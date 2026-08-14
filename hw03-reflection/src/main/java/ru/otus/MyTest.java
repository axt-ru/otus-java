package ru.otus;

import ru.otus.framework.After;
import ru.otus.framework.Before;
import ru.otus.framework.Test;

public class MyTest {

    @Before
    public void setUp() {
        System.out.println("  before: подготовка");
    }

    @Test
    public void successTest1() {
        System.out.println("  тест 1: 2 + 2 = " + (2 + 2));
    }

    @Test
    public void successTest2() {
        System.out.println("  тест 2: строки склеиваются: " + ("Hello" + " OTUS"));
    }

    @Test
    public void failingTest() {
        throw new RuntimeException("что-то пошло не так!");
    }

    @After
    public void tearDown() {
        System.out.println("  after: уборка");
    }
}