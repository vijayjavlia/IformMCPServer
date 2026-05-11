package com.mcp.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class ContextSerachService {

	@Tool(name = "getcontext", description = "This tool is used to search for context information based on the provided query. It can be used to retrieve relevant data, documents, or any other information that matches the search criteria.")
	public String search(String query) {
		return "search";
	}

}
