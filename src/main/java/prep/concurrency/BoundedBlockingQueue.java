package prep.concurrency;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public class BoundedBlockingQueue<T> {
    private final Deque<T> queue;
    private final int capacity;
    private final Object lock = new Object();
    private int maxObservedSize = 0;

    public BoundedBlockingQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        this.queue = new ArrayDeque<>(capacity);
    }

    public void put(T item) throws InterruptedException {
        Objects.requireNonNull(item);
        synchronized (lock) {
            while (queue.size() == capacity) {
                lock.wait();
            }
            queue.addLast(item);
            maxObservedSize = Math.max(maxObservedSize, queue.size());
            lock.notifyAll();
        }
    }

    public T take() throws InterruptedException {
        synchronized (lock) {
            while (queue.isEmpty()) {
                lock.wait();
            }
            lock.notifyAll();
            return queue.removeFirst();
        }

    }
    int getMaxObservedSize() {
        synchronized (lock) {
            return maxObservedSize;
        }
    }
}
