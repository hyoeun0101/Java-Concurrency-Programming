package io.concurrency.section6;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class CpuSyncExampleTest {
    private static int count = 0;
    private static final int ITERATIONS = 100000;
    private final Object lock = new Object();

    @Test
    @DisplayName("동시성 문제 발생, 원자성 보장하지 않음.")
    void cpu_non_synchronize() throws InterruptedException {
        Runnable runnable = () -> {
            for (int i = 0; i < ITERATIONS; i++) {
                count++;
            }
        };
        Thread thread1 = new Thread(runnable);
        Thread thread2 = new Thread(runnable);

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        assertNotEquals(2 * ITERATIONS, count);
    }

    @Test
    @DisplayName("synchronized로 count 변수 동기화")
    void cpu_synchronize() throws InterruptedException {
        Runnable runnable = () -> {
            for (int i = 0; i < ITERATIONS; i++) {
                synchronized (lock) {
                    count++;
                }
            }
        };
        Thread thread1 = new Thread(runnable);
        Thread thread2 = new Thread(runnable);

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        assertEquals(2 * ITERATIONS, count);
    }

}