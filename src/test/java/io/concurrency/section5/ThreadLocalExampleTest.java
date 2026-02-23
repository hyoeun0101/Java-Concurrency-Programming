package io.concurrency.section5;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class ThreadLocalExampleTest {

    private static final ThreadLocal<String> threadLocal = new ThreadLocal<>();

    @Test
    @DisplayName("ThreadLocal은 스레드마다 독립적인 값을 유지한다.")
    void threadLocal_example() {
        new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + ": " + threadLocal.get());
            threadLocal.set("스레드1의 값");
            System.out.println(Thread.currentThread().getName() + ": " + threadLocal.get());
        }, "thread-1").start();

        new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + ": " + threadLocal.get()); // null
            threadLocal.set("스레드2의 값");
            System.out.println(Thread.currentThread().getName() + ": " + threadLocal.get()); // 스레드2의 값
            threadLocal.remove();
            System.out.println(Thread.currentThread().getName() + ": " + threadLocal.get()); // null
        }, "thread-2").start();
    }

    @Test
    @DisplayName("스레드 풀은 스레드를 재사용하기 때문에 ThreadLocal 값이 그대로 유지된다.")
    void threadPool_threadLocal_example() {
        ExecutorService executor = Executors.newFixedThreadPool(2); // 2개의 스레드를 가진 스레드 풀 생성

        // 첫 번째 작업
        executor.submit(() -> {
            threadLocal.set("작업1의 값");
            System.out.println(Thread.currentThread().getName() + ": " + threadLocal.get());
        });

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        for (int i = 0; i < 5; i++) {
            executor.submit(() -> {
                // 스레드 풀의 스레드가 재사용됨. 첫 번째 작업에서 저장한 데이터가 그대로 남아있음.
                System.out.println(Thread.currentThread().getName() + ": " + threadLocal.get());
            });
        }
        executor.shutdown();
    }

    @Test
    @DisplayName("스레드 풀로 스레드를 운용하는 경우 ThreadLocal에 저장된 데이터를 삭제해야 한다.")
    void threadPool_threadLocal_remove_example() {
        ExecutorService executor = Executors.newFixedThreadPool(2); // 2개의 스레드를 가진 스레드 풀 생성

        // 첫 번째 작업
        executor.submit(() -> {
            threadLocal.set("작업1의 값");
            System.out.println(Thread.currentThread().getName() + ": " + threadLocal.get());
            // ThreadLocal에 저장된 데이터 삭제
            threadLocal.remove();
        });

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        for (int i = 0; i < 5; i++) {
            executor.submit(() -> {
                System.out.println(Thread.currentThread().getName() + ": " + threadLocal.get());
            });
        }
        executor.shutdown();
    }


    static InheritableThreadLocal<String> inheritableThreadLocal = new InheritableThreadLocal<>();

    @Test
    @DisplayName("InheritableThreadLocal을 통해 부모 스레드의 ThreadLocal을 자식 스레드에게 상속할 수 있다.")
    void dd() {
        inheritableThreadLocal.set("부모 스레드의 값");

        Thread childThread = new Thread(() -> {
            System.out.println("자식 스레드에서 상속받은 값: " + inheritableThreadLocal.get());

            //자식 스레드에서 값을 변경
            inheritableThreadLocal.set("자식 스레드의 새로운 값");
            System.out.println("자식 스레드에서 설정한 값: " + inheritableThreadLocal.get());
        });

        childThread.start();

        try {
            childThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // 자식 스레드에서 변경한 값은 부모 스레드 값에 영향을 미치지 않음.
        System.out.println("부모 스레드의 값: " + inheritableThreadLocal.get() );

    }
}
