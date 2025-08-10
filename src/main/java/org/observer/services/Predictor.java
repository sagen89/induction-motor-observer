package org.observer.services;

import io.netty.channel.ChannelOption;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.config.Client;
import org.observer.dto.detection.BodyOfResponseFromPredictor;
import org.observer.dto.predict.PredictRequestBody;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.DefaultUriBuilderFactory;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.Formatter;

@Component
@Scope(value = "singleton")
@ConfigurationProperties(prefix = "predictor-settings")
@RequiredArgsConstructor
public class Predictor {

    private final Logger logger = LogManager.getLogger(Predictor.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    @Setter
    private String baseUrl;

    @Setter
    private Client client;

    private WebClient webClient;



    public boolean status(String baseUrl) {

        if (!baseUrl.isBlank()) {
            this.baseUrl = baseUrl;
        }

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, client.getTimeout())
                .responseTimeout(Duration.ofSeconds(client.getResponseTimeout()));
        DefaultUriBuilderFactory factory = new DefaultUriBuilderFactory(this.baseUrl);

        this.webClient = WebClient.builder()
                .uriBuilderFactory(factory)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();

        String resultOfConnect = webClient.get()
                .uri("/status").accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(error -> logger.error("An error has occurred {}", error.getMessage()))
                .onErrorResume(error -> Mono.just("-1"))
                .block();

        logger.info(historyMarker, "try to connect: {}. Is connected: {}",  baseUrl, resultOfConnect);

        return resultOfConnect.equals("1");
    }

    public boolean status() {
        return status(baseUrl);
    }

    public double predict(PredictRequestBody body) {
        String result = webClient.post().uri("/predict").accept(MediaType.APPLICATION_JSON)
                .bodyValue(body).retrieve()
                .bodyToMono(String.class)
                .doOnError(error -> logger.error("An error has occurred {}", error.getMessage()))
                .onErrorResume(error -> Mono.just("-1"))
                .block();

        logger.info(historyMarker, "Prediction has been received: {}",  result);

        return Double.valueOf(result);
    }

    public BodyOfResponseFromPredictor detection(PredictRequestBody body) {

        BodyOfResponseFromPredictor bodyOfResponseFromPredictor = webClient.post().uri("/detection")
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(body).retrieve()
                .bodyToMono(BodyOfResponseFromPredictor.class)
                .doOnError(error -> logger.error("An error has occurred {}", error.getMessage()))
                .onErrorResume(error -> null)
                .block();

        logger.info(historyMarker, "Data was received from the predictor: {}",  bodyOfResponseFromPredictor != null);

    return bodyOfResponseFromPredictor;
    }
}
