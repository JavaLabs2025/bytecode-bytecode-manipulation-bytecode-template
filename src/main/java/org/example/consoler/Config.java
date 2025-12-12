package org.example.consoler;

public class Config {
    private String inputJar;
    private String outputJson;

    public Config() {
    }

    public Config(String inputJar, String outputJson) {
        this.inputJar = inputJar;
        this.outputJson = outputJson;
    }

    public String getInputJar() {
        return inputJar;
    }

    public String getOutputJson() {
        return outputJson;
    }
}

