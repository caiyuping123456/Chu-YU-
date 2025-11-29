package com.atguigu.daijia.mq.receiver;

import com.rabbitmq.client.Channel;
import lombok.SneakyThrows;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ConfirmReceiver {

    @SneakyThrows
    /***
     * Lombok 提供的注解，用于简化异常处理。
     * 它会自动捕获方法中可能抛出的受检异常，并以 RuntimeException 的形式重新抛出，
     * 避免手动编写 try-catch 块。这里主要用于处理channel.basicAck()可能抛出的IOException。
     */
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "queue.confirm"),//队列名字
            exchange = @Exchange(value = "exchange.confirm"),//交换机名字
            key = "routing.confirm"))//路由key
    /**
     * Spring AMQP 提供的注解，标识当前方法是一个 RabbitMQ 消息监听器，
     * 用于接收并处理指定队列的消息。
     * 其核心配置通过bindings属性实现队列、交换机和路由键的绑定。
     *
     *
     * @QueueBinding：用于定义队列、交换机和路由键之间的绑定关系，包含三个关键属性：
     * @Queue(value = "queue.confirm")：声明要监听的队列。value = "queue.confirm"指定队列名称为queue.confirm，如果该队列不存在，会自动创建。
     * @Exchange(value = "exchange.confirm")：声明交换机。value = "exchange.confirm"指定交换机名称为exchange.confirm，默认类型为direct（直连交换机），如果交换机不存在，会自动创建。
     * key = "routing.confirm"：指定路由键（Routing Key）为routing.confirm，表示只有当消息携带该路由键时，才会从交换机路由到queue.confirm队列。
     */
    public void process(Message message, Channel channel) {
        System.out.println("RabbitListener:" + new String(message.getBody()));

        // false 确认一个消息，true 批量确认，false表示只确认当前的消息
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }

}