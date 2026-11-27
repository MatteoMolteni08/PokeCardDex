package com.samt.pokecarddex.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class Card {

    // Campi comuni a tutte le carte
    private String id;
    private String localId;
    private String name;
    private String image;
    private String category; // "Pokemon", "Trainer", "Energy"
    private String illustrator;
    private String rarity;
    private String regulationMark;
    private SetBrief set;
    private Variants variants;

    // Campi specifici Pokémon (saranno null per Trainer/Energy)
    private Integer hp;
    private List<String> types;
    private String evolveFrom;
    private String stage;
    private String description;
    private Integer retreat;
    private List<Ability> abilities;
    private List<Attack> attacks;
    private List<Weakness> weaknesses;

    // Campi specifici Trainer / Energy
    private String effect;
    private String trainerType;
    private String energyType;

    public static class Variants {
        private boolean normal;
        private boolean reverse;
        private boolean holo;
        private boolean firstEdition;

        public boolean isNormal() { return normal; }
        public boolean isReverse() { return reverse; }
        public boolean isHolo() { return holo; }
        public boolean isFirstEdition() { return firstEdition; }
    }

    public static class Attack {
        private List<String> cost;
        private String name;
        private String effect;
        private String damage; // Stringa perché può contenere simboli (es. "30+", "20x")

        public List<String> getCost() { return cost; }
        public String getName() { return name; }
        public String getEffect() { return effect; }
        public String getDamage() { return damage; }
    }

    public static class Ability {
        private String type;
        private String name;
        private String effect;

        public String getType() { return type; }
        public String getName() { return name; }
        public String getEffect() { return effect; }
    }

    public static class Weakness {
        private String type;
        private String value;

        public String getType() { return type; }
        public String getValue() { return value; }
    }

    public String getImageUrl() {
        if (this.image == null || this.image.isBlank()) {
            return "../images/retro.png"; // Immagine placeholder se mancante
        }
        return this.image + "/high.webp";
    }
}
