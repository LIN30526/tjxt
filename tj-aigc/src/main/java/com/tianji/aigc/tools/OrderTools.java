package com.tianji.aigc.tools;

import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.tianji.aigc.config.ToolResultHolder;
import com.tianji.aigc.constants.Constant;
import com.tianji.aigc.tools.result.CourseInfo;
import com.tianji.aigc.tools.result.PrePlaceOrder;
import com.tianji.api.client.trade.TradeClient;
import com.tianji.api.dto.trade.OrderConfirmVO;
import com.tianji.common.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 订单业务工具
 */
@Component
@RequiredArgsConstructor
public class OrderTools {

    private final TradeClient tradeClient;

    @Tool(description = Constant.Tools.PRE_PLACE_ORDER)
    public PrePlaceOrder prePlaceOrder(@ToolParam(description = Constant.ToolParams.COURSE_IDS) List<Number> courseIds,
                                       ToolContext toolContext
                                       ) {
        // 获取当前用户id
        Long userId = Convert.toLong(toolContext.getContext().get(Constant.USER_ID));
        UserContext.setUser(userId); // 将用户id放入当前的线程中，目的：在Feign发起请求之前放到请求头中，避免出现401错误
        // 调用订单微服务进行预下单操作
        OrderConfirmVO orderConfirmVO = this.tradeClient.prePlaceOrder(CollStreamUtil.toList(courseIds, Number::longValue));

        return Optional.ofNullable(orderConfirmVO)
                .map(PrePlaceOrder::of)
                .map(prePlaceOrder -> {
                    // 将课程数据存储到数据容器中

                    // 通过工具上下文获取到请求id
                    var requestId = Convert.toStr(toolContext.getContext().get(Constant.REQUEST_ID));

                    // 设置field key
                    var field = StrUtil.lowerFirst(PrePlaceOrder.class.getSimpleName());

                    // 存储数据
                    ToolResultHolder.put(requestId, field, prePlaceOrder);

                    return prePlaceOrder;
                })
                .orElse(null);
    }

}
