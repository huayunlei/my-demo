package com.my.demo.test;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;

import static java.time.Duration.ofMillis;

/**
 * @author yunleihua
 * @Date 2025/9/3 14:34
 **/
@Slf4j
public class VirtualThreadTest {

    public static void main(String[] args) {
        System.out.println("begin");

//        int threadCount = 0;
//        while (threadCount++ < 100_000_000) {          // ① 疯狂循环
//            VirtualThreadTest.createVirtualThread("t-" + threadCount, () -> {
//                System.out.println(Thread.currentThread().getName());
//                try {
//                    Thread.sleep(1000);
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//            });
//
////            Thread t = new Thread(() -> {              // ② 每圈 new 一个重量级线程
////                try {
////                    System.out.println(Thread.currentThread().getName());
////                    Thread.sleep(1000);
////                }
////                catch (InterruptedException ignore) {}
////            });
////            t.start();                                 // ③ 启动=烧钱
//        }
//        System.out.println("threadCount: " + threadCount);

        batchVirtualTasks();
    }

    // 代码示例 2：最轻量的虚拟线程创建
    private static Thread createVirtualThread(String name, Runnable task) {
        return Thread.ofVirtual()   // ① 声明虚拟线程
                .name(name)    // ② 给线程起个靓名
                .start(task);  // ③ 启动！
    }

    // 代码示例 3：Executor 批量提交虚拟线程
    @SneakyThrows
    public static void batchVirtualTasks() {
        ThreadFactory factory = Thread.ofVirtual()
                .name("v-worker-", 0) // ① 统一命名前缀
                .factory();

        try (var executor = Executors.newThreadPerTaskExecutor(factory)) {
            Future<?> clean = executor.submit(() -> {
                log.info("开始打扫 ");
                try {
                    Thread.sleep(ofMillis(500));
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                log.info("打扫完毕 ");
            });

            Future<?> boil = executor.submit(() -> {
                log.info("开始烧水 ");
                try {
                    Thread.sleep(Duration.ofSeconds(1));
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                log.info("水开了 ");
            });

            clean.get(); // ② 阻塞拿结果
            boil.get();  // ③ 阻塞拿结果
        } catch (Exception e) {
            log.error("error", e);
        }
        System.out.println("end");
    }

}
