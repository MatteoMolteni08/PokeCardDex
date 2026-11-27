package com.samt.pokecarddex.repository;

import com.samt.pokecarddex.model.Card;
import com.samt.pokecarddex.model.CardBrief;
import com.samt.pokecarddex.model.SerieBrief;
import com.samt.pokecarddex.model.SetBrief;
import com.samt.pokecarddex.service.TcgDexApiService;
import lombok.Data;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Data
@Getter
public class CardRepository {

    private List<CardBrief> cards;
    private List<SerieBrief> series;
    private List<SetBrief> sets;

    private TcgDexApiService tcgDexApiService;

    public CardRepository(TcgDexApiService tcgDexApiService) {
        this.tcgDexApiService = tcgDexApiService;
        sets = tcgDexApiService.getPostSets("it");
        series = tcgDexApiService.getPostSeries("it");
    }

    public PageImpl<CardBrief> cercaConFiltri(String nome, String espansione,
                                              String tipoCarta, String tipoEnergia,
                                              String tipoAllenatore, Pageable pageable) {
        if (nome.isBlank() && espansione.isBlank() && tipoCarta.isBlank()){
            return new PageImpl<>(Collections.emptyList());
        }

        if (!espansione.isBlank()) {
            for (SetBrief set : sets) {
                if (set.getName() == espansione) {
                    cards = tcgDexApiService.getPostCardsBySet("it", set.getId());
                    if (nome.isBlank() && tipoCarta.isBlank()){
                        return new PageImpl<CardBrief>(cards, pageable, cards.size());
                    }
                    break;
                }
            }
        }else if (!nome.isBlank() && espansione.isBlank() && !tipoCarta.isBlank()) {
            cards = tcgDexApiService.getPostCardsByName("it", nome.toLowerCase());
            return new PageImpl<CardBrief>(cards, pageable, cards.size());
        }else {
            cards = tcgDexApiService.getPostCards("it");
        }

        /*
        for (CardBrief card : cards) {
            if (espansione.isBlank()) {
                if (card.getName().toLowerCase().contains(nome.toLowerCase())) {
                    continue;
                }
            }

            Card c = tcgDexApiService.getDettaglioCard("it", card.getId());

            if (c.getCategory().equals(tipoCarta) && !tipoCarta.isBlank()) {
                {
                    switch (c.getCategory()) {
                        case "Pokemon":
                            if (c.getTypes().get(0).equals(tipoEnergia)
                                    || c.getTypes().get(1).equals(tipoEnergia)
                                    && !tipoEnergia.isBlank()) {
                                continue;
                            }
                            break;
                        case "Energy":
                            if (c.getEnergyType().equals(tipoEnergia) &&
                                    !tipoEnergia.isBlank()) {
                                continue;
                            }
                            break;
                        case "Trainer":
                            if (!tipoAllenatore.isBlank()) {
                                if (c.getTrainerType().equals(tipoAllenatore)) {
                                    continue;
                                }
                            }
                            break;
                    }
                }
            }

            cards.remove(card);
        }
        */
        cards.removeIf(carta ->
                !tcgDexApiService.getDettaglioCard("it",carta.getId())
                        .getCategory()
                        .equals(tipoCarta));
        cards.removeIf(carta -> !carta.getName().equals(nome));
        switch (tipoCarta){
            case "Pokemon":
                if (!tipoEnergia.isBlank()){
                    cards.removeIf(carta ->
                            !tcgDexApiService.getDettaglioCard("it", carta.getId()).getTypes()
                                    .contains(tipoEnergia));
                    break;
                }

            case "Energy":
                if (!tipoEnergia.isBlank()){
                    cards.removeIf(carta ->
                            !tcgDexApiService.getDettaglioCard("it", carta.getId()).getEnergyType()
                                    .equals(tipoEnergia));
                    break;
                }
            case "Trainer":
                if (!tipoAllenatore.isBlank()) {
                    cards.removeIf(carta ->
                            tcgDexApiService.getDettaglioCard("it", carta.getId())
                                    .getTrainerType().equals(tipoAllenatore));
                }
        }

        return new PageImpl<CardBrief>(cards, pageable, cards.size());
    }
}
