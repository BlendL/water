package com.youlu.common.utils;

import java.util.concurrent.atomic.AtomicLong;

public class IdUtils {

    // 起始时间戳 (可自定义，越大生成的ID越短)
    private static final long START_TIMESTAMP = 1700000000000L; // 2023-11-15

    // 序列号，用于同一毫秒内自增，保证唯一性
    private static final AtomicLong SEQUENCE = new AtomicLong(0L);

    // 上一次生成ID的毫秒数
    private static volatile long LAST_TIMESTAMP = -1L;

    // 最大序列号值 (12位ID的限制)
    private static final long MAX_SEQUENCE = 999L; // 同一毫秒最多999个ID

    /**
     * 生成12位ID
     * @return long类型12位ID
     */
    public static synchronized long nextId() {
        long timestamp = System.currentTimeMillis();

        if (timestamp < LAST_TIMESTAMP) {
            throw new RuntimeException("系统时钟回拨异常");
        }

        // 同一毫秒内递增序列号
        if (timestamp == LAST_TIMESTAMP) {
            long seq = SEQUENCE.incrementAndGet();
            if (seq > MAX_SEQUENCE) {
                // 当前毫秒序列号用完，等待下一毫秒
                timestamp = waitNextMillis(timestamp);
                SEQUENCE.set(0);
            }
        } else {
            SEQUENCE.set(0);
        }

        LAST_TIMESTAMP = timestamp;

        // 生成12位ID：时间戳后9位 + 序列号3位 = 12位
        String tsPart = String.valueOf(timestamp % 1_000_000_000L); // 保留时间戳后9位
        String seqPart = String.format("%03d", SEQUENCE.get());    // 序列号3位
        return Long.parseLong(tsPart + seqPart);
    }

    private static long waitNextMillis(long currentMillis) {
        long ts = System.currentTimeMillis();
        while (ts <= currentMillis) {
            ts = System.currentTimeMillis();
        }
        return ts;
    }

    // 测试
}
