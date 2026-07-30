package mystery_buding.live.util;

public interface LiveDoomedEntity {
    boolean live$isDoomed();
    void live$setDoomed(boolean doomed);
    boolean live$hasDiedOnce();
    void live$setDiedOnce(boolean died);
}