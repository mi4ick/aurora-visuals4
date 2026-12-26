package dev.aurora;

public enum Module {
    WATERMARK("Водяной знак, FPS, пинг"),
    COORDS("Координаты"),
    KEYSTROKES("Клавиши WASD"),
    ARMOR("Броня и прочность"),
    POTIONS("Эффекты зелий"),
    TOTEMS("Счётчик тотемов"),
    TARGET_HUD("Панель цели"),
    CROSSHAIR("Свой прицел"),
    HIT_MARKER("Маркер удара"),
    HIT_PARTICLES("Частицы удара"),
    JUMP_CIRCLE("Круги от прыжка"),
    TRAIL("След за игроком"),
    TARGET_RING("Кольцо вокруг цели"),
    AMBIENT("Светлячки вокруг"),
    PLAYER_AURA("Аура вокруг игрока");

    public final String title;

    Module(String title) {
        this.title = title;
    }
}
