//package com.ogawa.sleepstagetcpserver.testtcpserver;
//
//import java.util.concurrent.atomic.AtomicInteger;
//import java.time.Duration;
//import java.time.Instant;
//
///**
// * @fileName PrimeFinder
// * @createTime 2024-04-23 8:48
// * @email yzy.tao@ogawatech.com.cn
// * @describe 在1-10000000 之间寻找素数
// */
//public class PrimeFinder {
////    作者：凡夫练
////    链接：https://www.zhihu.com/question/267425051/answer/3471792765
////    来源：知乎
////    著作权归作者所有。商业转载请联系作者获得授权，非商业转载请注明出处。
//
//    public static boolean isPrime(int n) {
//        if (n <= 1) {
//            return false;
//        }
//        if (n <= 3) {
//            return true;
//        }
//        if (n % 2 == 0 || n % 3 == 0) {
//            return false;
//        }
//        int i = 5;
//        while (i * i <= n) {
//            if (n % i == 0 || n % (i + 2) == 0) {
//                return false;
//            }
//            i += 6;
//        }
//        return true;
//    }
//
//    public static void findPrimes(int start, int end, AtomicInteger totalPrimes) {
//        int count = 0;
//        for (int i = start; i <= end; i++) {
//            if (isPrime(i)) {
//                count++;
//            }
//        }
//        totalPrimes.addAndGet(count);
//    }
//
//    public static void main(String[] args) throws InterruptedException {
//        final int start = 2;
//        final int end = 100000000;
//        final int numWorkers = 4;
//        Instant startTime = Instant.now();
//        AtomicInteger totalPrimes = new AtomicInteger(0);
//        Thread[] threads = new Thread[numWorkers];
//        for (int i = 0; i < numWorkers; i++) {
//            int startRange = start + (end - start + 1) * i / numWorkers;
//            int endRange = start + (end - start + 1) * (i + 1) / numWorkers - 1;
//            threads[i] = Thread.startVirtualThread(() -> findPrimes(startRange, endRange, totalPrimes));
//        }
//        for (Thread thread : threads) {
//            thread.join();
//        }
//        Duration elapsed = Duration.between(startTime, Instant.now());
//        System.out.printf("Total primes between %d and %d: %d\n", start, end, totalPrimes.get());
//        System.out.printf("Time taken: %s\n", elapsed);
//    }
//}
