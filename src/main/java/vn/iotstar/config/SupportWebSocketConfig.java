package vn.iotstar.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import vn.iotstar.web.SupportChatWebSocketHandler;
import vn.iotstar.web.VirtualAssistantWebSocketHandler;

@Configuration
@EnableWebSocket
public class SupportWebSocketConfig implements WebSocketConfigurer {
	private final SupportChatWebSocketHandler chatHandler;
	private final VirtualAssistantWebSocketHandler assistantHandler;

	public SupportWebSocketConfig(SupportChatWebSocketHandler chatHandler,
			VirtualAssistantWebSocketHandler assistantHandler) {
		this.chatHandler = chatHandler;
		this.assistantHandler = assistantHandler;
	}

	@Override
	public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
		registry.addHandler(chatHandler, "/ws/support/**");
		registry.addHandler(assistantHandler, "/ws/assistant");
	}
}
