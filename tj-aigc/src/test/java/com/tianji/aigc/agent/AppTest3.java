package com.tianji.aigc.agent;

import com.alibaba.dashscope.app.Application;
import com.alibaba.dashscope.app.ApplicationParam;
import com.alibaba.dashscope.app.ApplicationResult;
import com.alibaba.dashscope.utils.JsonUtils;
import io.reactivex.Flowable;
import org.junit.jupiter.api.Test;

import java.util.Map;

/**
 * 测试 智能体编排应用-天机AI助手
 */
public class AppTest3 {

    @Test
    public void testAppCall() throws Exception {
        var bizParams = Map.of("token", "123");

        ApplicationParam param = ApplicationParam.builder()
                // 若没有配置环境变量，可用百炼API Key将下行替换为：.apiKey("sk-xxx")。但不建议在生产环境中直接将API Key硬编码到代码中，以减少API Key泄露风险。
                .apiKey(System.getenv("ALIYUN_API_KEY"))
                .appId("c949cb8538de4bfba5d51172b6100c68") // 智能体id
                // .prompt("你好")
                .prompt("课程推荐")
                .incrementalOutput(true) // 开启增量输出
                .hasThoughts(true) // 工作流应用实现流式输出需要设置此参数为true，输出结果在thoughts字段中查看
                // .parameter("flow_stream_mode", "agent_format")
                .bizParams(JsonUtils.toJsonObject(bizParams))
                .build();

        Application application = new Application();
        Flowable<ApplicationResult> result = application.streamCall(param);

        // 阻塞式的打印内容
        result.blockingForEach(data -> {
            // System.out.printf("%s\n",data.getOutput().getText());
            System.out.printf("%s\n",data.getOutput().getThoughts());// 处理输出只展示thoughts字段
        });

    }

}
