package com.ghassen.cryptoai.telegram;

import com.ghassen.cryptoai.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramSender {

    private final AppProperties props;
    private final OutboundQueue outboundQueue;

    public boolean sendMessage(String body) {
        Long allowedChatId = props.getTelegram().getAllowedChatId();
        if (allowedChatId == null || allowedChatId == 0) {
            log.warn("Cannot send Telegram - allowed chat id not configured");
            return false;
        }
        SendMessage msg = new SendMessage();
        msg.setChatId(String.valueOf(allowedChatId));
        msg.setText(body);
        msg.disableWebPagePreview();
        return outboundQueue.send(msg);
    }

    public boolean sendReply(long chatId, String body) {
        SendMessage msg = new SendMessage();
        msg.setChatId(String.valueOf(chatId));
        msg.setText(body);
        msg.disableWebPagePreview();
        return outboundQueue.send(msg);
    }

    public boolean sendMessage(SendMessage prepared) {
        return outboundQueue.send(prepared);
    }
}
