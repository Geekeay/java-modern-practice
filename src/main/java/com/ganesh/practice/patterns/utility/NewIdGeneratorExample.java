package com.ganesh.practice.patterns.utility;

import java.util.concurrent.atomic.AtomicLong;

public class NewIdGeneratorExample {
    private static final AtomicLong NEXT_ID = new AtomicLong(0);

    private final long id;
    private final String title;

    public NewIdGeneratorExample(String title) {
        this.id = NEXT_ID.incrementAndGet(); // Returns 1, then 2, 3...
        this.title = title;
    }

    public long getId() {
        return id;
    }
}