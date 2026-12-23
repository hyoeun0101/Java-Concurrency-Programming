package io.concurrency.section6;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SingleMultiThreadExampleTest {

    @Test
    @DisplayName("싱글 스레드 특징 : 예외가 발생하면 전체 어플리케이션에 영향을 미친다.")
    void single_thread_1() {
        long start = System.currentTimeMillis();

        int sum = 0;
        for (int i = 1; i <= 1000; i++) {
            sum += i;
            try {
                Thread.sleep(1);
                // 예외 발생
                throw new RuntimeException("error");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("합계: " + sum);
        System.out.println("싱글 스레드 처리 시간: " + (System.currentTimeMillis() - start) + "ms");
    }

    @Test
    @DisplayName("싱글 스레드 특징 : 처리시간이 멀티스레드에 비해 오래 걸린다.")
    void single_thread_2() {
        long start = System.currentTimeMillis();

        int sum = 0;
        for (int i = 1; i <= 10000; i++) {
            sum += i;
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("합계: " + sum);
        System.out.println("싱글 스레드 처리 시간: " + (System.currentTimeMillis() - start) + "ms");
    }

    private static int sum = 0;
    private static final Object lock = new Object();

    @Test
    @DisplayName("멀티 스레드 특징: 스레드에서 예외가 발생해도 전체 어플리케이션은 종료되지 않는다.")
    void multi_thread_1() throws InterruptedException {
        long start = System.currentTimeMillis();

        Thread thread1 = new Thread(() -> {
            for (int i = 1; i <= 500; i++) {
                synchronized (lock) {
                sum += i;
                }
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        Thread thread2 = new Thread(() -> {
            for (int i = 501; i <= 1000; i++) {
                synchronized (lock) {
                    sum += i;
                }
                try {
                    Thread.sleep(1);
                    // 예외 발생
                    throw new RuntimeException("error");
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        System.out.println("합계: " + sum);
        System.out.println("멀티 스레드 처리 시간: " + (System.currentTimeMillis() - start) + "ms");
    }

    @Test
    @DisplayName("멀티 스레드 특징: 싱글스레드보다 처리시간이 빠르다.")
    void multi_thread_2() throws InterruptedException {
        // 1~1000 합계를 병렬로 구함.
        long start = System.currentTimeMillis();

        Thread thread1 = new Thread(() -> {
            for (int i = 1; i <= 500; i++) {
                synchronized (lock) {
                    sum += i;
                }
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        Thread thread2 = new Thread(() -> {
            for (int i = 501; i <= 1000; i++) {
                synchronized (lock) {
                    sum += i;
                }
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        System.out.println("합계: " + sum);
        System.out.println("멀티 스레드 처리 시간: " + (System.currentTimeMillis() - start) + "ms");
    }


    @Test
    @DisplayName("멀티 스레드 특징: 동시성 문제가 발생한다.")
    void multi_thread_3() {
        // 1~1000 합계를 병렬로 구함.
        long start = System.currentTimeMillis();

        Thread thread1 = new Thread(() -> {
            for (int i = 1; i <= 5000; i++) {
                sum += i;
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        Thread thread2 = new Thread(() -> {
            for (int i = 5001; i <= 10000; i++) {
                sum += i;
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        thread1.start();
        thread2.start();

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // sum이 50005000이 아닐 수 있음.
        System.out.println("합계: " + sum);
        System.out.println("멀티 스레드 처리 시간: " + (System.currentTimeMillis() - start) + "ms");
    }

}