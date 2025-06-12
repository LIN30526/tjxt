package com.tianji.aigc.controller;

import cn.hutool.extra.spring.SpringUtil;
import com.tianji.aigc.dto.ChatDTO;
import com.tianji.aigc.service.ChatService;
import com.tianji.aigc.vo.ChatEventVO;
import com.tianji.common.annotations.NoWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chat")
// @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE) // 多例对象
public class ChatController {
    private final SpringUtil springUtil;

    // private final ChatService chatService;

    @NoWrapper // 不进行包装，直接返回数据
    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ChatEventVO> chat(@RequestBody ChatDTO chatDTO) {
        return this.getChatService().chat(chatDTO.getQuestion(), chatDTO.getSessionId());
    }

    @PostMapping("/stop")
    public void stop(@RequestParam("sessionId") String sessionId) {
        this.getChatService().stop(sessionId);
    }

    private ChatService getChatService(){
        // 通过Spring容器获取ChatService实例
        ChatService chatService = SpringUtil.getBean(ChatService.class);
        System.out.println(chatService);
        return chatService;
    }
}
