package lucabarezzani.bandmanagementbe.services;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import lucabarezzani.bandmanagementbe.utils.Constants;
import lucabarezzani.bandmanagementbe.utils.exceptions.ExternalServiceException;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.OpenMeteoResponse;

@Service
public class WeatherService {

    @Value ("${openmeteo.url}")
    private String url;
    private final RestClient restClient;

    public WeatherService(RestClient.Builder builder, @Value("${openmeteo.url}") String url) {
        this.restClient = builder.baseUrl(url).build();
    }

    public OpenMeteoResponse.Hourly getHourlyForecast(double latitude, double longitude, Instant time) {
        String hour = Constants.HOUR_UTC.format(time);
        try {
            OpenMeteoResponse response = restClient.get()
                    .uri(uri -> uri.path("/v1/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("hourly", "temperature_2m,precipitation_probability,weather_code,wind_speed_10m")
                            .queryParam("start_hour", hour)
                            .queryParam("end_hour", hour)
                            .build())
                    .retrieve()
                    .body(OpenMeteoResponse.class);
            return response.hourly();
        } catch (RestClientException e) {
            throw new ExternalServiceException("weather service is not available, try again later");
        }
    }
}
