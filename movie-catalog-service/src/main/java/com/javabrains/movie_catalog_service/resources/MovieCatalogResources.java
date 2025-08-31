package com.javabrains.movie_catalog_service.resources;

import com.javabrains.movie_catalog_service.models.CatalogItem;
import com.javabrains.movie_catalog_service.models.UserRating;
import com.javabrains.movie_catalog_service.services.MovieInfo;
import com.javabrains.movie_catalog_service.services.MovieRatingInfo;
import com.netflix.hystrix.contrib.javanica.annotation.HystrixCommand;
import com.netflix.hystrix.contrib.javanica.annotation.HystrixProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/catalog")
public class MovieCatalogResources {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private MovieInfo movieInfo;

    @Autowired
    private MovieRatingInfo movieRatingInfo;

    @GetMapping("/{userId}")
    @HystrixCommand(fallbackMethod = "getFallbackResponse", commandProperties = {
            @HystrixProperty(name = "execution.isolation.thread.timeoutInMilliseconds", value = "2000"),
            @HystrixProperty(name = "circuitBreaker.requestVolumeThreshold", value = "5"),
            @HystrixProperty(name = "circuitBreaker.errorThresholdPercentage", value = "50"),
            @HystrixProperty(name = "circuitBreaker.sleepWindowInMilliseconds", value = "5000")
    })
    public List<CatalogItem> getCatalog(@PathVariable("userId") String userId){
        UserRating userRating = movieRatingInfo.getUserRating(userId);

        return userRating.getRatings().stream()
                .map(rating -> movieInfo.getCatalogItem(rating))
                .collect(Collectors.toList());
    }

    public List<CatalogItem> getFallbackResponse(@PathVariable("userId") String userId){
        return List.of(new CatalogItem("No Movie", "", 0));
    }
}
