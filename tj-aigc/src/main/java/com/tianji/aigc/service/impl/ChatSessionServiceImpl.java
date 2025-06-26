package com.tianji.aigc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.stream.StreamUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tianji.aigc.config.SessionProperties;
import com.tianji.aigc.config.SystemPromptConfig;
import com.tianji.aigc.entity.ChatSession;
import com.tianji.aigc.enums.MessageTypeEnum;
import com.tianji.aigc.mapper.ChatSessionMapper;
import com.tianji.aigc.memory.MyAssistantMessage;
import com.tianji.aigc.service.ChatService;
import com.tianji.aigc.service.ChatSessionService;
import com.tianji.aigc.vo.ChatSessionVO;
import com.tianji.aigc.vo.MessageVO;
import com.tianji.aigc.vo.SessionVO;
import com.tianji.common.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {

    private final SessionProperties sessionProperties;
    private final ChatMemory chatMemory;
    private final ChatModel dashscopeChatModel;
    private final SystemPromptConfig systemPromptConfig;

    @Override
    public SessionVO createSession(Integer num) {
        SessionVO sessionVO = BeanUtil.toBean(sessionProperties, SessionVO.class);
        //随机生成指定数量的热门问题
        sessionVO.setExamples(RandomUtil.randomEleList(sessionVO.getExamples(), num));

        // 生成会话id
        sessionVO.setSessionId(IdUtil.simpleUUID());

        // 将会话数据保存到数据
        ChatSession chatSession = ChatSession.builder()
                .sessionId(sessionVO.getSessionId())
                .userId(UserContext.getUser())
                .build();
        super.save(chatSession);

        return sessionVO;
    }

    /**
     * 获取热门会话
     *
     * @return 热门会话列表
     */
    @Override
    public List<SessionVO.Example> hotExamples(Integer num) {
        return RandomUtil.randomEleList(sessionProperties.getExamples(), num);
    }

    @Override
    public List<MessageVO> queryBySessionId(String sessionId) {
        // 通过会话id得到对话id
        String conversationId = ChatService.getConversationId(sessionId);

        // 通过对话id查询对话记录，默认查询100条数据
        List<Message> messageList = this.chatMemory.get(conversationId, AbstractChatMemoryAdvisor.DEFAULT_CHAT_MEMORY_RESPONSE_SIZE);

        //对数组进行倒序处理
        // CollUtil.reverse(messageList);

        return StreamUtil.of(messageList)
                .filter(message -> message.getMessageType() == MessageType.USER || message.getMessageType() == MessageType.ASSISTANT)
                .map(message -> {
                    if (message instanceof MyAssistantMessage myAssistantMessage) {
                        return MessageVO.builder()
                                .content(message.getText())
                                .type(MessageTypeEnum.valueOf(message.getMessageType().name()))
                                .params(myAssistantMessage.getParams())
                                .build();
                    }
                    return MessageVO.builder()
                            .content(message.getText())
                            .type(MessageTypeEnum.valueOf(message.getMessageType().name()))
                            .build();
                })
                .toList();
    }

    @Async
    @Override
    public void update(String sessionId, String title, Long userId) {
        // 先根据条件查询会话数据
        ChatSession chatSession = super.lambdaQuery()
                .eq(ChatSession::getSessionId, sessionId)
                .eq(ChatSession::getUserId, userId)
                .one();
        if (ObjectUtil.isEmpty(chatSession)) {
            return;
        }

        if (ObjectUtil.isNotEmpty(title) && ObjectUtil.isEmpty(chatSession.getTitle())) {
            // 对会话设置标题数据
            // chatSession.setTitle(StrUtil.sub(title, 0, 100));

            // 作业：让AI提炼标题（需要自定义系统提示词，对接AI大模型，进行提炼）
            String userText = StrUtil.format("""
                    对话内容：
                    {}
                    """, title);
            String titleContent = ChatClient.builder(this.dashscopeChatModel)
                    .build()
                    .prompt()
                    .system(this.systemPromptConfig.getChatTitleMessage().get())
                    .user(userText)
                    .call()
                    .content();
            chatSession.setTitle(titleContent);
        }

        // 设置会话的更新时间
        chatSession.setUpdateTime(LocalDateTime.now());

        // 更新数据
        super.updateById(chatSession);
    }

    @Override
    public Map<String, List<ChatSessionVO>> queryHistorySession() {
        // 根据条件查询会话列表
        var chatSessionList = super.lambdaQuery()
                .eq(ChatSession::getUserId, UserContext.getUser())
                .isNotNull(ChatSession::getTitle)
                .orderByDesc(ChatSession::getUpdateTime)
                .last("LIMIT 30")
                .list();

        if (CollUtil.isEmpty(chatSessionList)) {
            return Map.of();
        }

        // 对象转换，转换成VO对象
        List<ChatSessionVO> chatSessionVOList = CollStreamUtil.toList(chatSessionList, chatSession -> BeanUtil.toBean(chatSession, ChatSessionVO.class));

        // 当前的日期
        LocalDate localDate = LocalDateTime.now().toLocalDate();

        final String TODAY = "当天";
        final String LAST_30_DAYS = "最近30天";
        final String LAST_YEAR = "最近1年";
        final String MORE_THAN_YEAR = "1年以上";

        return CollStreamUtil.groupByKey(chatSessionVOList, chatSessionVO -> {
            // 用数据的时间与当前的时间（日期）进行比对，计算差值，从而即可确定分组的key
            long between = Math.abs(ChronoUnit.DAYS.between(localDate, chatSessionVO.getUpdateTime().toLocalDate()));
            if (between == 0) {
                return TODAY;
            } else if (between <= 30) {
                return LAST_30_DAYS;
            } else if (between <= 365) {
                return LAST_YEAR;
            } else {
                return MORE_THAN_YEAR;
            }
        });
    }

    @Override
    public void deleteHistorySession(String sessionId) {
        // 1. 删除会话数据
        var lambdaQuery = super.lambdaQuery()
                .eq(ChatSession::getSessionId, sessionId)
                .eq(ChatSession::getUserId, UserContext.getUser())
                .getWrapper();
        super.remove(lambdaQuery);

        // 2. 删除对话记忆数据（ChatMemory）
        String conversationId = ChatService.getConversationId(sessionId);
        this.chatMemory.clear(conversationId);

        //TODO 存在事务的问题
    }

    @Override
    public void updateTitle(String sessionId, String title) {
        //更新数据
        super.lambdaUpdate()
                // 设置更新条件, 更新字段为title(最多设置前100个字符)，更新条件为sessionId和userId
                .set(ChatSession::getTitle, StrUtil.sub(title, 0, 100))
                .eq(ChatSession::getSessionId, sessionId)
                .eq(ChatSession::getUserId, UserContext.getUser())
                .update();
    }
}
