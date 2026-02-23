package io.concurrency.section5;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ThreadGroupExampleTest {
    @Test
    @DisplayName("Thread는 생성 시 지정한 ThreadGroup에 소속된다.")
    void thread_belongs_to_group() throws InterruptedException {
        ThreadGroup currentGroup = Thread.currentThread().getThreadGroup();

        ThreadGroup myGroup = new ThreadGroup("my-group");

        Thread defaultGroupThread = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + "의 스레드 그룹: "
                    + Thread.currentThread().getThreadGroup().getName());
        }, "Thread-default");

        Thread currentGroupThread = new Thread(
                currentGroup,
                () -> System.out.println(Thread.currentThread().getName() + "의 스레드 그룹: "
                        + Thread.currentThread().getThreadGroup().getName()),
                "Thread-main"
        );

        Thread myGroupThread = new Thread(
                myGroup,
                () -> System.out.println(Thread.currentThread().getName() + "의 스레드 그룹: "
                        + Thread.currentThread().getThreadGroup().getName()),
                "Thread-my"
        );

        defaultGroupThread.start();
        currentGroupThread.start();
        myGroupThread.start();

        defaultGroupThread.join();
        currentGroupThread.join();
        myGroupThread.join();

    }



    @Test
    @DisplayName("ThreadGroup.interrupt()는 그룹에 속한 스레드들을 일괄 interrupt 한다.")
    void interrupt_all_threads_in_group() throws InterruptedException {
        ThreadGroup group = new ThreadGroup("group-A");
        AtomicBoolean interrupted = new AtomicBoolean(false);

        Thread thread = new Thread(group, () -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                interrupted.set(true);
            }
        });

        thread.start();

        Thread.sleep(200);
        // 그룹 interrupt
        group.interrupt();

        thread.join(1000);

        assertTrue(interrupted.get());
    }

    @Test
    @DisplayName("ThreadGroup은 부모-자식 관계를 가진다.")
    void parent_child_group_structure() {
        ThreadGroup parent = new ThreadGroup("parent-group");
        ThreadGroup child = new ThreadGroup(parent,"child-group");

        assertEquals("parent-group", child.getParent().getName());
    }

}
