package io.concurrency.section6;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class CriticalSectionExampleTest {
    private static int counter = 0;

    @Test
    @DisplayName("critical section: synchronized로 임계영역을 보호.")
    void critical_section_with_synchronized() throws InterruptedException {

        Runnable runnable = () -> {
            for (int i = 0; i < 100000; i++) {
                synchronized (this) {
                    counter++;
                }
            }
        };

        Thread t1 = new Thread(runnable, "t1");
        Thread t2 = new Thread(runnable, "t2");

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        assertEquals(200000, counter);
    }

    private static int sharedResource = 0;

    @Test
    @DisplayName("race condition 발생.")
    void race_condition() throws InterruptedException {
        // 스레드 100개를 생성하여 공유 리소스를 동시에 증가시킴.
        Thread[] threads = new Thread[100];

        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10000; j++) {
                    sharedResource++;
                }
            });
            threads[i].start();
        }

        // 모든 스레드가 작업을 완료할 때까지 기다림.
        for(int i = 0; i < threads.length; i++) {
            threads[i].join();
        }

        assertNotEquals(10000 * 100 , sharedResource);

    }


}
