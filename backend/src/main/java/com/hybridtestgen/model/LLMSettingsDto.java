package com.hybridtestgen.model;

public class LLMSettingsDto {
    private String provider; // OPENAI, GEMINI, ANTHROPIC, OLLAMA, CUSTOM, RULE_BASED
    private String modelName; // gpt-4o, gemini-1.5-pro, claude-3-5-sonnet, etc.
    private String apiKey;
    private String endpoint;
    private double temperature = 0.2;

    public LLMSettingsDto() {}

    public LLMSettingsDto(String provider, String modelName, String apiKey, String endpoint, double temperature) {
        this.provider = provider;
        this.modelName = modelName;
        this.apiKey = apiKey;
        this.endpoint = endpoint;
        this.temperature = temperature;
    }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
}
