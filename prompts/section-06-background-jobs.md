# Section 06 — Background Jobs — Prompts

All Claude prompts used in this section (6 prompts), in lecture order. Each prompt is reproduced verbatim from the course scripts.

## Lecture 18 — Async patterns with @Async, Spring events, and RabbitMQ with Claude

**Prompt 1 — Claude: generate async config with custom thread pool**

```
Generate an async configuration class that enables @Async with a custom thread pool.

Package: com.example.orders.config

Class: AsyncConfig

Requirements:
- @Configuration, @EnableAsync
- Define a TaskExecutor bean named "orderTaskExecutor"
- Use ThreadPoolTaskExecutor with:
  - Core pool size: 5
  - Max pool size: 10
  - Queue capacity: 25
  - Thread name prefix: "order-async-"
  - Rejection policy: CallerRunsPolicy (caller thread runs the task
    if the pool and queue are full — prevents silent task drops)
- Also add @EnableRetry for Spring Retry support

Constraints:
- No Lombok
- Return the executor as TaskExecutor, not Executor
- Add a comment explaining why CallerRunsPolicy is safer than the default
  AbortPolicy for order processing
```

**Prompt 2 — Claude: generate order event and publisher**

```
Generate a Spring event-driven flow for order creation notifications.

1. Create an OrderCreatedEvent record in com.example.orders.domain:
   - orderId: UUID
   - customerId: Long
   - itemCount: int
   - Extends ApplicationEvent? No — use a plain record. Spring 4.2+ supports
     any object as an event.

2. Modify OrderServiceImpl.createOrder() to publish an OrderCreatedEvent
   after saving the order. Inject ApplicationEventPublisher via constructor.

3. Create an OrderNotificationListener in com.example.orders.service:
   - @Component
   - @EventListener method that handles OrderCreatedEvent
   - For now, just log the event: "Order created: {orderId}, customer: {customerId}, items: {itemCount}"
   - Use SLF4J Logger

4. Create an OrderAnalyticsListener in com.example.orders.service:
   - @Component
   - @TransactionalEventListener(phase = AFTER_COMMIT)
   - Log: "Analytics: recording order {orderId} with {itemCount} items"

Constraints:
- No Lombok
- Constructor injection for ApplicationEventPublisher
- The event must be published inside the @Transactional method — the
  TransactionalEventListener fires only after the transaction commits
```

**Prompt 3 — Claude: make notification listener async**

```
Make the OrderNotificationListener async.

Requirements:
- Add @Async("orderTaskExecutor") to the event handler method
- The method must return void (not CompletableFuture — this is fire-and-forget)
- Add a simulated delay: Thread.sleep(2000) to represent an email send
- Log before and after the delay to show it runs on a different thread

Do NOT make the analytics listener async — it should remain synchronous
and transactional.

Constraints:
- The @Async annotation must reference the named executor "orderTaskExecutor"
- Do not use @Async on the class — put it on the method
```

## Lecture 19 — Debugging async failures: using Claude to trace thread pool exhaustion & retries

**Prompt 1 — Claude: diagnose from error logs**

```
I'm seeing this error in my Spring Boot application logs when the system is
under load. The notification listener sometimes fails:

ERROR [order-async-2] c.e.o.s.OrderNotificationListener : Failed to send
  notification for order a1b2c3d4: Connection refused (Connection refused)
ERROR [order-async-3] c.e.o.s.OrderNotificationListener : Failed to send
  notification for order e5f6a7b8: Connection refused (Connection refused)
WARN  [order-async-1] o.s.a.i.SimpleAsyncUncaughtExceptionHandler :
  Unexpected exception occurred invoking async method:
  public void com.example.orders.service.OrderNotificationListener.handleOrderCreated(...)

And occasionally:
WARN  [main] o.s.s.c.ThreadPoolTaskExecutor : Thread pool 'orderTaskExecutor'
  queue capacity reached (25/25). Rejecting task...

Here's my async configuration:
- Core pool: 5, max pool: 10, queue capacity: 25
- CallerRunsPolicy as rejection handler

Diagnose:
1. What's happening with the thread pool? Is it exhausted?
2. Why are notifications failing with "Connection refused"?
3. What happens to the tasks when CallerRunsPolicy kicks in?
4. What should I change to handle transient connection failures?
```

**Prompt 2 — Claude: add Spring Retry**

```
Add Spring Retry to the OrderNotificationListener to handle transient failures.

Requirements:
- Add @Retryable on the handleOrderCreated method:
  - Retry on: RuntimeException (covers connection refused and similar)
  - Max attempts: 3
  - Backoff: 2 seconds initial delay, multiplier 2 (exponential backoff)
- Add a @Recover method that handles the case when all retries fail:
  - Log an error with the orderId and exception message
  - Do NOT rethrow — the notification failure should not break the async flow

Constraints:
- Import from org.springframework.retry.annotation
- The @Recover method must have the same return type as the retried method (void)
- The @Recover method's first parameter must be the exception type
- Keep the @Async annotation — retry and async work together
```

**Prompt 3 — Claude: add async exception handler**

```
Generate a custom AsyncUncaughtExceptionHandler that logs unhandled async
exceptions with full context.

Add it to AsyncConfig:
- Implement AsyncConfigurer interface
- Override getAsyncUncaughtExceptionHandler()
- The handler should log: method name, parameter values, and the full exception

This catches any @Async exception that doesn't have a @Recover method.

Constraints:
- Log at ERROR level with SLF4J
- Include the thread name in the log message
```
