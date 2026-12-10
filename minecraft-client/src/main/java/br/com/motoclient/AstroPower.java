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
    NEBULA(8, "Força da nebulosa", "Velocidade e regeneração por 12s", 35),
    BLACK_HOLE(9, "Buraco negro", "Atrai monstros próximos", 20),
    ZERO_GRAVITY(10, "Gravidade zero", "Faz monstros próximos flutuar", 25),
    ECLIPSE(11, "Eclipse", "Invisibilidade e visão noturna por 20s", 35),
    SOLAR_CLOAK(12, "Manto solar", "Absorção e proteção contra fogo por 20s", 40),
    NEPTUNE(13, "Maré de Netuno", "Respiração e velocidade na água por 30s", 40),
    METEORS(14, "Chuva de meteoros", "Atinge monstros na área da mira", 25),
    STAR_PLATINUM(15, "Star Platinum", "Rajada curta de socos", 10),
    GETSUGA(16, "Getsuga Tensho", "Onda de energia; exige espada", 12),
    SENBONZAKURA(17, "Senbonzakura", "Lâminas em volta; exige espada", 18),
    RASENGAN(18, "Rasengan", "Impacto de chakra a curta distância", 10),
    CHIDORI(19, "Chidori", "Investida elétrica à frente", 12),
    KAMEHAMEHA(20, "Kamehameha", "Feixe de energia à frente", 18),
    KAIOKEN(21, "Kaioken", "Força e velocidade com desgaste", 30),
    DOMAIN(22, "Vazio Infinito", "Desacelera monstros próximos", 35),
    BLACK_FLASH(23, "Black Flash", "Golpe concentrado de perto", 15),
    PISTOL(24, "Gomu Gomu Pistol", "Soco de alcance aumentado", 10),
    GEAR_SECOND(25, "Gear Second", "Velocidade por 15s", 30),
    ONE_FOR_ALL(26, "One For All", "Força, salto e velocidade por 12s", 35),
    SHINRA(27, "Shinra Tensei", "Repele monstros próximos", 20),
    HOLLOW_PURPLE(28, "Roxo Vazio", "Feixe concentrado contra monstros", 30),
    AMATERASU(29, "Amaterasu", "Incendeia um monstro na mira", 25),
    ICE_AGE(30, "Era do Gelo", "Retarda monstros próximos", 25),
    SUSANOO(31, "Susanoo", "Proteção temporária", 40),
    FIRE_FIST(32, "Punho de Fogo", "Onda de fogo contra monstros", 18);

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
