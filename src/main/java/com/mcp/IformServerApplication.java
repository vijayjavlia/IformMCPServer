package com.mcp;

import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.mcp.embedmodel.EmbedingModels;
import com.mcp.tools.ContextSerachService;

@SpringBootApplication
public class IformServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(IformServerApplication.class, args);
	}

	
	@Bean
	ToolCallbackProvider toolCallBackProvider(ContextSerachService contextSearchService) {

		List<ToolCallback> tools = List.of(ToolCallbacks.from(contextSearchService));

		return ToolCallbackProvider.from(tools);
	}

	@Bean
	public EmbeddingModel embeddingModel() {
		// return new CustomEmbeddingModel();
		return new EmbedingModels();
		
	}
}
