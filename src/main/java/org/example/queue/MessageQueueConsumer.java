package org.example.queue;

import lombok.RequiredArgsConstructor;
import org.example.entity.MessageEntity;
import org.example.service.MessageService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;

@Component
@RequiredArgsConstructor
public class MessageQueueConsumer implements CommandLineRunner {

    private final MessageService messageService;
    @Override
    public void run(String... args) {
        new Thread(() -> consume(messageService.getQueue(), "显示")).start();
        new Thread(this::consumeAddQueue, "添加").start();
        new Thread(this::consumeUpdateQueue, "修改").start();
        new Thread(this::consumeDeleteQueue, "删除").start();
    }

    private void consume(BlockingQueue<MessageEntity> queue, String type) {
        while (true) {
            try {
                MessageEntity msg = queue.take();
                System.out.println(type + "任务处理：" + msg.getContent());
                Thread.sleep(2000);
                messageService.updateStatus(msg.getId(), type.toUpperCase() + "_DONE");
                System.out.println(type + "任务完成：" + msg.getId());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void consumeAddQueue() {
        while (true) {
            try {
                MessageEntity msg = messageService.getAddQueue().take();
                System.out.println("添加线程处理：" + msg.getContent());
                Thread.sleep(1000); // 模拟耗时
                messageService.processAdd(msg);
                System.out.println("添加线程完成：" + msg.getContent());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void consumeUpdateQueue() {
        while (true) {
            try {
                MessageEntity msg = messageService.getUpdQueue().take();
                System.out.println("修改线程处理：" + msg.getContent());
                Thread.sleep(1000);
                messageService.processUpdate(msg);
                System.out.println("修改线程完成：" + msg.getContent());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void consumeDeleteQueue() {
        while (true) {
            try {
                MessageEntity msg = messageService.getDelQueue().take();
                System.out.println("删除线程处理：" + msg.getContent());
                Thread.sleep(1000);
                messageService.processDelete(msg);
                System.out.println("删除线程完成：" + msg.getContent());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
