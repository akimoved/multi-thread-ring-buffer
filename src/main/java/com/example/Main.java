package com.example;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Демонстрация работы многопоточного кольцевого буфера.
 */
public class Main {
    public static void main(String[] args) throws InterruptedException {
        // Создаем кольцевой буфер с емкостью 10
        MultiThreadRingBuffer<String> buffer = new MultiThreadRingBuffer<>(10);

        // Создаем пул потоков для демонстрации
        ExecutorService executorService = Executors.newFixedThreadPool(4);

        // Производитель: добавляет элементы в буфер
        executorService.submit(() -> {
            try {
                for (int i = 0; i < 50; i++) {
                    buffer.put("Элемент " + i);
                    System.out.println("Добавлен: Элемент " + i);
                    Thread.sleep(100); // Имитация задержки
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Потребитель: извлекает элементы из буфера
        executorService.submit(() -> {
            try {
                for (int i = 0; i < 50; i++) {
                    String item = buffer.take();
                    System.out.println("Извлечен: " + item);
                    Thread.sleep(150); // Имитация обработки
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Завершаем работу пула потоков
        executorService.shutdown();
    }
}
