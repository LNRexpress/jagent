# jagent

## Description

jagent is a Java-based LLM agent built on top of LangChain4j.

## Requirements

- Java 25 or higher
- Maven 3.9.9 or higher
- A supported inference provider and model.

## Supported Inference Providers

- LiteRT-LM
- llama.cpp

## Supported Models

- Gemma 4
- Inkling 2 Mini
- Muse Glimmer 1.5
- Qwen 3.6
- Qwen 3.8
- Qwen 4

## Usage
To run jagent, follow these steps:

1.  **Clone the repository**:
    ```bash
    git clone <repository-url>
    cd jagent
    ```

2.  **Build the project**:
    Use Maven to build the executable JAR file:
    ```bash
    mvn clean package
    ```

3.  **Run the application**:
    Execute the built JAR file with the following JVM arguments:
    ```bash
    java -Dinference.provider=llama.cpp -Dinference.provider.endpoint=http://10.0.0.9:8081 -Dmodel.context.size=131072 -jar target/jagent-0.0.1-jar-with-dependencies.jar
    ```

### Debug Log Messages

Add the `-Dorg.slf4j.simpleLogger.defaultLogLevel=debug` argument to enable debug log messages

### Non-interactive mode

To run the application in non-interactive mode, provide a prompt via a file or as a command-line argument:

- **Using a prompt file**:
    ```bash
    java -Dinference.provider=llama.cpp -Dinference.provider.endpoint=http://10.0.0.9:8081 -Dmodel.context.size=131072 -jar target/jagent-0.0.1-jar-with-dependencies.jar --prompt-file=prompt-file.txt
    ```

- **Using a command-line prompt**:
    ```bash
    java -Dinference.provider=llama.cpp -Dinference.provider.endpoint=http://10.0.0.9:8081 -Dmodel.context.size=131072 -jar target/jagent-0.0.1-jar-with-dependencies.jar --prompt="Your prompt here"
    ```
