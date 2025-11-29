package com.atguigu.daijia.common.config;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class RabbitInitConfigApplicationListener implements ApplicationListener<ApplicationReadyEvent> {

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        this.setupCallbacks();
    }

    private void setupCallbacks() {

        /**
         * 只确认消息是否正确到达 Exchange 中,成功与否都会回调
         *
         * @param correlation 相关数据  非消息本身业务数据
         * @param ack             应答结果
         * @param reason           如果发送消息到交换器失败，错误原因
         */
        //消息到达交换机的确认
        this.rabbitTemplate.setConfirmCallback((correlation, ack, reason) -> {
            if (ack) {
                //消息到交换器成功
                log.info("消息发送到Exchange成功：{}", correlation);
            } else {
                //消息到交换器失败
                log.error("消息发送到Exchange失败：{}", reason);
            }
        });
        /**
         * correlation（CorrelationData）：
         * 「关联数据」，通常是发送消息时手动传入的唯一标识（如消息 ID、业务单号），用于将「发送的消息」与「回调结果」关联起来（例如：通过 correlation.getId() 找到是哪条消息的投递结果）。
         * 注意：若发送消息时未设置 CorrelationData，此处会为 null。
         * ack（boolean）：
         * 「应答标识」，true 表示消息成功到达交换机，false 表示消息未到达交换机（投递失败）。
         * reason（String）：
         * 仅当 ack=false 时有效，描述消息投递失败的原因（如：交换机不存在、交换机类型不匹配、权限不足等）
         * */


        /**
         * 消息没有正确到达队列时触发回调，如果正确到达队列不执行
         */
        //
        this.rabbitTemplate.setReturnsCallback(returned -> {
            log.error("Returned: " + returned.getMessage() + "\nreplyCode: " + returned.getReplyCode()
                    + "\nreplyText: " + returned.getReplyText() + "\nexchange/rk: "
                    + returned.getExchange() + "/" + returned.getRoutingKey());
        });
    }

}
