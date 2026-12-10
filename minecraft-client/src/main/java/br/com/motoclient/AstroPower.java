package br.com.motoclient;

/** IDs are part of the wire protocol and must not change between versions. */
enum AstroPower {
    MOON(0, "Salto lunar", "Pulo alto e queda lenta por 15s", 25),
    STARS(1, "Visão estelar", "Visão noturna por 45s", 50),
    SATURN(2, "Escudo de Saturno", "Resistência por 20s", 40),
    COMET(3, "Impulso de cometa", "Avança na direção da câmera", 8),
    SUN(4, "Pulso solar", "Atinge monstros próximos", 15),
    SPIN(5, "Spin dourado", "Gira e atinge monstro à frente", 8),
    MATTER(6, "Transmutar matéria", "Transforma o bloco para o qual olha", 5),
    TIME(7, "Estase temporal", "Desacelera monstros próximos", 25),
    NEBULA(8, "Força da nebulosa", "Velocidade e regeneração por 12s", 35);

    final int id;
    final String name, description;
    final int cooldownSeconds;
    AstroPower(int id, String name, String description, int cooldownSeconds) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.cooldownSeconds = cooldownSeconds;
    }
    static AstroPower fromId(int id) {
        for (AstroPower power : values()) if (power.id == id) return power;
        return null;
    }
}
