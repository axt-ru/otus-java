package ru.otus.aop;

public class TestLogging implements TestLoggingInterface {

    @Log
    @Override
    public void calculation(int param1) {}

    @Log
    @Override
    public void calculation(int param1, int param2) {}

    @Override
    public void calculation(int param1, int param2, String param3) {}
}