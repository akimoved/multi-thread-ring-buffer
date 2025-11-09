package com.example;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Потокобезопасный кольцевой буфер с динамическим размером.
 * Поддерживает многопоточный доступ с блокировкой при переполнении или исчерпании.
 *
 * @param <T> Тип элементов, хранимых в буфере
 */
public class MultiThreadRingBuffer<T> {
    private final T[] buffer;
    private final int capacity;
    private int size = 0;
    private int head = 0;
    private int tail = 0;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    /**
     * Создает кольцевой буфер с указанной емкостью.
     *
     * @param capacity максимальное количество элементов в буфере
     */
    @SuppressWarnings("unchecked")
    public MultiThreadRingBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Емкость буфера должна быть положительной");
        }
        this.capacity = capacity;
        this.buffer = (T[]) new Object[capacity];
    }

    /**
     * Добавляет элемент в буфер. Блокируется, если буфер заполнен.
     *
     * @param element элемент для добавления
     * @throws InterruptedException если поток прерван во время ожидания
     */
    public void put(T element) throws InterruptedException {
        lock.lock();
        try {
            while (size == capacity) {
                notFull.await();
            }
            buffer[tail] = element;
            tail = (tail + 1) % capacity;
            size++;
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Извлекает и возвращает элемент из буфера. Блокируется, если буфер пуст.
     *
     * @return извлеченный элемент
     * @throws InterruptedException если поток прерван во время ожидания
     */
    public T take() throws InterruptedException {
        lock.lock();
        try {
            while (size == 0) {
                notEmpty.await();
            }
            T element = buffer[head];
            buffer[head] = null;
            head = (head + 1) % capacity;
            size--;
            notFull.signal();
            return element;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Возвращает текущее количество элементов в буфере.
     *
     * @return количество элементов
     */
    public int size() {
        lock.lock();
        try {
            return size;
        } finally {
            lock.unlock();
        }
    }
}
