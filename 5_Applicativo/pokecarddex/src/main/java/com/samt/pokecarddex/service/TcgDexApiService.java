package com.samt.pokecarddex.service;

import com.samt.pokecarddex.model.Card;
import com.samt.pokecarddex.model.CardBrief;
import com.samt.pokecarddex.model.SerieBrief;
import com.samt.pokecarddex.model.SetBrief;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;


@Service
public class TcgDexApiService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper; // Spring lo inietta automaticamente

    public TcgDexApiService(RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    public List<SetBrief> getPostSets(String language) {
        List<SetBrief> risultato = new ArrayList<>();
        JsonNode setsArray= restClient.get()
                .uri("/{language}/sets", language)
                .retrieve()
                .body(JsonNode.class);

        for (JsonNode setNode : setsArray) {
            String id = setNode.path("id").asText("");
            String imageUrl = setNode.path("logo").asText("");

            // 1. Escludi se l'URL immagine contiene "/tcgp/" (identificativo sicuro di TCG Pocket)
            // 2. Oppure escludi i prefissi dei set Pocket (es. A1, A1a, A2, P-A)
            boolean isPocket = imageUrl.contains("/tcgp/")
                    || id.matches("^([A-Z]\\d+[a-z]?|P-A)");

            if (!isPocket) {
                SetBrief set = objectMapper.treeToValue(setNode, SetBrief.class);
                risultato.add(set);
            }
        }

        return risultato;
    }

    public List<SerieBrief> getPostSeries(String language) {
        return restClient.get()
                .uri("/{language}/series?id=not:tcgp", language)
                .retrieve()
                .body(new ParameterizedTypeReference<List<SerieBrief>>() {});
    }

    public List<CardBrief> getPostCards(String language) {
        return restClient.get()
                .uri("/{language}/cards?image=notlike:/tcgp/" +
                        "&sort:field=id&sort:order=ASC", language)
                .retrieve()
                .body(new ParameterizedTypeReference<List<CardBrief>>() {});

    }

    public List<CardBrief> getPostCardsBySet(String language, String id) {
        // 1. Scarichi l'intero JSON come albero navigabile (JsonNode)
        JsonNode rootNode = restClient.get()
                .uri("/en/sets/{id}", id)
                .retrieve()
                .body(JsonNode.class);

        // 2. Navighi fino al nodo interno che contiene l'array (es. "cards")
        // Usa .path("nomeCampo") per evitare NullPointerException se il campo manca
        JsonNode cardsNode = rootNode.path("cards");

        // 3. Converti solo quel sotto-array nella List del tuo Model
        List<CardBrief> tutteLeCarte = objectMapper.convertValue(
                cardsNode,
                new TypeReference<List<CardBrief>>() {}
        );

        // 4. Filtri in Java gli oggetti in base alla parte di ID che ti interessa
        return tutteLeCarte.stream()
                .filter(carta -> carta.getId() != null && carta.getId().contains(id))
                .toList();
    }

    public List<CardBrief> getPostCardsByName(String language, String name) {
        List<CardBrief> risultato = new ArrayList<>();
        JsonNode cardsArray= restClient.get()
                .uri("/{language}/cards?name=like:{name}&image=notlike:/tcgp/&sort:field=id&sort:order=ASC", language, name)
                .retrieve()
                .body(JsonNode.class);

        for (JsonNode cardNode : cardsArray) {
            String id = cardNode.path("id").asText("");
            String imageUrl = cardNode.path("image").asText("");

            // 1. Escludi se l'URL immagine contiene "/tcgp/" (identificativo sicuro di TCG Pocket)
            // 2. Oppure escludi i prefissi dei set Pocket (es. A1-, A1a-, A2-, P-A-)
            boolean isPocket = imageUrl.contains("/tcgp/")
                    || id.matches("^([A-Z]\\d+[a-z]?|P-A)-.*");

            if (!isPocket) {
                CardBrief carta = objectMapper.treeToValue(cardNode, CardBrief.class);
                risultato.add(carta);
            }
        }

        return risultato;
    }

    public Card getDettaglioCard(String language, String id) {
        return restClient.get()
                .uri("/it/cards/{id}", id) // o "/en/cards/{id}"
                .retrieve()
                .body(Card.class);
    }

}
