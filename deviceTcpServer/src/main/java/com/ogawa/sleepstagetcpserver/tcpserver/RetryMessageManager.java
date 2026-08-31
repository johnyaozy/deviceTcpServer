//package com.ogawa.sleepstagetcpserver.tcpserver;
//
//import io.netty.channel.Channel;
//import io.netty.buffer.ByteBuf;
//import io.netty.buffer.Unpooled;
//import java.util.concurrent.*;
//import java.util.concurrent.atomic.AtomicInteger;
//实现一个带有重发机制的消息发送，并且能够根据客户端的响应来取消重发任务。如果没有收到特定的响应，则按照一定的频率和次数进行重发。
//
//思路：
//
//当我们发送一条消息时，我们启动一个重发任务（比如使用ScheduledExecutorService），定期重发消息，直到达到最大重发次数。
//
//同时，我们监听客户端的响应，如果收到特定的响应，则取消该消息的重发任务。
//
//我们需要将每个重发任务与某个标识（例如消息ID或消息内容）关联起来，以便在收到响应时能够找到对应的任务并取消。
//
//步骤：
//a. 定义一个重发任务管理器，用于管理每个消息的重发任务。
//b. 在发送消息时，将消息放入重发管理器，并启动重发任务。
//c. 在收到客户端响应时，根据响应内容找到对应的重发任务并取消。
//
//注意：由于网络通信是异步的，我们需要考虑并发安全。
//
//以下是一个简单的实现示例：
//
//重发任务管理类：RetryScheduler
//
//在发送消息时，将消息和对应的重发任务注册到RetryScheduler
//
//在接收到客户端响应时，通过RetryScheduler取消对应消息的重发任务
//
//我们假设每条消息都有一个唯一的标识（例如消息ID），客户端响应中也会包含这个标识。这样我们才能将响应与重发任务对应起来。
//
//但是，注意：你当前的发送方法并没有使用消息ID，所以我们需要先引入消息ID的概念。
//
//修改方案：
//
//定义消息格式，包含消息ID和消息内容。同时，客户端响应也需要包含消息ID。
//
//重发任务管理器根据消息ID来管理重发任务。
//
//由于你原来的消息是byte[]，我们可以设计一个简单的协议，比如前4个字节是消息ID（int类型），后面是消息体。
//
//但是，如果现有协议不能修改，那么我们可以通过其他方式关联，例如根据消息内容来匹配？但这样不太可靠，因为消息内容可能重复。
//
//因此，我建议修改协议，加入消息ID。
//
//如果无法修改协议，那么我们可以通过通道和消息内容来匹配，但这样会复杂一些，且不可靠。这里我们假设可以修改协议。
//
//步骤：
//
//定义消息包装类，包含消息ID和原始消息。
//
//在发送时，将消息ID和原始消息组合成新的字节数组（前4字节为消息ID，后面为原始消息）。
//
//在接收端，解析前4字节得到消息ID，然后根据消息ID进行匹配。
//
//下面我们实现一个简单的版本：
//
//首先，我们创建一个重发任务管理器：
//public class RetryMessageManager {
//    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);
//    private final ConcurrentHashMap<String, RetryTask> retryTasks = new ConcurrentHashMap<>();
//
//    // 重发配置
//    private final int maxRetryCount;
//    private final long retryIntervalMillis;
//
//    public RetryMessageManager(int maxRetryCount, long retryIntervalMillis) {
//        this.maxRetryCount = maxRetryCount;
//        this.retryIntervalMillis = retryIntervalMillis;
//    }
//
//    public void retrySendMessage(Channel channel, String messageId, Object message) {
//        // 如果已有重发任务，先取消
//        cancelRetryTask(messageId);
//
//        RetryTask retryTask = new RetryTask(channel, messageId, message);
//        retryTasks.put(messageId, retryTask);
//
//        // 立即发送第一次
//        retryTask.sendMessage();
//
//        // 调度重发任务
//        if (maxRetryCount > 1) {
//            ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
//                    retryTask,
//                    retryIntervalMillis,
//                    retryIntervalMillis,
//                    TimeUnit.MILLISECONDS
//            );
//            retryTask.setScheduledFuture(future);
//        }
//    }
//
//    // 处理客户端响应
//    public void handleClientResponse(String messageId) {
//        cancelRetryTask(messageId);
//    }
//
//    // 取消重发任务
//    public void cancelRetryTask(String messageId) {
//        RetryTask task = retryTasks.remove(messageId);
//        if (task != null) {
//            task.cancel();
//        }
//    }
//
//    // 清理资源
//    public void shutdown() {
//        scheduler.shutdown();
//        retryTasks.clear();
//    }
//
//    // 重发任务内部类
//    private class RetryTask implements Runnable {
//        private final Channel channel;
//        private final String messageId;
//        private final Object message;
//        private final AtomicInteger retryCount = new AtomicInteger(0);
//        private ScheduledFuture<?> scheduledFuture;
//
//        public RetryTask(Channel channel, String messageId, Object message) {
//            this.channel = channel;
//            this.messageId = messageId;
//            this.message = message;
//        }
//
//        public void setScheduledFuture(ScheduledFuture<?> future) {
//            this.scheduledFuture = future;
//        }
//
//        public void sendMessage() {
//            if (!channel.isActive()) {
//                cancel();
//                return;
//            }
//
//            if (retryCount.get() >= maxRetryCount) {
//                System.out.println("Message " + messageId + " reached max retry count: " + maxRetryCount);
//                cancel();
//                return;
//            }
//
//            try {
//                ByteBuf buf = Unpooled.buffer();
//                buf.writeBytes((byte[]) message);
//                channel.writeAndFlush(buf);
//
//                int currentCount = retryCount.incrementAndGet();
//                System.out.println("Sent message " + messageId + ", retry count: " + currentCount);
//            } catch (Exception e) {
//                System.err.println("Failed to send message " + messageId + ": " + e.getMessage());
//                cancel();
//            }
//        }
//
//        @Override
//        public void run() {
//            sendMessage();
//        }
//
//        public void cancel() {
//            if (scheduledFuture != null && !scheduledFuture.isCancelled()) {
//                scheduledFuture.cancel(false);
//            }
//            retryTasks.remove(messageId);
//            System.out.println("Retry task cancelled for message: " + messageId);
//        }
//    }
//}
