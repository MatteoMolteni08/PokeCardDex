package com.samt.pokecarddex.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class CardBrief {
    private String id;
    private String localId;
    private String name;
    private String image;

    // Metodo helper per avere subito l'URL completo dell'immagine
    public String getImageUrl() {
        if (this.image == null || this.image.isBlank()) {
            return "../images/retro.png"; // Immagine placeholder se mancante
        }
        return this.image + "/high.webp";
    }
}
