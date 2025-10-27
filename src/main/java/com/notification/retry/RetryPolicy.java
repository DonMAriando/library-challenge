package com.notification.retry;

import com.notification.core.NotificationResult;

import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Retry policy for handling failed notification attempts.
 * Configurable with max attempts, delay, and backoff strategy.
 */
public class RetryPolicy {
    
    private static final Logger logger = Logger.getLogger(RetryPolicy.class.getName());
    
    private final int maxAttempts;
    private final long delayMillis;
    private final double backoffMultiplier;
    private final boolean enabled;

    private RetryPolicy(Builder builder) {
        this.maxAttempts = builder.maxAttempts;
        this.delayMillis = builder.delayMillis;
        this.backoffMultiplier = builder.backoffMultiplier;
        this.enabled = builder.enabled;
    }

    /**
     * Executes a task with retry logic.
     * 
     * @param task The task to execute
     * @return Result of the task execution
     */
    public NotificationResult execute(Supplier<NotificationResult> task) {
        if (!enabled) {
            return task.get();
        }

        NotificationResult lastResult = null;
        long currentDelay = delayMillis;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                lastResult = task.get();
                
                if (lastResult.isSuccess()) {
                    if (attempt > 1) {
                        logger.info("Success after " + attempt + " attempts");
                    }
                    return lastResult;
                }
                
                if (attempt < maxAttempts) {
                    logger.warning("Attempt " + attempt + " failed. Retrying in " + currentDelay + "ms...");
                    Thread.sleep(currentDelay);
                    currentDelay = (long) (currentDelay * backoffMultiplier);
                }
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return NotificationResult.failure("Retry interrupted", e);
            } catch (Exception e) {
                logger.severe("Attempt " + attempt + " threw exception: " + e.getMessage());
                if (attempt == maxAttempts) {
                    return NotificationResult.failure("All retry attempts failed", e);
                }
                try {
                    Thread.sleep(currentDelay);
                    currentDelay = (long) (currentDelay * backoffMultiplier);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return NotificationResult.failure("Retry interrupted", ie);
                }
            }
        }

        return lastResult != null ? lastResult : NotificationResult.failure("All retry attempts exhausted");
    }

    public static Builder builder() {
        return new Builder();
    }

    public static RetryPolicy noRetry() {
        return new Builder().enabled(false).build();
    }

    public static RetryPolicy defaultPolicy() {
        return new Builder().build();
    }

    public static class Builder {
        private int maxAttempts = 3;
        private long delayMillis = 1000;
        private double backoffMultiplier = 2.0;
        private boolean enabled = true;

        public Builder maxAttempts(int maxAttempts) {
            if (maxAttempts < 1) {
                throw new IllegalArgumentException("Max attempts must be at least 1");
            }
            this.maxAttempts = maxAttempts;
            return this;
        }

        public Builder delayMillis(long delayMillis) {
            if (delayMillis < 0) {
                throw new IllegalArgumentException("Delay must be non-negative");
            }
            this.delayMillis = delayMillis;
            return this;
        }

        public Builder backoffMultiplier(double backoffMultiplier) {
            if (backoffMultiplier < 1.0) {
                throw new IllegalArgumentException("Backoff multiplier must be >= 1.0");
            }
            this.backoffMultiplier = backoffMultiplier;
            return this;
        }

        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public RetryPolicy build() {
            return new RetryPolicy(this);
        }
    }
}

