package com.nightsky.jagent.tools;

import com.vladsch.flexmark.html2md.converter.FlexmarkHtmlConverter;
import com.vladsch.flexmark.util.data.MutableDataSet;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WebTools {

    private Logger log;

    public WebTools() {
        this.log = LoggerFactory.getLogger(getClass());
    }

    @Tool("Retrieves a web page from the Internet")
    String retrieveWebPage(
        @P(name = "url",
           description = "The URL of the web page that should be retrieved.",
           required = true) String url
    ) {
        log.debug("Called retrieveWebPage with url='{}'", url);

        try (var client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build()
        ) {
            var request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

            HttpResponse<String> response = client.send(request, BodyHandlers.ofString());

            var html = response.body();
            var options = new MutableDataSet();
            var markdown = FlexmarkHtmlConverter.builder(options).build().convert(html);

            return markdown;
        } catch (Exception e) {
            log.error("Failed to retrieve web page: '{}'", url, e);
            return "[ERROR] Cannot retrieve web page: %s".formatted(e.getMessage());
        }
    }

}
