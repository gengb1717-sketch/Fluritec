package ru.arcana.magic;

import java.util.List;

public record ArcanaSpell(
        String id,
        String name,
        String school,
        String description,
        String detail,
        int cooldownSeconds,
        int color
) {
    public static final List<ArcanaSpell> ALL = List.of(
            new ArcanaSpell("frost_cloud", "Облако льда", "ШКОЛА ЛЬДА",
                    "Хрустальная дымка окружает мага.",
                    "Защита от огня и плавное снижение при падении.",
                    12, 0x7CEBFF),
            new ArcanaSpell("gravity_harmony", "Гармония гравитации", "ШКОЛА ГРАВИТАЦИИ",
                    "На несколько мгновений меняет ощущение веса.",
                    "Мягкая посадка и высокий управляемый прыжок.",
                    16, 0xB69CFF),
            new ArcanaSpell("verdant_chorus", "Песнь роста", "ШКОЛА ЖИЗНИ",
                    "Наполняет энергией для долгих строительных работ.",
                    "Восстанавливает сытость и ускоряет добычу ресурсов.",
                    18, 0x8EFFB5),
            new ArcanaSpell("astral_sight", "Зрение эфира", "ШКОЛА ЭФИРА",
                    "Приоткрывает завесу ночи.",
                    "Ночное зрение и созвездие эфирных искр.",
                    20, 0xD6B8FF),
            new ArcanaSpell("wind_walk", "Шаг ветра", "ШКОЛА ВОЗДУХА",
                    "Лёгкость ветра помогает исследовать мир.",
                    "Короткий рывок скорости и усиленный прыжок.",
                    14, 0xFFD58A)
    );

    public static ArcanaSpell byId(String id) {
        return ALL.stream().filter(spell -> spell.id.equals(id)).findFirst().orElse(ALL.getFirst());
    }
}
