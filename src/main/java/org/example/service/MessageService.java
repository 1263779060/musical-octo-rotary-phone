package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.MessageEntity;
import org.example.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageRepository repository;

    // 模拟消息队列
    // 显示消息队列
    private final BlockingQueue<MessageEntity> queue = new LinkedBlockingQueue<>();
    // 处理方式：增加
    private final BlockingQueue<MessageEntity> addQueue = new LinkedBlockingQueue<>();
    // 处理方式：删除
    private final BlockingQueue<MessageEntity> delQueue = new LinkedBlockingQueue<>();
    // 处理方式：修改
    private final BlockingQueue<MessageEntity> updQueue = new LinkedBlockingQueue<>();

    // 前端请求调用：存数据库 + 入队列
    public MessageEntity Message(String content) {
        MessageEntity msg = new MessageEntity();
        msg.setContent(content);
        msg.setStatus("PENDING");
        repository.save(msg);
        queue.offer(msg);
        return msg;
    }

    public MessageEntity addMessage(MessageEntity messageEntity) {
        MessageEntity msg = new MessageEntity();
        msg.setContent(messageEntity.getContent());
        msg.setStatus("PENDING_ADD");
        repository.save(msg);
        addQueue.offer(msg);
        return msg;
    }

    public MessageEntity delMessage(String content) {
        MessageEntity msg = new MessageEntity();
        msg.setContent(content);
        msg.setStatus("PENDING_DEL");
        repository.save(msg);
        delQueue.offer(msg);
        return msg;
    }

    public MessageEntity updMessage(String content) {
        MessageEntity msg = new MessageEntity();
        msg.setContent(content);
        msg.setStatus("PENDING_UPD");
        repository.save(msg);
        updQueue.offer(msg);
        return msg;
    }
    // 消费队列
    public MessageEntity takeMessage() throws InterruptedException {
        return queue.take();
    }

    // 更新消息状态
    public void updateStatus(Long id, String status) {
        repository.findById(id).ifPresent(msg -> {
            msg.setStatus(status);
            repository.save(msg);
        });
    }

    public BlockingQueue<MessageEntity> getUpdQueue() {
        return updQueue;
    }
    public BlockingQueue<MessageEntity> getDelQueue() {
        return delQueue;
    }
    public BlockingQueue<MessageEntity> getAddQueue() {
        return addQueue;
    }
    public BlockingQueue<MessageEntity> getQueue() {
        return queue;
    }

    // 修改状态和内容示例方法
    public void processAdd(MessageEntity msg) {
        System.out.println("ADD任务处理");
        msg.setContent(msg.getContent() + "1");
        msg.setStatus("DONE_ADD");
        repository.save(msg);
    }

    public void processUpdate(MessageEntity msg) {
        System.out.println("UPD任务处理");
        msg.setContent(msg.getContent() + "2");
        msg.setStatus("DONE_UPDATE");
        repository.save(msg);
    }

    public void processDelete(MessageEntity msg) {
        System.out.println("DEL任务处理");
        msg.setContent(msg.getContent() + "3");
        msg.setStatus("DONE_DELETE");
        repository.save(msg);
    }
}
