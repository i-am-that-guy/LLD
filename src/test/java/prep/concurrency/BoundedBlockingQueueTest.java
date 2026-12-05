package prep.concurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

class BoundedBlockingQueueTest {
    private static final int RUNS = 20;
    private static final int THREADS_PER_SIDE = 3;
    private static final int ITEMS_PER_THREAD = 1_000;
    private static final int TOTAL_ITEMS = THREADS_PER_SIDE * ITEMS_PER_THREAD;
    private static final int CAPACITY = 10;

    @Test
    void transfersEveryItemWithoutExceedingCapacity() throws InterruptedException {
        for (int run = 1; run <= RUNS; run++) {
            runOnce(run);
        }
    }

    private static void runOnce(int run) throws InterruptedException {
        BoundedBlockingQueue<Integer> queue = new BoundedBlockingQueue<>(CAPACITY);
        AtomicReference<Throwable> threadError = new AtomicReference<>();
        List<Thread> threads = new ArrayList<>();
        List<List<Integer>> consumerResults = new ArrayList<>();

        // 3 Producers: 0–999, 1000–1999, 2000–2999
        for (int p = 0; p < THREADS_PER_SIDE; p++) {
            int start = p * ITEMS_PER_THREAD;
            Thread producer = new Thread(() -> {
                try {
                    for (int i = 0; i < ITEMS_PER_THREAD; i++) {
                        queue.put(start + i);
                    }
                } catch (Throwable t) {
                    threadError.compareAndSet(null, t);
                }
            }, "producer-" + p);
            threads.add(producer);
        }

        // 3 Consumers: each takes 1,000 items into its own private list
        for (int c = 0; c < THREADS_PER_SIDE; c++) {
            List<Integer> taken = new ArrayList<>(ITEMS_PER_THREAD);
            consumerResults.add(taken);
            Thread consumer = new Thread(() -> {
                try {
                    for (int i = 0; i < ITEMS_PER_THREAD; i++) {
                        taken.add(queue.take());
                    }
                } catch (Throwable t) {
                    threadError.compareAndSet(null, t);
                }
            }, "consumer-" + c);
            threads.add(consumer);
        }

        try {
            for (Thread thread : threads) {
                thread.setDaemon(true);
                thread.start();
            }

            for (Thread thread : threads) {
                thread.join(5_000);
                if (thread.isAlive()) {
                    throw new AssertionError("Run " + run + " timed out (possible deadlock) on " + thread.getName());
                }
            }
        } finally {
            threads.forEach(Thread::interrupt);
        }

        if (threadError.get() != null) {
            throw new AssertionError("Run " + run + " failed with worker exception", threadError.get());
        }

        if (queue.getMaxObservedSize() > CAPACITY) {
            throw new AssertionError("Run " + run + " exceeded capacity: " + queue.getMaxObservedSize());
        }

        int[] counts = new int[TOTAL_ITEMS];
        for (List<Integer> list : consumerResults) {
            for (int item : list) {
                counts[item]++;
            }
        }
        for (int i = 0; i < TOTAL_ITEMS; i++) {
            if (counts[i] != 1) {
                throw new AssertionError("Run " + run + ": item " + i + " taken " + counts[i] + " times");
            }
        }
    }
}
