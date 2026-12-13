package com.ruoyi.framework.sse.core.session;

import org.springframework.lang.NonNull;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 记录发送内容的 {@link SseEmitter}，用于单元测试。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class RecordingSseEmitter extends SseEmitter {

    /**
     * 收集到的消息帧。
     *
     * @since 1.0.0
     */
    public final List<String> frames = new CopyOnWriteArrayList<>();
    /**
     * 并发发送次数。
     *
     * @since 1.0.0
     */
    public final AtomicInteger concurrentSends = new AtomicInteger();
    /**
     * 是否发生并发调用重叠。
     *
     * @since 1.0.0
     */
    public volatile boolean overlapped;
    /**
     * 是否已完成处理。
     *
     * @since 1.0.0
     */
    public volatile boolean completed;
    /**
     * 错误信息。
     *
     * @since 1.0.0
     */
    public volatile Throwable error;
    /**
     * 失败。
     *
     * @since 1.0.0
     */
    public volatile IOException failure;
    /**
     * 发送延迟，单位为毫秒。
     *
     * @since 1.0.0
     */
    public volatile long sendDelayMillis;
    /**
     * 不为空时，send 会等待其放行后再记录，用于模拟发送中的帧。
     *
     * @since 1.0.0
     */
    public volatile CountDownLatch sendBlocker;

    /**
     * 创建 RecordingSseEmitter 实例。
     *
     * @since 1.0.0
     */
    public RecordingSseEmitter() {
        super(60_000L);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void send(@NonNull SseEventBuilder builder) throws IOException {
        if (concurrentSends.incrementAndGet() > 1) {
            overlapped = true;
        }
        try {
            if (failure != null) {
                throw failure;
            }
            CountDownLatch blocker = sendBlocker;
            if (blocker != null && !blocker.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("等待测试释放 SSE 发送线程超时");
            }
            if (sendDelayMillis > 0) {
                Thread.sleep(sendDelayMillis);
            }
            frames.add(render(builder));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
            concurrentSends.decrementAndGet();
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public synchronized void complete() {
        completed = true;
        super.complete();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public synchronized void completeWithError(@NonNull Throwable ex) {
        completed = true;
        error = ex;
        super.completeWithError(ex);
    }

    /**
     * 渲染目标模板并返回输出内容。
     *
     * @param builder 构建器
     * @return 处理后的字符串
     * @since 1.0.0
     */
    public static String render(SseEventBuilder builder) {
        StringBuilder sb = new StringBuilder();
        for (ResponseBodyEmitter.DataWithMediaType data : builder.build()) {
            sb.append(data.getData());
        }
        return sb.toString();
    }

    /**
     * 统计输出的消息帧数。
     *
     * @param prefix 前缀
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    public long countFrames(String prefix) {
        return frames.stream().filter(frame -> frame.contains(prefix)).count();
    }

}
